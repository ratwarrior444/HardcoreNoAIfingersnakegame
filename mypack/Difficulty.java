package mypack;

import java.awt.event.*;
import javax.swing.*;

public class Difficulty extends JFrame implements ActionListener, KeyListener {

    private final JButton easyButton;
    private final JButton mediumButton;
    private final JButton hardButton;

    public Difficulty() {
        setTitle("Difficulty Level");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        easyButton = new JButton("Easy");
        mediumButton = new JButton("Medium");
        hardButton = new JButton("Hard");

        easyButton.addActionListener(this);
        mediumButton.addActionListener(this);
        hardButton.addActionListener(this);

        add(Box.createVerticalGlue());
        add(easyButton);
        add(mediumButton);
        add(hardButton);
        add(Box.createVerticalGlue());

        setLocationRelativeTo(null); // Center the window
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == easyButton) {
            setVisible(false);
            // Easy: Slow (150ms), No Obstacles
            mypack.SnakeGame snakeGame = new mypack.SnakeGame(800, 600, 150, false);
            JFrame frame = new JFrame("Snake Game - Easy");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.getContentPane().add(snakeGame);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            snakeGame.requestFocus(); // Ensure game gets focus for key listeners
        } else if (e.getSource() == mediumButton) {
            setVisible(false);
            // Medium: Normal (100ms), With Obstacles
            mypack.SnakeGame snakeGame = new mypack.SnakeGame(800, 600, 100, true);
            JFrame frame = new JFrame("Snake Game - Medium");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.getContentPane().add(snakeGame);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            snakeGame.requestFocus();
        } else if (e.getSource() == hardButton) {
            setVisible(false);
            // Hard: Fast (60ms), With Obstacles
            mypack.SnakeGame snakeGame = new mypack.SnakeGame(800, 600, 60, true);
            JFrame frame = new JFrame("Snake Game - Hard");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.getContentPane().add(snakeGame);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            snakeGame.requestFocus();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Difficulty());
    }

    // KeyListener methods
    @Override
    public void keyPressed(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }
}
