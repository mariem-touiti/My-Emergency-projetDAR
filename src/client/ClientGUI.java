package client;

import rmi.interfaces.EmergencyGateway;
import shared.EmergencyRequest;
import shared.EmergencyResponse;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import utils.JNDIConfig;

import javax.naming.Context;
import java.text.SimpleDateFormat;
import java.util.Date;

// Interface graphique (Swing) du client MyEmergency
public class ClientGUI extends JFrame {

    // ---------- Couleurs et polices ----------
    static final Color RED = new Color(225, 29, 72);
    static final Color RED_DARK = new Color(190, 18, 60);
    static final Color INK = new Color(18, 24, 38);
    static final Color MUTED = new Color(95, 102, 119);
    static final Color LINE = new Color(231, 233, 240);
    static final Color SOFT = new Color(246, 247, 251);
    static final Color OK = new Color(22, 163, 74);
    static final Color AMB = new Color(225, 29, 72), AMB_BG = new Color(255, 241, 243);
    static final Color FIRE = new Color(234, 88, 12), FIRE_BG = new Color(255, 247, 237);
    static final Color POL = new Color(37, 99, 235), POL_BG = new Color(239, 246, 255);

    static final String FONT = pickFont();
    static Font f(int style, int size) { return new Font(FONT, style, size); }

