package mypack;

import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import javax.swing.*;

public class Leaderboard extends JFrame {

    private static final String FILE_NAME = "leaderboard.txt";
    private ArrayList<Score> scores;

    public Leaderboard() {
        setTitle("Snake Game Leaderboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(300, 400);
        setLocationRelativeTo(null);

        scores = loadScores();

        JPanel panel = new JPanel(new BorderLayout());

        // Header
        JLabel header = new JLabel("Leaderboard");
        header.setHorizontalAlignment(JLabel.CENTER);
        panel.add(header, BorderLayout.NORTH);

        // Leaderboard table
        JTextArea leaderboardArea = new JTextArea();
        leaderboardArea.setEditable(false);
        updateLeaderboardText(leaderboardArea);
        panel.add(new JScrollPane(leaderboardArea), BorderLayout.CENTER);

        // Clear button
        JButton clearButton = new JButton("Clear Leaderboard");
        clearButton.addActionListener(e -> {
            clearScores();
            updateLeaderboardText(leaderboardArea);
        });
        panel.add(clearButton, BorderLayout.SOUTH);

        add(panel);
        setVisible(true);
    }

    private ArrayList<Score> loadScores() {
        ArrayList<Score> scores = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":");
                scores.add(new Score(parts[0], Integer.parseInt(parts[1])));
            }
        } catch (IOException e) {
            // If the file doesn't exist yet, scores will be empty
        }
        return scores;
    }

    private void saveScores() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Score score : scores) {
                writer.write(score.getName() + ":" + score.getScore() + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void updateLeaderboardText(JTextArea leaderboardArea) {
        leaderboardArea.setText("");
        if (scores.isEmpty()) {
            leaderboardArea.append("No scores yet!");
        } else {
            for (int i = 0; i < Math.min(scores.size(), 10); i++) {
                Score score = scores.get(i);
                leaderboardArea.append((i + 1) + ". " + score.getName() + " - " + score.getScore() + "\n");
            }
        }
    }

    private void clearScores() {
        scores.clear();
        saveScores();
    }

    public void addScore(String name, int score) {
        scores.add(new Score(name, score));
        Collections.sort(scores, Comparator.comparingInt(Score::getScore).reversed());
        saveScores();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Leaderboard::new);
    }

    private static class Score {
        private final String name;
        private final int score;

        public Score(String name, int score) {
            this.name = name;
            this.score = score;
        }

        public String getName() {
            return name;
        }

        public int getScore() {
            return score;
        }
    }
}
