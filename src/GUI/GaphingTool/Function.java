package GUI.GaphingTool;

import BackEnd.Calculator.StringCalculatorD;
import BackEnd.Calculator.Utilities;
import GUI.MainFrame;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseListener;
import java.io.File;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.*;

public class Function extends JPanel{

    private String finalEquation;
    public final MainFrame frame;
    public Color color;
    public boolean removeNext;
    private String name;
    public boolean isMain;
    private int currentPrecision = 4;

    public final JRadioButton enabledSwitch;
    private final JTextField textField;
    private final JButton removeButton;
    private final JButton editButton;
    public final JButton colorButton;

    private int caretPosition = -1;

    public class saveFunction{
        public saveFunction(String equation, String name, Color color){
            this.equation = equation;
            this.name = name;
            colorCode[0] = color.getRed();
            colorCode[1] = color.getGreen();
            colorCode[2] = color.getBlue();
        }
        public String equation;
        public String name; 
        public int[] colorCode = new int[3];
    }

    public Function(saveFunction function, MainFrame frame){
        this(function.equation, new Color(function.colorCode[0],function.colorCode[1],function.colorCode[2]), function.name, frame);
    }

    public Function(String equation, MainFrame frame) {
        this(equation, frame.getGraphFrame().getSidePanel().colors[frame.getGraphFrame().getFunctions().size() % frame.getGraphFrame().getSidePanel().colors.length],
                getNameFromLastName(!frame.getGraphFrame().getFunctions().isEmpty()
                        ? frame.getGraphFrame().getFunctions().getLast().getName()
                        : null),
                frame);
    }