    private static String pickFont() {
        String[] wanted = {"Segoe UI", "Inter", "Helvetica Neue", "Arial"};
        java.util.List<String> all = java.util.Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String w : wanted) if (all.contains(w)) return w;
        return Font.SANS_SERIF;
    }

    // ---------- Composants ----------
    private EmergencyGateway gateway;
    private final String host;

    private final JTextArea descArea = new JTextArea(2, 20);
    private final JTextField locField = new JTextField();
    private final JSlider prioSlider = new JSlider(1, 10, 5);
    private final JLabel prioValue = new JLabel("5");
    private final JLabel prioLevel = new JLabel("Élevée · traitement en 2,5 s");
    private final RoundButton sendBtn = new RoundButton("Envoyer l'urgence", RED, Color.WHITE);
    private final RoundButton statusBtn = new RoundButton("État des services", Color.WHITE, INK);
    private final JLabel errorLabel = new JLabel(" ");
    private final StatusChip chip = new StatusChip();

    private final Steps steps = new Steps();
    private final ServiceCard serviceCard = new ServiceCard();
    private final JTextArea messageArea = new JTextArea(3, 20);
    private final JLabel metaLabel = new JLabel(" ");

    private final Kpi kTotal = new Kpi("Urgences traitées", INK);
    private final Kpi kAmb = new Kpi("Ambulance", AMB);
    private final Kpi kFire = new Kpi("Pompiers", FIRE);
    private final Kpi kPol = new Kpi("Police", POL);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Heure", "Description", "Lieu", "Priorité", "Service", "Statut"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public ClientGUI(String host) {
        super("MyEmergency - Centrale de gestion des urgences");
        this.host = host;
        construire();
        connecter();
    }

    // ================= Construction de l'interface =================
    private void construire() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(SOFT);
        root.add(header(), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 22, 22, 22));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 16, 0);

        // Ligne 1 : formulaire + réponse
        JPanel top = new JPanel(new GridLayout(1, 2, 16, 0));
        top.setOpaque(false);
        top.add(formCard());
        top.add(resultCard());
        c.gridx = 0; c.gridy = 0; c.weightx = 1; c.weighty = 0;
        body.add(top, c);

        // Ligne 2 : compteurs
        JPanel kpis = new JPanel(new GridLayout(1, 4, 12, 0));
        kpis.setOpaque(false);
        kpis.add(kTotal); kpis.add(kAmb); kpis.add(kFire); kpis.add(kPol);
        kpis.setMinimumSize(new Dimension(100, 74));
        c.gridy = 1;
        body.add(kpis, c);

        // Ligne 3 : historique
        c.gridy = 2; c.weighty = 1; c.insets = new Insets(0, 0, 0, 0);
        body.add(historyCard(), c);

        // Défilement vertical : tout reste accessible même sur un petit écran
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(SOFT);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        root.add(scroll, BorderLayout.CENTER);
        setContentPane(root);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Taille adaptée à l'écran (zoom Windows, petits écrans)
        Rectangle ecran = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1040, ecran.width), Math.min(960, ecran.height));
        setMinimumSize(new Dimension(Math.min(820, ecran.width), Math.min(600, ecran.height)));
        setLocationRelativeTo(null);

        sendBtn.addActionListener(e -> envoyer());
        statusBtn.addActionListener(e -> etatServices());
        prioSlider.addChangeListener(e -> majPriorite());
        majPriorite();
    }

    private JComponent header() {
        JPanel h = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setPaint(new GradientPaint(0, 0, RED, getWidth(), 0, RED_DARK));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        h.setBorder(new EmptyBorder(16, 22, 16, 22));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        left.add(new Logo());
        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        JLabel t = new JLabel("MyEmergency");
        t.setFont(f(Font.BOLD, 24));
        t.setForeground(Color.WHITE);
        JLabel s = new JLabel("Centrale de gestion des urgences · Java RMI + JNDI");
        s.setFont(f(Font.PLAIN, 14));
        s.setForeground(new Color(255, 228, 232));
        titles.add(t); titles.add(s);
        left.add(titles);

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        right.add(chip);

        h.add(left, BorderLayout.WEST);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    private JComponent formCard() {
        Card card = new Card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.anchor = GridBagConstraints.WEST;

        c.gridy = 0; c.insets = new Insets(0, 0, 4, 0);
        card.add(title("Nouvelle urgence"), c);
        c.gridy++; c.insets = new Insets(0, 0, 14, 0);
        card.add(sub("Décrivez la situation, le lieu et la priorité."), c);

        c.gridy++; c.insets = new Insets(0, 0, 6, 0);
        card.add(label("Description"), c);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(f(Font.PLAIN, 15));
        descArea.setForeground(INK);
        descArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        c.gridy++; c.insets = new Insets(0, 0, 12, 0);
        card.add(new RoundField(new JScrollPane(descArea) {{ setBorder(null); setOpaque(false); getViewport().setOpaque(false); }}, 92), c);

        c.gridy++; c.insets = new Insets(0, 0, 6, 0);
        card.add(label("Localisation"), c);
        locField.setFont(f(Font.PLAIN, 15));
        locField.setForeground(INK);
        locField.setBorder(new EmptyBorder(8, 10, 8, 10));
        locField.setOpaque(false);
        c.gridy++; c.insets = new Insets(0, 0, 12, 0);
        card.add(new RoundField(locField, 42), c);

        c.gridy++; c.insets = new Insets(0, 0, 2, 0);
        JPanel prioRow = new JPanel(new BorderLayout(10, 0));
        prioRow.setOpaque(false);
        prioRow.add(label("Priorité"), BorderLayout.WEST);
        prioValue.setFont(f(Font.BOLD, 22));
        prioValue.setForeground(RED);
        prioRow.add(prioValue, BorderLayout.EAST);
        card.add(prioRow, c);

        prioSlider.setOpaque(false);
        prioSlider.setMajorTickSpacing(1);
        prioSlider.setSnapToTicks(true);
        prioSlider.setForeground(RED);
        c.gridy++; c.insets = new Insets(0, 0, 0, 0);
        card.add(prioSlider, c);
        prioLevel.setFont(f(Font.PLAIN, 13));
        prioLevel.setForeground(MUTED);
        c.gridy++; c.insets = new Insets(0, 0, 12, 0);
        card.add(prioLevel, c);

        // Exemples rapides
        JPanel ex = new JPanel(new GridLayout(1, 3, 8, 0));
        ex.setOpaque(false);
        ex.add(exemple("Incendie", "building on fire, smoke everywhere", "Route de Tunis, Sfax", 2));
        ex.add(exemple("Blessé", "quelqu'un saigne, il a besoin d'un médecin", "Sakiet Ezzit", 1));
        ex.add(exemple("Vol", "armed robbery with a knife", "Centre ville", 3));
        c.gridy++; c.insets = new Insets(0, 0, 10, 0);
        card.add(ex, c);

        errorLabel.setFont(f(Font.BOLD, 13));
        errorLabel.setForeground(RED);
        c.gridy++; c.insets = new Insets(0, 0, 8, 0);
        card.add(errorLabel, c);

        JPanel btns = new JPanel(new GridLayout(1, 2, 10, 0));
        btns.setOpaque(false);
        statusBtn.setBorderColor(LINE);
        btns.add(statusBtn);
        btns.add(sendBtn);
        btns.setMinimumSize(new Dimension(100, 46));
        btns.setPreferredSize(new Dimension(100, 46));
        c.gridy++; c.insets = new Insets(0, 0, 0, 0);
        card.add(btns, c);
        return card;
    }

    private JComponent resultCard() {
        Card card = new Card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.anchor = GridBagConstraints.NORTHWEST;

        c.gridy = 0; c.insets = new Insets(0, 0, 4, 0);
        card.add(title("Réponse du service"), c);
        c.gridy++; c.insets = new Insets(0, 0, 14, 0);
        card.add(sub("Suivi de la demande à travers le système RMI / JNDI."), c);
        c.gridy++; c.insets = new Insets(0, 0, 16, 0);
        card.add(steps, c);
        c.gridy++; c.insets = new Insets(0, 0, 12, 0);
        card.add(serviceCard, c);

        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setFont(f(Font.PLAIN, 14));
        messageArea.setForeground(INK);
        messageArea.setOpaque(false);
        messageArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        messageArea.setText("La réponse du service apparaîtra ici.");
        messageArea.setForeground(MUTED);
        c.gridy++; c.insets = new Insets(0, 0, 10, 0);
        card.add(new RoundField(messageArea, 74, SOFT, SOFT), c);

        metaLabel.setFont(f(Font.PLAIN, 13));
        metaLabel.setForeground(MUTED);
        c.gridy++; c.weighty = 1; c.insets = new Insets(0, 0, 0, 0);
        card.add(metaLabel, c);
        return card;
    }

    private JComponent historyCard() {
        Card card = new Card();
        card.setLayout(new BorderLayout(0, 12));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(title("Historique"), BorderLayout.WEST);
        card.add(head, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setRowHeight(36);
        table.setFont(f(Font.PLAIN, 14));
        table.setForeground(INK);
        table.setShowVerticalLines(false);
        table.setGridColor(LINE);
        table.setSelectionBackground(SOFT);
        table.setSelectionForeground(INK);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        JTableHeader th = table.getTableHeader();
        th.setFont(f(Font.BOLD, 13));
        th.setForeground(MUTED);
        th.setBackground(SOFT);
        th.setReorderingAllowed(false);
        th.setPreferredSize(new Dimension(0, 34));

        DefaultTableCellRenderer padded = new DefaultTableCellRenderer();
        padded.setBorder(new EmptyBorder(0, 12, 0, 12));
        for (int i = 0; i < 4; i++) table.getColumnModel().getColumn(i).setCellRenderer(new PadRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new PillRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
        int[] widths = {80, 330, 170, 70, 120, 110};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(100, 230));
        sp.setMinimumSize(new Dimension(100, 200));
        sp.setBorder(BorderFactory.createLineBorder(LINE));
        sp.getViewport().setBackground(Color.WHITE);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    // ================= Logique =================
    private void connecter() {
        try {
            // Recherche du Gateway dans l'annuaire via JNDI
            Context ctx = JNDIConfig.context(host);
            gateway = (EmergencyGateway) ctx.lookup(JNDIConfig.GATEWAY);
            chip.set(true, "Connecté · " + host);
        } catch (Exception e) {
            chip.set(false, "Serveur introuvable");
            sendBtn.setEnabled(false);
            statusBtn.setEnabled(false);
            errorLabel.setText("Lancez RMIServer, puis relancez le client.");
        }
    }

    private void majPriorite() {
        int p = prioSlider.getValue();
        prioValue.setText(String.valueOf(p));
        String niveau = p <= 3 ? "Critique" : p <= 7 ? "Élevée" : "Standard";
        prioLevel.setText(niveau + " · traitement en " + String.valueOf(p * 0.5).replace('.', ',') + " s");
    }

    private void envoyer() {
        String description = descArea.getText().trim();
        String location = locField.getText().trim();
        int priority = prioSlider.getValue();

        if (description.isEmpty()) { errorLabel.setText("Décrivez l'urgence."); descArea.requestFocus(); return; }
        if (location.isEmpty()) { errorLabel.setText("Indiquez la localisation."); locField.requestFocus(); return; }
        errorLabel.setText(" ");

        EmergencyRequest request = new EmergencyRequest(description, location, priority);
        sendBtn.setEnabled(false);
        sendBtn.setText("Envoi en cours...");
        serviceCard.waiting();
        messageArea.setForeground(MUTED);
        messageArea.setText("Traitement de la demande...");
        metaLabel.setText(" ");

        // Animation des étapes pendant l'appel distant
        steps.reset();
        Timer anim = new Timer(400, null);
        anim.addActionListener(e -> { if (steps.step < 2) steps.next(); });
        steps.next();
        anim.start();
        long t0 = System.currentTimeMillis();

        // L'appel RMI se fait dans un autre thread pour ne pas bloquer la fenêtre
        new SwingWorker<Object[], Void>() {
            @Override protected Object[] doInBackground() throws Exception {
                EmergencyResponse r = gateway.submitEmergency(request);
                return new Object[]{r, gateway.getTotalRequestsHandled()};
            }

            @Override protected void done() {
                anim.stop();
                try {
                    Object[] res = get();
                    EmergencyResponse r = (EmergencyResponse) res[0];
                    long ms = System.currentTimeMillis() - t0;
                    steps.done();
                    serviceCard.show(r.getServiceType(), r.getStatus());
                    messageArea.setForeground(INK);
                    messageArea.setText(r.getMessage());
                    metaLabel.setText(r.getRequestId() + "   ·   réponse en "
                            + String.format("%.1f", ms / 1000.0).replace('.', ',') + " s");
                    ajouterHistorique(description, location, priority, r);
                    kTotal.set((Integer) res[1]);
                    descArea.setText("");
                } catch (Exception ex) {
                    steps.reset();
                    serviceCard.error();
                    messageArea.setForeground(RED);
                    messageArea.setText("Erreur de communication avec le serveur : " + ex.getMessage());
                } finally {
                    sendBtn.setEnabled(true);
                    sendBtn.setText("Envoyer l'urgence");
                }
            }
        }.execute();
    }

    private void ajouterHistorique(String d, String l, int p, EmergencyResponse r) {
        String heure = new SimpleDateFormat("HH:mm:ss").format(new Date());
        model.insertRow(0, new Object[]{heure, d, l, p, r.getServiceType(), r.getStatus()});
        switch (r.getServiceType()) {
            case "AMBULANCE": kAmb.inc(); break;
            case "FIRE": kFire.inc(); break;
            default: kPol.inc();
        }
    }

    private void etatServices() {
        StringBuilder sb = new StringBuilder("<html><body style='width:220px;font-family:" + FONT + "'>");
        String[][] svc = {{"AMBULANCE", "Ambulance"}, {"FIRE", "Pompiers"}, {"POLICE", "Police"}};
        try {
            for (String[] s : svc) {
                String st = gateway.getServiceStatus(s[0]);
                String col = "ONLINE".equals(st) ? "#16a34a" : "#e11d48";
                sb.append("<p style='margin:6px 0'><b>").append(s[1]).append("</b> : <span style='color:")
                        .append(col).append("'>● ").append(st).append("</span></p>");
            }
        } catch (Exception e) {
            sb.append("Erreur : ").append(e.getMessage());
        }
        JOptionPane.showMessageDialog(this, sb.append("</body></html>").toString(),
                "État des services", JOptionPane.PLAIN_MESSAGE);
    }

    // ================= Petits composants =================
    private JLabel title(String t) { JLabel l = new JLabel(t); l.setFont(f(Font.BOLD, 19)); l.setForeground(INK); return l; }
    private JLabel sub(String t) { JLabel l = new JLabel(t); l.setFont(f(Font.PLAIN, 13)); l.setForeground(MUTED); return l; }
    private JLabel label(String t) { JLabel l = new JLabel(t); l.setFont(f(Font.BOLD, 14)); l.setForeground(INK); return l; }

    private JComponent exemple(String nom, String d, String l, int p) {
        RoundButton b = new RoundButton(nom, SOFT, INK);
        b.setFont(f(Font.BOLD, 13));
        b.setPreferredSize(new Dimension(80, 34));
        b.setMinimumSize(new Dimension(60, 34));
        b.addActionListener(e -> { descArea.setText(d); locField.setText(l); prioSlider.setValue(p); errorLabel.setText(" "); });
        return b;
    }

    static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    static Color colorOf(String type) { return "AMBULANCE".equals(type) ? AMB : "FIRE".equals(type) ? FIRE : POL; }
    static Color bgOf(String type) { return "AMBULANCE".equals(type) ? AMB_BG : "FIRE".equals(type) ? FIRE_BG : POL_BG; }
    static String nameOf(String type) { return "AMBULANCE".equals(type) ? "Ambulance" : "FIRE".equals(type) ? "Pompiers" : "Police"; }

    // Icône dessinée de chaque service (croix, flamme, bouclier)
    static void drawIcon(Graphics2D g2, String type, int x, int y, int s, Color c) {
        g2.setColor(c);
        double k = s / 24.0;
        if ("AMBULANCE".equals(type)) {
            g2.fillRect(x + (int) (10 * k), y + (int) (3 * k), (int) (4 * k), (int) (18 * k));
            g2.fillRect(x + (int) (3 * k), y + (int) (10 * k), (int) (18 * k), (int) (4 * k));
        } else if ("FIRE".equals(type)) {
            Path2D p = new Path2D.Double();
            p.moveTo(x + 12 * k, y + 2 * k);
            p.curveTo(x + 13 * k, y + 6 * k, x + 18 * k, y + 8 * k, x + 18 * k, y + 14 * k);
            p.curveTo(x + 18 * k, y + 20 * k, x + 6 * k, y + 22 * k, x + 6 * k, y + 14 * k);
            p.curveTo(x + 6 * k, y + 11 * k, x + 8 * k, y + 9 * k, x + 9 * k, y + 7 * k);
            p.curveTo(x + 9 * k, y + 9 * k, x + 10 * k, y + 10 * k, x + 11 * k, y + 10 * k);
            p.curveTo(x + 11 * k, y + 7 * k, x + 10 * k, y + 5 * k, x + 12 * k, y + 2 * k);
            g2.fill(p);
        } else {
            Path2D p = new Path2D.Double();
            p.moveTo(x + 12 * k, y + 2 * k);
            p.lineTo(x + 20 * k, y + 5 * k);
            p.lineTo(x + 20 * k, y + 11 * k);
            p.curveTo(x + 20 * k, y + 16 * k, x + 16.5 * k, y + 20 * k, x + 12 * k, y + 22 * k);
            p.curveTo(x + 7.5 * k, y + 20 * k, x + 4 * k, y + 16 * k, x + 4 * k, y + 11 * k);
            p.lineTo(x + 4 * k, y + 5 * k);
            p.closePath();
            g2.fill(p);
        }
    }

    // Carte blanche aux coins arrondis
    static class Card extends JPanel {
        Card() { setOpaque(false); setBorder(new EmptyBorder(20, 22, 20, 22)); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(new Color(18, 24, 38, 10));
            g2.fill(new RoundRectangle2D.Double(0, 2, getWidth() - 1, getHeight() - 2, 18, 18));
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 3, 18, 18));
            g2.setColor(LINE);
            g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 3, 18, 18));
            g2.dispose();
        }
    }

    // Champ de saisie arrondi (bordure rouge au focus)
    static class RoundField extends JPanel {
        private final Color bg, border;
        private boolean focus;
        RoundField(JComponent inner, int h) { this(inner, h, Color.WHITE, LINE); }
        RoundField(JComponent inner, int h, Color bg, Color border) {
            super(new BorderLayout());
            this.bg = bg; this.border = border;
            setOpaque(false);
            setBorder(new EmptyBorder(2, 2, 2, 2));
            setPreferredSize(new Dimension(100, h));
            setMinimumSize(new Dimension(100, h));
            add(inner);
            Component target = inner instanceof JScrollPane ? ((JScrollPane) inner).getViewport().getView() : inner;
            target.addFocusListener(new java.awt.event.FocusAdapter() {
                public void focusGained(java.awt.event.FocusEvent e) { focus = true; repaint(); }
                public void focusLost(java.awt.event.FocusEvent e) { focus = false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
            g2.setColor(focus ? RED : border);
            g2.setStroke(new BasicStroke(focus ? 2f : 1.3f));
            g2.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 3, getHeight() - 3, 14, 14));
            g2.dispose();
        }
    }

    // Bouton arrondi avec effet de survol
    static class RoundButton extends JButton {
        private final Color bg, fg;
        private Color borderColor;
        private boolean hover;
        RoundButton(String text, Color bg, Color fg) {
            super(text);
            this.bg = bg; this.fg = fg;
            setFont(f(Font.BOLD, 15));
            setForeground(fg);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(160, 46));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }
        void setBorderColor(Color c) { borderColor = c; }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            Color c = bg;
            if (!isEnabled()) c = new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), 130);
            else if (hover) c = bg.equals(Color.WHITE) || bg.equals(SOFT) ? new Color(236, 238, 244) : RED_DARK;
            g2.setColor(c);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
            if (borderColor != null) {
                g2.setColor(hover ? INK : borderColor);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 14, 14));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Logo du bandeau
    static class Logo extends JComponent {
        Logo() { setPreferredSize(new Dimension(46, 46)); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(0, 0, 46, 46, 14, 14));
            drawIcon(g2, "AMBULANCE", 7, 7, 32, RED);
            g2.dispose();
        }
    }

    // Pastille de connexion (verte ou rouge)
    static class StatusChip extends JComponent {
        private boolean ok;
        private String text = "Connexion...";
        void set(boolean ok, String t) { this.ok = ok; this.text = t; revalidate(); repaint(); }
        @Override public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(f(Font.BOLD, 13));
            return new Dimension(fm.stringWidth(text) + 44, 34);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(new Color(255, 255, 255, 40));
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 34, 34));
            g2.setColor(ok ? new Color(134, 239, 172) : new Color(255, 205, 210));
            g2.fillOval(14, getHeight() / 2 - 5, 10, 10);
            g2.setColor(Color.WHITE);
            g2.setFont(f(Font.BOLD, 13));
            g2.drawString(text, 32, getHeight() / 2 + 5);
            g2.dispose();
        }
    }

    // Barre des 4 étapes : Recherche, Envoi, Classification, Réponse
    static class Steps extends JComponent {
        final String[] names = {"Recherche", "Envoi", "Classification", "Réponse"};
        int step = -1;
        boolean finished;
        Steps() { setPreferredSize(new Dimension(100, 40)); setMinimumSize(new Dimension(100, 40)); }
        void reset() { step = -1; finished = false; repaint(); }
        void next() { step++; repaint(); }
        void done() { step = 3; finished = true; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int n = names.length, gap = 8, w = (getWidth() - gap * (n - 1)) / n;
            g2.setFont(f(Font.BOLD, 12));
            for (int i = 0; i < n; i++) {
                int x = i * (w + gap);
                g2.setColor(finished ? OK : i <= step ? RED : LINE);
                g2.fill(new RoundRectangle2D.Double(x, 0, w, 6, 6, 6));
                g2.setColor(i <= step || finished ? INK : MUTED);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(names[i], x + (w - fm.stringWidth(names[i])) / 2, 26);
            }
            g2.dispose();
        }
    }

    // Grande carte du service choisi
    static class ServiceCard extends JComponent {
        private String type, status;
        private int mode; // 0 vide, 1 attente, 2 résultat, 3 erreur
        ServiceCard() { setPreferredSize(new Dimension(100, 78)); setMinimumSize(new Dimension(100, 78)); }
        void waiting() { mode = 1; repaint(); }
        void show(String t, String s) { type = t; status = s; mode = 2; repaint(); }
        void error() { mode = 3; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int h = getHeight();
            Color bg = mode == 2 ? bgOf(type) : SOFT;
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, h - 1, 16, 16));
            if (mode == 2) {
                Color c = colorOf(type);
                g2.setColor(Color.WHITE);
                g2.fillOval(16, (h - 48) / 2, 48, 48);
                drawIcon(g2, type, 26, (h - 28) / 2, 28, c);
                g2.setColor(c);
                g2.setFont(f(Font.BOLD, 22));
                g2.drawString(nameOf(type), 80, h / 2 - 2);
                g2.setColor("DISPATCHED".equals(status) ? OK : RED);
                g2.fillOval(81, h / 2 + 9, 8, 8);
                g2.setFont(f(Font.BOLD, 13));
                g2.drawString(status, 95, h / 2 + 18);
            } else {
                g2.setColor(MUTED);
                g2.setFont(f(Font.PLAIN, 14));
                String t = mode == 1 ? "Classification et envoi au service..." : mode == 3 ? "Échec de l'envoi" : "Aucune urgence envoyée";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(t, (getWidth() - fm.stringWidth(t)) / 2, h / 2 + 5);
            }
            g2.dispose();
        }
    }

    // Compteur (carte avec barre de couleur à gauche)
    static class Kpi extends JComponent {
        private final String label;
        private final Color color;
        private int value;
        Kpi(String label, Color color) { this.label = label; this.color = color; setPreferredSize(new Dimension(100, 74)); setMinimumSize(new Dimension(100, 74)); }
        void inc() { value++; repaint(); }
        void set(int v) { value = v; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
            g2.setColor(LINE);
            g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
            g2.setColor(color);
            g2.fill(new RoundRectangle2D.Double(0, 0, 6, getHeight() - 1, 6, 6));
            g2.fillRect(3, 0, 3, getHeight() - 1);
            g2.setColor(INK);
            g2.setFont(f(Font.BOLD, 26));
            g2.drawString(String.valueOf(value), 22, 38);
            g2.setColor(MUTED);
            g2.setFont(f(Font.PLAIN, 13));
            g2.drawString(label, 22, 60);
            g2.dispose();
        }
    }

    // Cellules du tableau
    static class PadRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
            l.setBorder(new EmptyBorder(0, 12, 0, 12));
            return l;
        }
    }

    static class PillRenderer extends DefaultTableCellRenderer {
        private String type = "";
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, "", s, false, r, c);
            type = String.valueOf(v);
            return this;
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = smooth(g);
            String n = nameOf(type);
            g2.setFont(f(Font.BOLD, 12));
            int w = g2.getFontMetrics().stringWidth(n) + 30, y = (getHeight() - 24) / 2;
            g2.setColor(bgOf(type));
            g2.fill(new RoundRectangle2D.Double(10, y, w, 24, 24, 24));
            g2.setColor(colorOf(type));
            g2.fillOval(18, y + 8, 8, 8);
            g2.drawString(n, 31, y + 16);
            g2.dispose();
        }
    }

    static class StatusRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
            l.setBorder(new EmptyBorder(0, 12, 0, 12));
            l.setFont(f(Font.BOLD, 13));
            l.setForeground("DISPATCHED".equals(v) ? OK : RED);
            return l;
        }
    }

    public static void main(String[] args) {
        // Adresse du serveur : "localhost" par défaut, ou l'adresse IP donnée en argument
        String host = args.length > 0 ? args[0] : "localhost";
        System.setProperty("awt.useSystemAAFontSettings", "on");
        SwingUtilities.invokeLater(() -> new ClientGUI(host).setVisible(true));
    }
}