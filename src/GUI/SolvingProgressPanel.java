package GUI;

import BackEnd.Constants;
import java.awt.*;
import javax.swing.*;

public class SolvingProgressPanel extends JPanel {

    private final JProgressBar progressBar;
    private final JLabel textLabel;
    private final JLabel percentLabel;
    private int percent;

    public SolvingProgressPanel() {
        super();

        progressBar = new JProgressBar();
        progressBar.setBounds(50, 0, 70, 20);
        this.add(progressBar);

        textLabel = new JLabel("Solving: ");
        textLabel.setBounds(0, 0, 50, 20);
        this.add(textLabel);

        percentLabel = new JLabel("0%");
        percentLabel.setBounds(130, 0, 30, 20);
        this.add(percentLabel);

        percent = 0;
        this.setOpaque(false);
        this.setSize(160, 20);
        this.setLayout(null);
    }

    public void setValue(int value) {
        percent = value;
        percentLabel.setText(percent + "%");
        progressBar.setValue(percent);
        this.revalidate();
        this.repaint(); 
    }

    public void updateColors() {
        progressBar.setForeground(Color.GREEN);
        progressBar.setBackground(Constants.Colors.BACKGROUND_DEFAULT_COLOR);

        textLabel.setForeground(Constants.Colors.FONT_COLOR);

        percentLabel.setForeground(Constants.Colors.FONT_COLOR);
    }
}
