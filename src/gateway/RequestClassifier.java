package gateway;

import java.util.HashMap;
import java.util.Map;

public class RequestClassifier {

    private static final Map<String, String[]> KEYWORDS = new HashMap<>();

    static {
        KEYWORDS.put("AMBULANCE", new String[]{
                "blood", "bleeding", "wound", "injury", "accident",
                "unconscious", "hurt", "pain", "medical", "doctor",
                "heart", "breathing", "sick", "collapsed", "broken",
                // Français
                "sang", "saigne", "blessé", "blesse", "blessure",
                "inconscient", "douleur", "malade", "médecin", "medecin",
                "coeur", "respire", "évanoui", "evanoui", "cassé", "casse"
        });

        KEYWORDS.put("FIRE", new String[]{
                "fire", "smoke", "burning", "explosion", "heat",
                "gas leak", "flame", "blaze", "combustion", "ash",
                // Français
                "feu", "incendie", "fumée", "fumee", "brûle", "brule",
                "fuite de gaz", "flamme"
        });

        KEYWORDS.put("POLICE", new String[]{
                "aggression", "crime", "violence", "fight", "hitting",
                "theft", "knife", "robbery", "attack", "weapon",
                "burglar", "stolen", "assault", "threat", "danger",
                // Français
                "agression", "bagarre", "vol ", "volé", "vole", "couteau",
                "arme", "attaque", "menace", "cambriol"
        });
    }

    public static String classify(String description) {
        if (description == null || description.trim().isEmpty()) {
            return "POLICE"; // default
        }

        String descLower = description.toLowerCase();
        Map<String, Integer> scores = new HashMap<>();

        for (String serviceType : KEYWORDS.keySet()) {
            int score = 0;
            for (String keyword : KEYWORDS.get(serviceType)) {
                if (descLower.contains(keyword)) {
                    score += 2;
                }
            }
            scores.put(serviceType, score);
        }

        // Find service with highest score
        String bestService = "POLICE";
        int maxScore = 0;

        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            if (entry.getValue() > maxScore) {
                maxScore = entry.getValue();
                bestService = entry.getKey();
            }
        }

        return bestService;
    }
}