    public Function(String equation, Color pColor, String pName, MainFrame pFrame) {
        color = pColor;
        name = pName;
        frame = pFrame;
        if(frame.getGraphFrame()!=null){
            for(Function f: frame.getGraphFrame().getFunctions())
                f.isMain=false;
            isMain = true;
        }
        frame.requestFocusInWindow();

        if ((equation + "  ").substring(1).startsWith("(x)=") && Character.isAlphabetic((equation + " ").charAt(0))) {
            this.name = equation.charAt(0) + "";
        } else if(Character.isAlphabetic((equation + " ").charAt(0))&&Character.isDigit((equation + " ").charAt(1))&&equation.contains("(x)=")){
            this.name = equation.substring(0, equation.indexOf("(x)="));
        } 

        setText(equation);
        if (frame.getGraphFrame() != null) {
            for (int i=0; i<frame.getGraphFrame().getFunctions().size(); i++) {
                if (frame.getGraphFrame().getFunctions().get(i).getName().equals(name)) {
                    name = getNameFromLastName(frame.getGraphFrame().getFunctions().get(i).getName());
                    i=0;
                }
            }
        }else{
            name = pName;
        }

        
        removeNext = false;
        this.setLayout(null);
        this.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        textField = new JTextField(name + "(x)=" + finalEquation);
        textField.setFont(new Font("Arial", Font.BOLD, 20));
        textField.setDisabledTextColor(new Color(100, 100, 100));
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                textField.requestFocusInWindow();
                for(Function f: frame.getGraphFrame().getFunctions())
                    f.isMain=false;
                isMain = true;
                frame.getGraphFrame().repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                textField.setEnabled(false);
            }
        });
        textField.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if(e.getClickCount()>=2){
                    editButton.doClick();
                }else{
                    for(Function f: frame.getGraphFrame().getFunctions())
                        f.isMain=false;
                    isMain = true;
                    frame.getGraphFrame().repaint();
                }

            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
            }
        });
        textField.addKeyListener(new KeyListener(){
            @Override
            public void keyTyped(KeyEvent e) {
                if(e.getKeyChar()==27){
                    textField.setEnabled(false);
                    for(Function f: frame.getGraphFrame().getFunctions())
                        f.isMain=false;
                }
            }

            @Override
            public void keyPressed(KeyEvent e) {
            }

            @Override
            public void keyReleased(KeyEvent e) {
                caretPosition = textField.getCaretPosition();
                setText(textField.getText());
                textField.setText(name + "(x)=" + finalEquation);
                frame.getGraphFrame().repaint();
                if(caretPosition>=0){
                    textField.setCaretPosition(caretPosition);
                }
            }
        });
            
        
        
        this.add(textField);
        textField.addActionListener(l -> {
            setText(textField.getText());
            textField.setText(name + "(x)=" + finalEquation);
            textField.setEnabled(false);
            frame.getGraphFrame().repaint();
        });
        enabledSwitch = new JRadioButton();
        enabledSwitch.setSelected(true);
        enabledSwitch.setOpaque(false);
        enabledSwitch.addActionListener(l -> {
            textField.setEnabled(false);
            frame.getGraphFrame().repaint();
        });
        colorButton = new JButton();
        colorButton.setLayout(null);
        colorButton.setFocusPainted(false);
        colorButton.add(enabledSwitch);
        colorButton.addActionListener(l -> {
            Color c = JColorChooser.showDialog(this, "Choose Color", color);
            if (c != null) {
                this.color = c;
            }
            resize();
            frame.getGraphFrame().repaint();
        });
        this.add(colorButton);
        ImageIcon icon;
        if (new File("bin.png").exists()) {
            icon = new ImageIcon("bin.png");
        } else {
            icon = new ImageIcon("app/bin.png");
        }
        removeButton = new JButton(icon);
        removeButton.setBorderPainted(true);
        removeButton.setContentAreaFilled(false);
        removeButton.setFocusPainted(true);
        removeButton.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        removeButton.addActionListener(l -> {
            if (frame.getGraphFrame() != null) {
                frame.getGraphFrame().setTitle("Graphing Tool");
            }
            removeNext = true;
            frame.getGraphFrame().getSidePanel().remove();
        });
        this.add(removeButton);
        if (new File("editPen.png").exists()) {
            icon = new ImageIcon("editPen.png");
        } else {
            icon = new ImageIcon("app/editPen.png");
        }
        editButton = new JButton(icon);
        editButton.setBorderPainted(true);
        editButton.setContentAreaFilled(false);
        editButton.setFocusPainted(true);
        editButton.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        editButton.addActionListener(l -> {
            if (frame.getGraphFrame() != null) {
                frame.getGraphFrame().setTitle("Graphing Tool");
            }
            textField.setEnabled(true);
            textField.requestFocusInWindow();
            textField.setSelectionStart(5);
            textField.setSelectionEnd(textField.getText().length());
        });
        this.add(editButton);

        resize();
        if (!textField.getText().endsWith("(x)=")) {
            textField.setEnabled(false);
        }

        addComponentListener((ComponentListener) new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent evt) {
                resize();
            }
        });
        this.setVisible(true);
        textField.requestFocusInWindow();
        ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
                executorService.schedule(() -> {
                    textField.requestFocusInWindow();
                }, 500, TimeUnit.MILLISECONDS);
    }

    public final void resize() {
        textField.setBounds(2, 2, getWidth() - getHeight() - 18 - 5, getHeight() - 4);
        editButton.setBounds(getWidth() - getHeight() - 18 - 2, 1, 18, 18);
        removeButton.setBounds(getWidth() - getHeight() - 18 - 2, 21, 18, 18);
        colorButton.setBounds(getWidth() - getHeight(), 0, getHeight(), getHeight());
        colorButton.setBackground(color);
        enabledSwitch.setBounds(getHeight() / 2 - 10, getHeight() / 2 - 10, 20, 20);
    }

    public String getEquation(){
        return finalEquation;
    }

    public saveFunction getSavedFunction(){
        return new saveFunction(finalEquation, name, color);
    }

    private void setText(String equation) {
        System.out.println(equation);
        if(frame.getGraphFrame()!=null){ 
            all:
            for(Function f: frame.getGraphFrame().getFunctions()){
                while(equation.contains(f.getName()+"(")&&
                    !f.getName().equals(name)&&
                    !Character.isAlphabetic(equation.charAt(equation.indexOf(f.getName())-1))&&
                    equation.charAt(equation.indexOf(f.getName())+f.getName().length())=='(')
                {
                    int pClosed = Utilities.getIndexOfParanthesesForward(equation,equation.indexOf(f.getName())+name.length());
                    if(pClosed>equation.length())
                        break all;
                    equation = equation.replace(equation.substring(equation.indexOf(f.getName()), pClosed+1),"("+
                    f.finalEquation.replaceAll("x", equation.substring(equation.indexOf(f.getName())+f.getName().length(), pClosed+1))+")");
                }
            }
        }
        System.out.println(equation);
        if (!equation.contains(")=")) {
            equation = name + "(x)=" + equation;
        }
        System.out.println(equation);
        if (equation.endsWith("(x)=")) {
            finalEquation = "";
        } else if ((equation + "  ").substring(1).startsWith("(x)=") && Character.isAlphabetic((equation + " ").charAt(0))) {
            finalEquation = equation.substring(5);
        } else if(Character.isAlphabetic((equation + " ").charAt(0))&&Character.isDigit((equation + " ").charAt(1))&&equation.contains("(x)=")){
            finalEquation = equation.substring(equation.indexOf("(x)=")+4);
        } else if (equation.contains("=")) {
            int equalPosition = 0;
            for (int i = 0; i < equation.length(); i++) {
                if (equation.charAt(i) == '=') {
                    equalPosition = i;
                }
            }
            if (equation.substring(equalPosition + 1, equation.length()).trim().equals("0")) {
                finalEquation = equation.substring(0, equalPosition);
            } else {
                finalEquation = equation.substring(0, equalPosition) + "-("
                        + equation.substring(equalPosition + 1, equation.length()) + ")";
            }
        } else {
            finalEquation = "";
        }
        System.out.println(equation);
    }

    public void paintTemp(Graphics g, double sizeOfOne, Point zeroPoint, long lastComputeTime) {
        int width = frame.getGraphFrame().getGraphPanel().getWidth();

        if(finalEquation.equals(""))
            return;

        int maxTime = 20;
        int minTime = 15;
        if(lastComputeTime<minTime&&currentPrecision > 1)
            currentPrecision--;
        else if(lastComputeTime>maxTime&&currentPrecision<20)
            currentPrecision++;
        String saveEquation = finalEquation;

        removeSliders();

        ArrayList<ArrayList<Integer>> xArrays = new ArrayList<>();
        ArrayList<ArrayList<Integer>> yArrays = new ArrayList<>();
        putEquatioToArrays(
            xArrays,
            yArrays,
            currentPrecision,
            width,
            sizeOfOne,
            zeroPoint
        );
        removeEmptyArrays(xArrays, yArrays);
        removeOutsideOfArray(xArrays, yArrays);
        if(currentPrecision<3)
           extendLimits(xArrays, yArrays, sizeOfOne, zeroPoint, 16-currentPrecision);
        paintLines(g, xArrays, yArrays);
        finalEquation = saveEquation;
    }

    public void paint(Graphics g, double sizeOfOne, Point zeroPoint) {
        int width = frame.getGraphFrame().getGraphPanel().getWidth();

        String saveEquation = finalEquation;
        if(finalEquation.equals(""))
            return;

        removeSliders();

        ArrayList<ArrayList<Integer>> xArrays = new ArrayList<>();
        ArrayList<ArrayList<Integer>> yArrays = new ArrayList<>();
        putEquatioToArrays(
            xArrays,
            yArrays,
            1,
            width,
            sizeOfOne,
            zeroPoint
        );
        removeEmptyArrays(xArrays, yArrays); 
        extendLimits(xArrays, yArrays, sizeOfOne, zeroPoint, 16);
        paintLines(g, xArrays, yArrays);
        finalEquation = saveEquation;
    }

    private void removeSliders(){
        for(Slider ss :frame.getGraphFrame().getSliders()){
            for(int i=0; i<finalEquation.length(); i++){
                if(finalEquation.charAt(i)==ss.getName().charAt(0)){
                    if((" "+finalEquation).charAt(i)!='t'&&(finalEquation+" ").charAt(i+1)!='s'&&(finalEquation+" ").charAt(i+1)!='c'&&(finalEquation+" ").charAt(i+1)!='t'){
                        finalEquation = finalEquation.substring(0, i)+ "("+ss.getValue()+")"+finalEquation.substring(i+1, finalEquation.length());
                        i+=("("+ss.getValue()+")").length()-1;
                    }
                }
            }
        }
    }

    private class LimitCalculator{
        private final String equation;
        private final double sizeOfOne;
        private final Point zeroPoint;
        public LimitCalculator(String equation, double sizeOfOne, Point zeroPoint){
            this.equation = equation;
            this.sizeOfOne = sizeOfOne;
            this.zeroPoint = zeroPoint;
        }
        public Integer getYValue(double xPixel){
            try {
                return toPixelY(new StringCalculatorD(equation.replaceAll("x", "(" + toDoubleX(xPixel, sizeOfOne, zeroPoint)+ ")"), frame.isRadiants(), "").getDoubleResult(), sizeOfOne, zeroPoint);
            } catch (Exception e) {
                return null;
            }
        }
    }

    /* private void removeUselessArrays(ArrayList<ArrayList<Integer>> xArrays, ArrayList<ArrayList<Integer>> yArrays){
        for(int i=0; i<yArrays.size(); i++){
            boolean top;
            boolean found = false;
            if(xArrays.get(i).get(0)<0)
                top=true;
            else if(yArrays.get(i).get(0)>frame.getGraphFrame().getHeight())
                top=false;
            else
                continue;

            for(int j=0; j<yArrays.get(i).size(); j++){
                if(top&&xArrays.get(i).get(j)>0)
                    found=true;
                else if(!top&&yArrays.get(i).get(0)<frame.getGraphFrame().getHeight())
                    found=true;
            }
        }
    } */

    private void removeOutsideOfArray(ArrayList<ArrayList<Integer>> xArrays, ArrayList<ArrayList<Integer>> yArrays){
        for(int i=0; i<yArrays.size();i++){
            if(yArrays.get(i).size()<=3){
                yArrays.remove(i);
                xArrays.remove(i);
                i--;
            }else 
            for(int j=2; j<yArrays.get(i).size()-2; j++){
                if( yArrays.get(i).get(j)>frame.getGraphFrame().getGraphPanel().getHeight() &&
                        (yArrays.get(i).get(j-2)>frame.getGraphFrame().getGraphPanel().getHeight()
                        &&
                        yArrays.get(i).get(j+2)>frame.getGraphFrame().getGraphPanel().getHeight())
                    ||
                    yArrays.get(i).get(j)<0&&
                        (yArrays.get(i).get(j-2)<0
                        &&
                        yArrays.get(i).get(j+2)<0)
                ){
                    xArrays.get(i).remove(j);
                    yArrays.get(i).remove(j);
                    j--;
                }
            }
        }
    }

    private void extendLimits(ArrayList<ArrayList<Integer>> xArrays, ArrayList<ArrayList<Integer>> yArrays, double sizeOfOne, Point zeroPoint, int digitCount){
        for(int i=0; i<xArrays.size()*2; i++){
            boolean isFirst = i%2==0;
            int index = (int)(i/2);
            double startPixel = isFirst?xArrays.get(index).getFirst():xArrays.get(index).getLast();
            if(startPixel<0||startPixel>frame.getGraphFrame().getGraphPanel().getWidth())
                continue;
            double currentPixel = startPixel;
            int derivativeState = beginingDerivativeState(yArrays, index, isFirst)?1:-1;
            ArrayList<ArrayList<Integer>> limitList = new ArrayList<>();
            limitList.add(new ArrayList<>());
            limitList.add(new ArrayList<>());
            LimitCalculator limitCalculator = new LimitCalculator(finalEquation, sizeOfOne,  zeroPoint);
            limitList.get(0).add((int)startPixel);
            limitList.get(1).add(limitCalculator.getYValue(currentPixel));
            for(int j=1; j<=10; j++){
                OUTER:
                for (int k = 0; k<digitCount; k++) {
                    double tempCurrentPixel = currentPixel;
                    if(isFirst){
                        tempCurrentPixel -=  Math.pow(10,-j);
                    }else{
                        tempCurrentPixel +=  Math.pow(10,-j);
                    }
                    Integer yValue = limitCalculator.getYValue(tempCurrentPixel);
                    if(yValue == null){
                        break;
                    }
                    if (isFirst) {
                        if (yValue>limitList.get(1).get(0)) {
                            switch (derivativeState) {
                                case 1 -> {
                                    limitList.get(0).add(0,(int)tempCurrentPixel);
                                    limitList.get(1).add(0,yValue);
                                }
                                case -1 -> {
                                    break OUTER;
                                }
                            }
                        } else if (yValue<limitList.get(1).get(0)) {
                            switch (derivativeState) {
                                case -1 -> {
                                    limitList.get(0).add(0,(int)tempCurrentPixel);
                                    limitList.get(1).add(0,yValue);
                                }
                                case 1 -> {
                                    break OUTER;
                                }
                            }
                        } else {
                            limitList.get(0).add(0,(int)tempCurrentPixel);
                            limitList.get(1).add(0,(int)yValue);
                        }
                    } else {
                        if (yValue<limitList.get(1).getLast()) {
                            switch (derivativeState) {
                                case 1 -> {
                                    limitList.get(0).add((int)tempCurrentPixel);
                                    limitList.get(1).add((int)yValue);
                                }
                                case -1 -> {
                                    break OUTER;
                                }
                            }
                        } else if (yValue>limitList.get(1).getLast()) {
                            switch (derivativeState) {
                                case -1 -> {
                                    limitList.get(0).add((int)tempCurrentPixel);
                                    limitList.get(1).add((int)yValue);
                                }
                                case 1 -> {
                                    break OUTER;
                                }
                            }
                        } else {
                            limitList.get(0).add((int)tempCurrentPixel);
                            limitList.get(1).add((int)yValue);
                        }
                    }
                    currentPixel = tempCurrentPixel;
                }
            }
            extendLists2(xArrays, yArrays, limitList, index, isFirst);
        }
    }

    private boolean beginingDerivativeState(ArrayList<ArrayList<Integer>> yArrays, int index, boolean isFirst){
        if(isFirst){
            int i = 0;
            while(i<yArrays.get(index).size()-2&&yArrays.get(index).get(i).equals(yArrays.get(index).get(i+1))){
                i++;
            }
            return yArrays.get(index).get(i)>yArrays.get(index).get(i+1);
        }else{
            int i=yArrays.get(index).size()-1;
            while(i>1&&yArrays.get(index).get(i).equals(yArrays.get(index).get(i-1))){
                i--;
            }
            return yArrays.get(index).get(i)<yArrays.get(index).get(i-1);
        }  
    }

    private void extendLists2(ArrayList<ArrayList<Integer>> xArrays, ArrayList<ArrayList<Integer>> yArrays, ArrayList<ArrayList<Integer>> tempList, int index, boolean isFirst){
        if(isFirst){
            for(int i=tempList.get(0).size()-1; i>=0; i--){
                yArrays.get(index).add(0, tempList.get(1).get(i));
                xArrays.get(index).add(0, tempList.get(0).get(i));
            }
        }else{
            for(int i=0; i<tempList.get(0).size(); i++){
                yArrays.get(index).add(tempList.get(1).get(i));
                xArrays.get(index).add(tempList.get(0).get(i));
            }
        }
    }

    private void removeEmptyArrays(ArrayList<ArrayList<Integer>> xArrays, ArrayList<ArrayList<Integer>> yArrays){
        for (int i = xArrays.size() - 1; i >= 0; i--) {
            if (xArrays.get(i).size() <= 2) {
                xArrays.remove(i);
                yArrays.remove(i);
            }
        }
    }

    private void putEquatioToArrays(ArrayList<ArrayList<Integer>> xArrays, ArrayList<ArrayList<Integer>> yArrays, int precision, int width, double sizeOfOne, Point zeroPoint){
        xArrays.add(new ArrayList<>());
        yArrays.add(new ArrayList<>());
        for(int i = 0;i<width;i+=precision){
            int j=i;
            try{
                int currentYPixel =  toPixelY(new StringCalculatorD(finalEquation.replaceAll("x", "(" + toDoubleX(j, sizeOfOne, zeroPoint)+ ")"), frame.isRadiants(), "").getDoubleResult(), sizeOfOne, zeroPoint);                
                yArrays.getLast().add(
                    currentYPixel
                );
                if(yArrays.getLast().size()>2&&Math.abs(yArrays.getLast().getLast()-yArrays.getLast().get(yArrays.getLast().size()-2))>frame.getGraphFrame().getHeight()){
                    yArrays.getLast().remove(yArrays.getLast().size()-1);
                    throw new Exception();
                }
                if(yArrays.getLast().size()>2&&Math.abs(yArrays.getLast().getLast()-yArrays.getLast().get(yArrays.getLast().size()-2))>50&&Math.signum(yArrays.getLast().getLast()-yArrays.getLast().get(yArrays.getLast().size()-2))!=Math.signum(yArrays.getLast().get(yArrays.getLast().size()-2)-yArrays.getLast().get(yArrays.getLast().size()-3))){
                    yArrays.getLast().remove(yArrays.getLast().size()-1);
                    throw new Exception();
                }
                xArrays.getLast().add((int)i);
            }
            catch(Exception e){
                xArrays.add(new ArrayList<>());
                yArrays.add(new ArrayList<>());
            }
        }
    }

    private void paintLines(Graphics g, ArrayList<ArrayList<Integer>> xArrays, ArrayList<ArrayList<Integer>> yArrays){
        Graphics2D g2 = (Graphics2D)g;
        //setRendering(g2);
        for(int i=0; i<xArrays.size(); i++){
            if(isMain){
                g2.setStroke(new BasicStroke(4.9f));
                g2.setColor(Color.LIGHT_GRAY);
                g2.drawPolyline(xArrays.get(i).stream().mapToInt(j -> j).toArray(), yArrays.get(i).stream().mapToInt(j -> j).toArray(), xArrays.get(i).size()); 
            }
            g2.setStroke(new BasicStroke(3));
            g2.setColor(color);
            g2.drawPolyline(xArrays.get(i).stream().mapToInt(j -> j).toArray(), yArrays.get(i).stream().mapToInt(j -> j).toArray(), xArrays.get(i).size());
            g2.setStroke(new BasicStroke(1));
        }
        //disableRendering(g2);
    }

    private int toPixelY(double number, double sizeOfOne, Point zeroPoint){
        int intValue = -(int)Math.round(((number*sizeOfOne)-zeroPoint.y));
        double doubleValue = -((number*sizeOfOne)-zeroPoint.y);
        if(doubleValue - intValue*1.0 >1.0 || doubleValue - intValue*1.0 <-1.0) {
            throw new IllegalArgumentException();
        }
        return intValue;
    }

    public int toPixelX(double number, double sizeOfOne, Point zeroPoint){
        return (int)Math.round(((number*sizeOfOne)-zeroPoint.x));
    }

    private double toDoubleX(double pixel, double sizeOfOne, Point zeroPoint){
        return (pixel-zeroPoint.getX())/sizeOfOne;
    }

    public double toDoubleY(double pixel, double sizeOfOne, Point zeroPoint){
        return -(pixel-zeroPoint.getY())/sizeOfOne;
    }
    @Override
    public String getName() {
        return name;//retrun name =)
    }

/*     private void setRendering(Graphics2D g2){
        //g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }

    private void disableRendering(Graphics2D g2){
        //g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    } */

    public static String getNameFromLastName(String lastName) {
        if (lastName != null && lastName.length() > 0) {
            int number = 0;
            if (lastName.length() > 1)
                number = Integer.parseInt(lastName.substring(1));

            String letter;
            if (lastName.charAt(0) == 'w') {
                letter = "f";
                number++;
            } else
                letter = "fghijklmnopqrstuvw".charAt("fghijklmnopqrstuvw".indexOf(lastName.charAt(0) + "") + 1) + "";
            return letter + ((number + "").equals("0") ? "" : (number + ""));
        }
        return "f";
    }
    @Override
    public void setEnabled(boolean b){
        enabledSwitch.setSelected(b);
    }

    public String getFinalEquation(){
        return finalEquation;
    }
}
