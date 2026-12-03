package GUI;
import BackEnd.Constants;
import java.awt.Font;
public class ArrowButton extends NumberButton{
    public ArrowButton(String text){
        super(text);
        this.setBackground(Constants.Colors.ARROW_COLOR_BUTTON);
    }
    @Override
    public void updateTextSize(){
        this.radius = (int)(Constants.Sizes.BUTTON_RADIUS*this.getHeight());
        double coef = 1.4/this.getText().length();
        if(this.getHeight()<this.getWidth()*coef)
            this.setFont(new Font(Constants.FONT_NAME, Font.BOLD, (int)(this.getHeight()*0.6)));
        else
            this.setFont(new Font(Constants.FONT_NAME, Font.BOLD, (int)(this.getWidth()*coef*0.6)));
    }
}
