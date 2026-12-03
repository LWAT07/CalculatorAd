// https://htmlcolorcodes.com/color-picker/
package BackEnd;

import BackEnd.FileSaving.SaveFile;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;

public class Constants {
    public static class Colors{
        public static Color BACKGROUND_DEFAULT_COLOR = new Color(180,180,180);
        public static Color DISPLAY_DEFAULT_COLOR = new Color(235,240,248);
        public static Color BUTTON_DEFAULT_COLOR = new Color(115,115,115);
        public static Color FUNCTION_COLOR_BUTTON = new Color(150,150,150);
        public static Color ARROW_COLOR_BUTTON = new Color(0xacbeff);
        public static Color BLUE_BUTTON_COLOR = new Color(43,90,255);
        public static Color FONT_COLOR = new Color(255,255,255);
        public static Color PREV_FONT_COLOR = new Color(120,120,120);
        public static Color BORDER_COLOR = new Color(0,0,0);
        public static void light(){
            BACKGROUND_DEFAULT_COLOR = new Color(180,180,180);
            DISPLAY_DEFAULT_COLOR = new Color(235,240,248);
            BUTTON_DEFAULT_COLOR = new Color(115,115,115);
            FUNCTION_COLOR_BUTTON = new Color(150,150,150);
            ARROW_COLOR_BUTTON = new Color(0xacbeff);
            BLUE_BUTTON_COLOR = new Color(43,90,255);
            FONT_COLOR = new Color(0,0,0);
            PREV_FONT_COLOR = new Color(120,120,120);
            BORDER_COLOR = new Color(0,0,0);
        }
        public static void dark(){
            BACKGROUND_DEFAULT_COLOR = new Color(55,55,55);
            DISPLAY_DEFAULT_COLOR = new Color(100,100,100);
            BUTTON_DEFAULT_COLOR = new Color(40,40,40);
            FUNCTION_COLOR_BUTTON = new Color(90,90,90);
            ARROW_COLOR_BUTTON = new Color(43,90,255);
            BLUE_BUTTON_COLOR = new Color( 38, 85, 255 );
            FONT_COLOR = new Color(255,255,255);
            PREV_FONT_COLOR = new Color(200,200,200);
            BORDER_COLOR = new Color(0,0,0);
        }
    }
    public static class Sizes{
        public static final Rectangle DEFAULT_BOUNDS = new Rectangle(100,100,700,700);
        public static final Rectangle DEFAULT_GBOUNDS = new Rectangle(100,100,1600,900);
        public static final Dimension MINIMUM_SIZE = new Dimension(430,300);
        public static final int OUTSIDE_BORDER = 15;
        public static final double BUTTON_RADIUS = 0.35;
        public static final double MENU_WIDTH = 0.35;
        public static final int MENU_MAX = 400;
        public static final int MENU_MIN = 200;
        public static class Display{
            public static final double DISPLAY_HEIGHT = 0.32;
            public static final double FUNCTION_HEIGHT = 0.225;
            public static final double ARROW_HEIGHT = 0.09;
        }
    }
    public static final String PI = "3.14159265358979323846264338327950288419716939937510582097494459230781640628620899862803482534211706798214808651328230664709384460955058223172535940812848111745028410270193852110555964462294895493038196442881097566593344612847564823378678316527120190914564856692346034861045432664821339360726024914127372458700660631558817488152092096282925409171536436789259036001133053054882046652138414695194151160943305727036575959195309218611738193261179310511854807446237996274956735188575272489122793818301194912";
    private static final String EP = "2.718281828459045235360287471352662497757247093699959574966967627724076630353547594571382178525166427427466391932003059921817413596629043572900334295260595630738132328627943490763233829880753195251019011573834187930702154089149934884167509244761460668082264800168477411853742345442437107539077744992069916463002646066679655331501080342340779660079307969981354527053575760057699829046132176484166962991910841353270868595478664588911360454802079542822527855852230021637964961722214165125166633661557250260";
    public static final BigDecimal E = new BigDecimal(EP);
    public static final int DECIMAL_PLACES = 300;
    public static final String[] NUMBER_BUTTON_ARRAY  = {" 7 "," 8 "," 9 "," <- "," AC "," 4 "," 5 "," 6 "," * "," / "," 1 "," 2 "," 3 "," + "," - "," 0 "," . ","*10^()"," Ans "," = "};
    public static final String[] DEFAULT_NUMBER_ARRAY = {" 7 "," 8 "," 9 "," 4 "," 5 "," 6 "," 1 "," 2 "," 3 "," 0 "," . "," Ans ", " * "," / "," + "," - "};
    public static final String[] SYMBOL_ARRAY = {" + "," - "," * "," / "};
    public static final String[] NOT_REPLACE_ARRAY = {" * "," / ", "*10^()", " ^ "," ! "};
    public static final String[] FUNCTION_BUTTON_ARRAY = {
        " asin() "," acos() "," atan() "," ! ",
        " sin() "," cos() "," tan() "," sqrt() ",
        " f(x)= ", " e ", " ln() ", " log()",
        " ^ "," ( "," ) "," π ",
        };
    public static final String[] ARROW_BUTTON_ARRAY = {"↑","←","↓","→"};
    public static final String FONT_NAME = "Calibri";
    public static final int ENTER_BUTTON_INDEX = 19;

    public static final SaveFile DEFAULT_SAVE_FILE = new SaveFile(
                            Constants.Sizes.DEFAULT_BOUNDS,
                            Constants.Sizes.DEFAULT_GBOUNDS,
                            0,
                            0,
                            BigDecimal.ZERO,
                            true,
                            true,
                            true,
                            true,
                            true,
                            "Hello World!",
                            0.01,
                            -200,
                            200,
                            0,
                            "",
                            Constants.Sizes.MENU_WIDTH,
                            new ArrayList<>(),
                            new ArrayList<>(),
                            true
                    );
}
