package GUI;
import BackEnd.Constants;
public class FunctionButton extends NumberButton{
    public FunctionButton(String text){
        super(text);
        this.setBackground(Constants.Colors.FUNCTION_COLOR_BUTTON);
    }
}
