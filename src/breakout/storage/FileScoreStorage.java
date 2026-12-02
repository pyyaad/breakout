package breakout.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import breakout.Constants;

public class FileScoreStorage implements HighScoreStorage {

    private Path file = Path.of(Constants.HIGH_SCORE_FILE);

    @Override
    public int loadHighScore() {
        try {
            String text = Files.readString(file);
            return Integer.parseInt(text.trim());
        } catch (IOException e) {
            // no file yet: first run, or the file can't be read
            return 0;
        } catch (NumberFormatException e) {
            // broken file: the text is not a number
            return 0;
        }
    }

    @Override
    public void saveHighScore(int score) {
        try {
            Files.writeString(file, String.valueOf(score));
        } catch (IOException e) {
            System.out.println("Could not save the high score to " + file);
        }
    }
}
