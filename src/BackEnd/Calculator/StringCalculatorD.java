/*
 * Known Errors:
 */
package BackEnd.Calculator;
import java.util.ArrayList;



public class StringCalculatorD {
    private final String calculateString;
    private final boolean isRadiants;
    private final String function;
    private final ArrayList<String> FUNCTION_LIST;
    private final String ansValue;

    public StringCalculatorD(String stringToCalculate){
        this(stringToCalculate,"", true, "");
    }

    public StringCalculatorD(String stringToCalculate, boolean isRadiants, String function){
        this(stringToCalculate, "", isRadiants, function);
    }
    public StringCalculatorD(String stringToCalculate, String ansValue, boolean isRadiants, String function){
        calculateString = stringToCalculate;
        this.function = function;
        this.isRadiants=isRadiants;
        if(!ansValue.equals(""))
            this.ansValue = "("+ansValue+")";
        else
            this.ansValue = "";
        FUNCTION_LIST = new ArrayList<>();
        FUNCTION_LIST.add("sqrt");
        FUNCTION_LIST.add("!");
        FUNCTION_LIST.add("round");
        FUNCTION_LIST.add("asin");
        FUNCTION_LIST.add("sin");
        FUNCTION_LIST.add("acos");
        FUNCTION_LIST.add("cos");
        FUNCTION_LIST.add("atan");
        FUNCTION_LIST.add("tan"); 
        FUNCTION_LIST.add("f");
        FUNCTION_LIST.add("ln");
    }
   
    public double getDoubleResult(){
        String str = calculateString.replaceAll(" ","");
        double d;
        if(!isParantheseCorrect(str))
            throw new IllegalArgumentException("Paranthese Error");
        str = removePi(str);
        str = replaceAnsValue(str);
        str = removeE(str);
        str = replaceLog(str);
        str = addParanthesesToFactoriel(str);
        str = moveFactorielToFront(str);
        str = addParanthesesToFunctions(str);
        str = addParanthesesToPower(str);
        str = addMultiplicationToParantheses(str);
        str = addBracketsToPower(str);
        str = calculatePowers(str);
        str = removeFunctions(str);
        str = removeParantheses(str);
        d=calculateBasic(str);
        if((d+"").equals("Infinity"))
            throw new IllegalArgumentException("Calculated number too big");
        return d;
    }

