package GUI;

import BackEnd.Calculator.Result;
import BackEnd.Constants;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.math.BigDecimal;
import java.math.MathContext;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class ResultLabel extends JPanel {

    private Result result;
    private final MainFrame frame;

    boolean isFraction;

    private final JLabel contentLabel;
    private final JScrollPane scrollPane;
    private final JLabel numLabel;
    private final JLabel denLabel;

    public ResultLabel(String text, MainFrame frame) {
        super();
        this.frame = frame;
        this.setLayout(null);
        this.setOpaque(false);
        numLabel = new JLabel();
        denLabel = new JLabel();
        contentLabel = new JLabel(text);
        numLabel.setVisible(false);
        denLabel.setVisible(false);
        numLabel.setOpaque(false);
        denLabel.setOpaque(false);
        numLabel.setHorizontalAlignment(SwingConstants.CENTER);
        denLabel.setHorizontalAlignment(SwingConstants.CENTER);
        numLabel.setVerticalAlignment(SwingConstants.TOP);
        denLabel.setVerticalAlignment(SwingConstants.TOP);
        // denLabel.setBorder(BorderFactory.createLineBorder(java.awt.Color.BLACK));
        // numLabel.setBorder(BorderFactory.createLineBorder(java.awt.Color.BLACK));
        // contentLabel.setBorder(BorderFactory.createLineBorder(java.awt.Color.BLACK));
        this.add(numLabel);
        this.add(denLabel);
        //this.add(contentLabel);
        contentLabel.setVerticalAlignment(SwingConstants.TOP);
        contentLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        contentLabel.setOpaque(true);

        scrollPane = new JScrollPane(contentLabel);


        //scrollPane.setBackground(java.awt.Color.RED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(5);
        scrollPane.setBorder(null);

        this.add(scrollPane);


        result = new Result(BigDecimal.ZERO, new MathContext(1), false);
        isFraction = frame.isFraction();
    }
    
    @Override
    public void paint(Graphics g) {
        super.paint(g);
        if(isFraction&&numLabel.isVisible()&&denLabel.isVisible()){
            g.drawLine(denLabel.getX(),denLabel.getY()-denLabel.getHeight()/5, denLabel.getX()+denLabel.getWidth(), denLabel.getY()-denLabel.getHeight()/5);
        }
    }

    public void setResult(Result result) {
        this.result = result;
        isFraction = frame.isFraction();
        if (frame.isFraction()) {
            showFraction();
        } else {
            showDecimal();
        }
    }

    public void swap() {
        if (isFraction) {
            showDecimal();
        } else {
            showFraction();
        }
        isFraction = !isFraction;
    }

    public void showDecimal() {
        numLabel.setVisible(false);
        denLabel.setVisible(false);
        contentLabel.setVisible(true);
        contentLabel.setText(this.result.getFormatedResult());
    }

    public void showFraction() {
        if (result.getFormatedFraction().contains("π") && result.getFormatedFraction().contains("/")) {
            int i = result.getFormatedFraction().indexOf('/');
            numLabel.setVisible(true);
            denLabel.setVisible(true);
            contentLabel.setVisible(false);
            contentLabel.setText(this.result.getFormatedFraction());
            numLabel.setText(result.getFormatedFraction().substring(0, i));
            denLabel.setText(result.getFormatedFraction().substring(i + 1, result.getFormatedFraction().length()));
        } else if (result.getFormatedFraction().contains("π")) {
            numLabel.setVisible(false);
            denLabel.setVisible(false);
            contentLabel.setVisible(true);
            contentLabel.setText(this.result.getFormatedFraction());
        } else if (result.getFormatedFraction().contains("/")) {
            numLabel.setVisible(true);
            denLabel.setVisible(true);
            contentLabel.setVisible(false);
            contentLabel.setText(this.result.getFormatedFraction());
            numLabel.setText(this.result.getFraction().getNumerator() + "");
            denLabel.setText(this.result.getFraction().getDenominator() + "");
        } else {
            showDecimal();
        }
    }

    public Result getResult() {
        return result;
    }

    public void setText(String text) {
        if (numLabel != null && denLabel != null && contentLabel != null) {
            contentLabel.setText(text);
            contentLabel.setVisible(true);
            numLabel.setVisible(false);
            denLabel.setVisible(false);
        }
    }

    public String getText() {
        if (contentLabel != null) {
            return contentLabel.getText();
        }
        return "";
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        super.setBounds(x, y, width, height);
        scrollPane.setBounds(0, 0, width, height);
        int w = (int)(Math.max((int) numLabel.getPreferredSize().getWidth(), (int) denLabel.getPreferredSize().getWidth())*1.1);
        numLabel.setBounds(width - w - 10, 0, w, height / 2);
        denLabel.setBounds(width - w - 10, height / 2, w, height / 2);
    }

    @Override
    public void setForeground(java.awt.Color fg) {
        if (numLabel != null && denLabel != null && contentLabel != null && scrollPane != null) {
            contentLabel.setForeground(fg);
            numLabel.setForeground(fg);
            denLabel.setForeground(fg);
        
            scrollPane.getHorizontalScrollBar().setUI(new BasicScrollBarUI() {
                @Override
                protected void configureScrollBarColors() {
                    this.thumbColor = Constants.Colors.BUTTON_DEFAULT_COLOR;
                    this.trackColor = Constants.Colors.BACKGROUND_DEFAULT_COLOR;
                }
            });
            JScrollBar jsb = scrollPane.getHorizontalScrollBar();
            for(Component c : jsb.getComponents()) {
                jsb.setBackground(Constants.Colors.BACKGROUND_DEFAULT_COLOR);
                jsb.remove(c);
            }
        }
    }

    @Override
    public void setBackground(java.awt.Color bg) {
        if (numLabel != null && denLabel != null && contentLabel != null && scrollPane != null) {
            numLabel.setBackground(bg);
            denLabel.setBackground(bg);
            contentLabel.setBackground(bg);
            scrollPane.getViewport().setBackground(bg);

            scrollPane.getHorizontalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = Constants.Colors.BUTTON_DEFAULT_COLOR;
                this.trackColor = Constants.Colors.BACKGROUND_DEFAULT_COLOR;
            }
            });
            JScrollBar jsb = scrollPane.getHorizontalScrollBar();
            for(Component c : jsb.getComponents()) {
                jsb.setBackground(Constants.Colors.BACKGROUND_DEFAULT_COLOR);
                jsb.remove(c);
                
            }
        } 
    }

    @Override
    public void setFont(Font f) {
        if (numLabel != null && denLabel != null && contentLabel != null) {
            contentLabel.setFont(f);
            numLabel.setFont(new Font(f.getFontName(), f.getStyle(), (int)(f.getSize() / 2.2)));
            denLabel.setFont(new Font(f.getFontName(), f.getStyle(), (int)(f.getSize() / 2.2)));
        }
    }
}