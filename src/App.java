/*
 * known Errors:
 *  arcsin and asin
 *  g(x) = f(x)...
 *  0/x=0
 *  1^0
 * (9)!(9!+8)!
 *  deleting f(x)= in graphing tool
 * 
* Todo
    * vertical lines 
    * darkmode graphing tool
    * intesects showing on line
    * selecting lines
    * new display
    * new keyboard
    * equations in graphing tool
    * if in graphing tool
    * show full bigdecimal with s=d
    * 
 */

import BackEnd.FileSaving.*;
import GUI.*;

public class App {

    public static void main(String[] args) {
        MainFrame f = null;
        try {
            FileIO.begin();
            f = new MainFrame(FileIO.getSavedFile());
            f.setVisible(true);
        } catch (Exception e) {
            FileIO.showQuestionDialog(e, f);
        }
    }
}
