package GUI.GaphingTool;

import javax.swing.*;

public class ColorChooserDialog extends JDialog {

    private JColorChooser colorChooser;

    public ColorChooserDialog(Function f) {
        this.setLayout(null);
        this.setLocation(f.colorButton.getLocationOnScreen());
        colorChooser = new JColorChooser(f.colorButton.getBackground());
        colorChooser.setLocation(0, 0);
        colorChooser.setSize(colorChooser.getPreferredSize());
        JButton applyButton = new JButton("Apply");
        this.add(applyButton);
        JButton cancelButton = new JButton("Cancel");
        this.add(cancelButton);
        this.setSize((int) colorChooser.getPreferredSize().getWidth() + 17, (int) colorChooser.getPreferredSize().getHeight() + 50 + 36);
        applyButton.setBounds(getWidth() - 110, getHeight() - 45 - 38, 80, 40);
        cancelButton.setBounds(getWidth() - 200, getHeight() - 45 - 38, 80, 40);
        applyButton.addActionListener(l -> {
            f.color = colorChooser.getColor();
            this.setModal(false);
            f.resize();
            f.frame.getGraphFrame().repaint();
            this.dispose();
        });
        cancelButton.addActionListener(l -> {
            this.dispose();
        });
        this.setResizable(false);
        this.setIconImage(null);
        this.add(colorChooser);
        this.setModal(true);
        this.setVisible(true);
    }
}