    private double getResultFromFormatedString(String formatedString){
        if(formatedString.equals(""))
            throw new IllegalArgumentException("getting result from Null String not Possible");
        formatedString = calculatePowers(formatedString);
        formatedString = removeFunctions(formatedString);
        formatedString = removeParantheses(formatedString);
        return calculateBasic(formatedString);
    }
    private String replaceAnsValue(String ansString){
        if(ansValue.equals("")&&ansString.contains("Ans"))
            throw new NullPointerException("No ansValue given");
        return ansString.replaceAll("Ans", ansValue);
    }
    private String removePi(String piString){
        if(!(piString.contains("π")||piString.contains("PI")||piString.contains("Pi")||piString.contains("pi")))
            return piString;
        return piString
        .replaceAll("π", "("+Math.PI+")")
        .replaceAll("PI","("+Math.PI+")")
        .replaceAll("Pi","("+Math.PI+")")
        .replaceAll("pi","("+Math.PI+")");
    }
    private String removeE(String eString){
        return eString.replaceAll("e", "("+Math.E+")");
    }
    private String addParanthesesToFactoriel(String factorielString){
        if(!factorielString.contains("!"))
            return factorielString.replace(" ","");
        factorielString = " "+ factorielString.replaceAll(" ","")+" ";
        for(int i=factorielString.length()-1; i>=0; i--){
            if(factorielString.charAt(i)=='!'){
                if(factorielString.charAt(i-1)!=')'&&!Character.isDigit(factorielString.charAt(i-1)))
                    throw new IllegalArgumentException("Empty Factoriel");
                if(factorielString.charAt(i-1)==')'){
                    for(String s: FUNCTION_LIST){
                        if(factorielString.substring(0, Utilities.getIndexOfParanthesesBackward(factorielString, i-1)).endsWith(s)){
                            factorielString=Utilities.addToString(factorielString, ")", i-1);
                            factorielString=Utilities.addToString(factorielString, "(", Utilities.getIndexOfParanthesesBackward(factorielString, i-1)-(s.length()+1));
                            break;
                        }
                    }
                }else{
                    factorielString=Utilities.addToString(factorielString, ")", i); 
                    int j=i-1;
                    while(j>0&&(Character.isDigit(factorielString.charAt(j))||factorielString.charAt(j)=='E'||factorielString.charAt(j)=='.'))
                        j--;
                    factorielString=Utilities.addToString(factorielString, "(", j+1);       
                }
            }
        }
        return factorielString.trim();
    }
    private String addParanthesesToFunctions(String functionString){
        if(!(functionString.contains("sqrt")||
            functionString.contains("round")||
            functionString.contains("sin")||
            functionString.contains("cos")||
            functionString.contains("tan")||
            functionString.contains("!")||
            functionString.contains("f")||
            functionString.contains("ln")
        )){
            return functionString.replace(" ","");
        }
        functionString = " "+functionString.replaceAll(" ","")+" ";
        for(int i=functionString.length(); i>0; i--){
            if(functionString.substring(0, i).endsWith("sqrt")||
            functionString.substring(0, i).endsWith("round")||
            functionString.substring(0, i).endsWith("sin")||
            functionString.substring(0, i).endsWith("cos")||
            functionString.substring(0, i).endsWith("tan")||
            functionString.substring(0, i).endsWith("asin")||
            functionString.substring(0, i).endsWith("acos")||
            functionString.substring(0, i).endsWith("atan")||
            functionString.substring(0, i).endsWith("!")||
            functionString.substring(0, i).endsWith("f")||
            functionString.substring(0, i).endsWith("ln")
            ){
                int j=i-1;
                while(Character.isAlphabetic(functionString.charAt(j))||functionString.charAt(j)=='!')
                    j--;
                functionString = Utilities.addToString(functionString, "(", j+1);
                functionString = Utilities.addToString(functionString, ")", Utilities.getIndexOfParanthesesForward(functionString, i+1)+1);
                i+=1;
            }
        }
        return functionString.trim();
    }
    private String addParanthesesToPower(String powerString){
        if(!powerString.contains("^")){
            return powerString.replace(" ","");
        }
        powerString = " "+ powerString.replaceAll(" ","")+" ";
        for(int i=0; i<powerString.length()-1; i++){
            if(powerString.charAt(i)=='^'&&powerString.charAt(i-1)!=')'){
                powerString = Utilities.addToString(powerString, ")", i);
                powerString = Utilities.addToString(powerString, "(", Utilities.getIndexOfStartOfNumber(powerString, i-1));
            }
        }
        return powerString.trim();
    }
    private String addMultiplicationToParantheses(String inputString){
        inputString = " "+ inputString.replaceAll(" ","")+" ";
        for(int i=0; i<inputString.length(); i++){
            if(inputString.charAt(i)=='('){
                int j=i;
                boolean multiplicationNeeded=true;
                while(j>0&&!Character.isDigit(inputString.charAt(j))){
                    if(inputString.charAt(j)=='+'||inputString.charAt(j)=='-'||inputString.charAt(j)=='*'||inputString.charAt(j)=='/'||inputString.charAt(j)=='^')
                        multiplicationNeeded=false;
                    j--;
                }
                if(multiplicationNeeded&&Character.isDigit(inputString.charAt(j))&&inputString.charAt(j+1)!='E'){
                    inputString=Utilities.addToString(inputString, "*", j+1);
                    i++;
                }
            }else if(inputString.charAt(i)==')'){
                int j=i;
                boolean multiplicationNeeded = true;
                while(j<inputString.length()-1&&!Character.isDigit(inputString.charAt(j))&&inputString.charAt(j)!='('){
                    if(inputString.charAt(j)=='+'||inputString.charAt(j)=='-'||inputString.charAt(j)=='*'||inputString.charAt(j)=='/'||inputString.charAt(j)=='^')
                        multiplicationNeeded=false;
                    j++;
                }
                if((inputString+" ").charAt(i+1)!=')'&&multiplicationNeeded&&(Character.isDigit(inputString.charAt(j))||inputString.charAt(j)=='(')){
                    inputString=Utilities.addToString(inputString, "*", i+1);
                    i++;
                }
            }
        }
        return inputString.trim();
    }
    private String addBracketsToPower(String powerString){
        if(!powerString.contains("^")){
            return powerString.replace(" ","");
        }
        powerString = " "+powerString.replaceAll(" ", "")+" ";
        for(int i=0; i<powerString.length(); i++){
            if(powerString.charAt(i)=='^'){
                int j=i+1;
                while(powerString.charAt(j)!='+'&&!(powerString.charAt(j)=='-'&&!(j==i+1||powerString.charAt(j-1)=='E'))&&powerString.charAt(j)!='*'&&powerString.charAt(j)!='/'&&j<powerString.length()-1){
                    if(powerString.charAt(j)==')'&&((powerString+" ").charAt(j+1)!='^'||Utilities.getIndexOfParanthesesBackward(powerString, j)!=i+1))
                        break;
                    if(powerString.charAt(j)=='(')
                        j=Utilities.getIndexOfParanthesesForward(powerString, j);
                    j++;
                }
                powerString = Utilities.addToString(powerString, "]", j);
                powerString = Utilities.addToString(powerString, "[", i+1);
                i+=2;
            }
        }
        return powerString.trim();
    }   
    private String replaceLog(String logString){
        if(!logString.contains("log")){
            return logString.replace(" ","");
        }
        logString = " "+logString.replaceAll(" ", "")+" ";
        for(int i=0; i<logString.length(); i++){
            if(logString.substring(0,i).endsWith("log")){
                String insertString;
                int baseStart = i;
                int baseEnd;
                int numStart;
                int numEnd;
                if(logString.charAt(baseStart)=='('){
                    baseEnd = Utilities.getIndexOfParanthesesForward(logString, baseStart)+1;
                }else{
                    baseEnd = Utilities.getIndexOfEndOfNumber(logString, baseStart)+1;
                }
                numStart = baseEnd;
                if(logString.charAt(numStart)!='('){
                    throw new IllegalArgumentException("log doesn't have patrantheses");
                }
                numEnd = Utilities.getIndexOfParanthesesForward(logString, numStart);
                String base = logString.substring(baseStart, baseEnd);
                String number = logString.substring(numStart+1, numEnd);
                insertString = "ln("+number+")/ln("+base+")";
                logString = logString.substring(0,baseStart-3)+insertString+logString.substring(numEnd+1, logString.length());
            }
        }
        return logString.trim();
    }        
    private String moveFactorielToFront(String factorielString){
        if(!factorielString.contains("!")){
            return factorielString.replace(" ","");
        }
        factorielString = factorielString.replaceAll(" ", "");
        for(int i=0; i<factorielString.length(); i++){
            if(factorielString.charAt(i)=='!'){
                int j=i;
                int pCounter=0;
                while(j>0){
                    if(factorielString.charAt(j)=='('){
                        pCounter++;
                        if(pCounter == 0)
                            break;
                    }else if(factorielString.charAt(j)==')'){
                        pCounter--;
                    }
                    j--;
                }
                factorielString=Utilities.removeFromString(factorielString, i);
                factorielString=Utilities.addToString(factorielString, "!", j);
                i++;
            }
        }
        return factorielString.trim();
    }
    private String calculatePowers(String powerString){
        if(!powerString.contains("^")){
            return powerString.replace(" ","");
        }
        powerString = " "+ powerString.replaceAll(" ","")+ " ";
        for(int i=powerString.length()-1; i>=0; i--){
            if(powerString.charAt(i)=='^'){
                String before = powerString.substring(0, Utilities.getIndexOfParanthesesBackward(powerString, i-1));
                String after = powerString.substring(Utilities.getIndexOfBracetForward(powerString, i+1)+1, powerString.length());
                String base = powerString.substring(Utilities.getIndexOfParanthesesBackward(powerString, i-1)+1, i-1);
                String power = powerString.substring(i+2, Utilities.getIndexOfBracetForward(powerString, i+1));
                String result;
                if((1.0/getResultFromFormatedString(power))%2==1&&getResultFromFormatedString(base)<0){
                    result = "-"+Math.pow(Math.abs(getResultFromFormatedString(base)), getResultFromFormatedString(power));
                }else
                    result = ""+Math.pow(getResultFromFormatedString(base), getResultFromFormatedString(power));
                i=Utilities.getIndexOfParanthesesBackward(powerString, i-1)+1;
                powerString = before+result+after;
            }
        }
        return powerString.trim();
    }
    private String removeFunctions(String functionString){
        if(!(functionString.contains("sqrt")||
            functionString.contains("round")||
            functionString.contains("sin")||
            functionString.contains("cos")||
            functionString.contains("tan")||
            functionString.contains("!")||
            functionString.contains("f")||
            functionString.contains("ln")
        )){
            return functionString.replace(" ","");
        }
        functionString= functionString.replaceAll(" ","");
        for(int i=functionString.length()-1; i>=0; i--){
            if(
                functionString.substring(0, i).endsWith("sqrt")||
                functionString.substring(0, i).endsWith("round")||
                functionString.substring(0, i).endsWith("sin")||
                functionString.substring(0, i).endsWith("cos")||
                functionString.substring(0, i).endsWith("tan")||
                functionString.substring(0, i).endsWith("asin")||
                functionString.substring(0, i).endsWith("acos")||
                functionString.substring(0, i).endsWith("atan")||
                functionString.substring(0, i).endsWith("!")||
                functionString.substring(0, i).endsWith("f")||
                functionString.substring(0, i).endsWith("ln")
            ){
                int j=i;
                while(functionString.charAt(j)!='('&&j<functionString.length()-1)
                    j++;
                if(j==functionString.length()-1)
                    throw new IllegalArgumentException("No Number in Function");
                int pCounter=0;
                int k=j;
                while(k<=functionString.length()-1){
                    if(functionString.charAt(k)=='(')
                        pCounter++;
                    if(functionString.charAt(k)==')'){
                        pCounter--;
                        if(pCounter<=0)
                            break;
                    }
                    k++;
                }
                String basicString = functionString.substring(j,k+1);
                double result = getResultFromFormatedString(basicString);
                double toDegrees = 180/Math.PI;
                int action=255;
                if(functionString.substring(0, i).endsWith("sqrt")){
                    result = Math.sqrt(result);
                    action = 0;
                }else if(functionString.substring(0, i).endsWith("!")){
                    if(result%1!=0)
                        throw new IllegalArgumentException("Factoriel Error");
                    result = factoriel(result);
                    action = 1;
                }else if(functionString.substring(0, i).endsWith("round")){
                    result = Math.round(result);
                    action = 2;
                }else if(functionString.substring(0, i).endsWith("asin")){
                    if(isRadiants){
                        result = Math.asin(result);
                    }else
                        result = Math.asin(result)*toDegrees;
                    action = 3;
                }else if(functionString.substring(0, i).endsWith("sin")){
                    if(isRadiants){
                        if(result%Math.PI==0)
                            result = 0;
                        else
                            result = Math.sin(result);
                    }else{
                        if(result%180==0)
                            result = 0;
                        else
                            result = Math.sin(result/toDegrees);
                    }
                    action = 4;
                }else if(functionString.substring(0, i).endsWith("acos")){
                    if(isRadiants){
                        result = Math.acos(result);
                    }else
                        result = Math.acos(result)*toDegrees;
                    action = 5;
                }else if(functionString.substring(0, i).endsWith("cos")){
                    if(isRadiants){
                        if(result%Math.PI == Math.PI/2.0)
                            result =0;
                        else
                            result = Math.cos(result);
                    }else{
                        if(result%180==90)
                            result = 0;
                        else
                            result = Math.cos(result/toDegrees);
                    }
                    action = 6;
                }else if(functionString.substring(0, i).endsWith("atan")){
                    if(isRadiants)
                        result = Math.atan(result);
                    else
                        result = Math.atan(result)*toDegrees;
                    action = 7;
                }else if(functionString.substring(0, i).endsWith("tan")){
                    if(isRadiants)
                        result = Math.tan(result);
                    else
                        result = Math.tan(result/toDegrees);
                    action = 8;
                }else if(functionString.substring(0, i).endsWith("f")){
                    result = new StringCalculatorD(function.replaceAll("x", "("+result+")")).getDoubleResult();
                    action = 9;
                }else if(functionString.substring(0, i).endsWith("ln")){
                    result = Math.log(result);
                    action = 10;
                }
                int originalLength = functionString.length();
                functionString = functionString.substring(0,i-FUNCTION_LIST.get(action).length()) + result +functionString.substring(k+1, originalLength);
                i=i-FUNCTION_LIST.get(action).length();
            }
        }
        return functionString.trim();
    }
    private String removeParantheses(String parantheseString){
        parantheseString=parantheseString.replaceAll(" ","");
        if(!isParantheseCorrect(parantheseString))
            throw new IllegalArgumentException("Paranthese Eror While removing");
        String tempString = " "+parantheseString.replaceAll(" ","")+" ";
        while(tempString.contains("(")&&tempString.contains(")")){
            int i = tempString.indexOf(")");
            while(tempString.charAt(i)!='(')
                i--;
            String before = tempString.substring(0,i);
            String calculateInput = tempString.substring(i+1,tempString.indexOf(")"));
            String after = tempString.substring(tempString.indexOf(")")+1, tempString.length());
            tempString = before + calculateBasic(calculateInput) + after;
        }
        return tempString.trim();
    }
    private double calculateBasic(String numberString){
        //puts String to an array of numbers and symbols what to do
        ArrayList<Double> numbers = convertStringToDoubleArrayList(numberString);
        ArrayList<Character> actions = convertStringToChracacterArrayList(numberString);
        //makes multiplications
        for(int i=0; i<numbers.size(); i++){
            if(actions.get(i)=='*'){
                numbers.set(i-1, numbers.get(i-1)*numbers.get(i));
                numbers.remove(i);
                actions.remove(i);
                i--;
            }
            if(actions.get(i)=='/'){
                if (numbers.get(i)==0.0) 
                    throw new IllegalArgumentException("Division by zero");
                numbers.set(i-1, numbers.get(i-1)/numbers.get(i));
                numbers.remove(i);
                actions.remove(i);
                i--;
            }
        }
        //adds the rest and returns the sum
        double result=0;
        for(double number:numbers)
            result+=number;
    
        return result;
    }
    public boolean isParantheseCorrect(String inputString){
        int openCounter=0;
        int closeCounter=0;
        for(int i=0; i<inputString.length(); i++){
            if(inputString.charAt(i)=='('&&(inputString+" ").charAt(i+1)==')')
                return false;
            if(inputString.charAt(i)=='(')
                openCounter++;
            if(inputString.charAt(i)==')')
                closeCounter++;
            if(closeCounter>openCounter)
                return false;
        }
        return closeCounter==openCounter;
    }
    private ArrayList<Double> convertStringToDoubleArrayList(String pInputString){
        String inputString = " " + pInputString.replaceAll(" ","") + " ";
        ArrayList<Double> numbers = new ArrayList<>();
        char[] characterArray = inputString.toCharArray();
        String currentNumber = "";
        boolean isNextNegative=false;
        for(int i=0; i<characterArray.length; i++){
            if(Character.isDigit(characterArray[i])||characterArray[i]=='.'||characterArray[i]=='E'||(characterArray[i]=='-'&&characterArray[i-1]=='E')/* ||(characterArray[i]=='(') */){
                if(isNextNegative){
                    currentNumber="-";
                    isNextNegative=false;
                }
                currentNumber+=characterArray[i];
            }else if(characterArray[i]=='+'||characterArray[i]=='-'||characterArray[i]=='*'||characterArray[i]=='/'||characterArray[i]==' '){
                if(isNextNegative&&characterArray[i]=='-')
                    isNextNegative=false;
                else if(!isNextNegative&&characterArray[i]=='-')
                    isNextNegative=true;
                if(!currentNumber.isEmpty())
                    numbers.add(Double.valueOf(currentNumber));
                currentNumber = "";
            }else{
                throw new IllegalArgumentException("Illegal Argument: "+pInputString);
            }
        }
        return numbers;
    }
    private ArrayList<Character> convertStringToChracacterArrayList(String pInputString){
        String inputString = " "+pInputString.replaceAll(" ","")+" ";
        ArrayList<Character> actions = new ArrayList<>();
        actions.add('+');
        for(int i=1; i<inputString.length(); i++){
            if((inputString.charAt(i)=='-'||inputString.charAt(i)=='+')&&Character.isDigit(inputString.charAt(i-1))&&inputString.charAt(i+1)!=' ')
                actions.add('+');
            else if((inputString.charAt(i)=='*'||inputString.charAt(i)=='/')&&Character.isDigit(inputString.charAt(i-1))&&inputString.charAt(i+1)!=' ')
                actions.add(inputString.charAt(i));
            else if((inputString.charAt(i)=='*'||inputString.charAt(i)=='/')&&!Character.isDigit(inputString.charAt(i-1))&&inputString.charAt(i+1)!=' ')
                throw new IllegalArgumentException("not a Digit in fornt of * or /");
            else if((inputString.charAt(i)=='*'||inputString.charAt(i)=='/'||inputString.charAt(i)=='+'||inputString.charAt(i)=='-')&&inputString.charAt(i+1)==' ')
                throw new IllegalArgumentException("String ends with Symbol");
        }
        return actions;
    }
    public static String getFormatedNumber(double result){
        if(String.valueOf(result).equals("Infinity")||String.valueOf(result).equals("NaN"))
            throw new IllegalArgumentException("Number too large or not a Number");
        result = roundNumber(result);
        if(result%1==0&&!String.valueOf(result).contains("E")){
            return (long)result+"";
        }
        return result+"";
    }
    private static double roundNumber(double result){
        if(String.valueOf(result).contains("E-")){
            return Math.round(result *1000000000)/1000000000.0;
        }else if(!String.valueOf(result).contains("E")){
            return Math.round(result *1000000000)/1000000000.0;
        }
        return result;
    }
    private double factoriel(double currentValue){
        double sum = 1;
        for(double i=1; i<=currentValue; i++){
            sum*=i;
        }
        return sum;
    }
}