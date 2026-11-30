import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.prefs.Preferences;

public class HighScoreManager {

    private static final String PREF_KEY = "last_orbit_high_score";
    private static final String FILE_NAME = ".last_orbit_highscore.dat";
    private static final Preferences prefs = Preferences.userNodeForPackage(HighScoreManager.class);

    private static File getFallbackFile() {
        String userHome = System.getProperty("user.home", ".");
        return new File(userHome, FILE_NAME);
    }

    public static synchronized int loadHighScore() {
        int scoreFromPrefs = -1;
        try {
            scoreFromPrefs = prefs.getInt(PREF_KEY, -1);
        } catch (Exception ignored) {
        }

        int scoreFromFile = -1;
        File file = getFallbackFile();
        if (file.exists() && file.isFile()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line = reader.readLine();
                if (line != null && !line.trim().isEmpty()) {
                    scoreFromFile = Integer.parseInt(line.trim());
                }
            } catch (Exception ignored) {
            }
        }

        int highest = Math.max(0, Math.max(scoreFromPrefs, scoreFromFile));
        return highest;
    }

    public static synchronized void saveHighScore(int newScore) {
        if (newScore <= 0) {
            return;
        }

        int current = loadHighScore();
        if (newScore > current) {
            // Save to Java Preferences API
            try {
                prefs.putInt(PREF_KEY, newScore);
                prefs.flush();
            } catch (Exception ignored) {
            }

            // Save to local file fallback
            try {
                File file = getFallbackFile();
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                    writer.write(String.valueOf(newScore));
                }
            } catch (Exception ignored) {
            }
        }
    }

    public static synchronized void setHighScoreForTesting(int score) {
        try {
            prefs.putInt(PREF_KEY, score);
            prefs.flush();
        } catch (Exception ignored) {
        }

        try {
            File file = getFallbackFile();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(String.valueOf(score));
            }
        } catch (Exception ignored) {
        }
    }

    public static synchronized void resetHighScoreForTesting() {
        try {
            prefs.remove(PREF_KEY);
            prefs.flush();
        } catch (Exception ignored) {
        }

        try {
            File file = getFallbackFile();
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception ignored) {
        }
    }
}
