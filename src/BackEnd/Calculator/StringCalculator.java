/*
 * Known Errors:
 */
package BackEnd.Calculator;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;

import BackEnd.Constants;
import ch.obermuhlner.math.big.BigDecimalMath;


public class StringCalculator {
    private final String calculateString;
    private final String ansValue; 
    private final boolean isRadiants;
    private boolean piPossible;
    private final String function;
    private final ArrayList<String> FUNCTION_LIST;
    private static  MathContext mathContext;
    private final BigDecimal E;
    public StringCalculator(String stringToCalculate){
        this(stringToCalculate,20, "", true, "");
    }
    public StringCalculator(String stringToCalculate, String pAnsValue){
        this(stringToCalculate,20, pAnsValue, true, "");
    }
    /* public StringCalculator(String stringToCalculate, int precision, String ansValue, boolean isRadiants){
        this(stringToCalculate,20, ansValue, true, "");
    } */
    public StringCalculator(String stringToCalculate, int precision, String ansValue, boolean isRadiants, String function){
        calculateString = stringToCalculate;
        this.function = function;
        if(!ansValue.equals(""))
            this.ansValue = "("+ansValue+")";
        else 
            this.ansValue="";
        this.isRadiants=isRadiants;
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
        piPossible= false;
        mathContext = new MathContext(precision);
        E = Constants.E;
    }

    private BigDecimal getTempResult(){
        String str = calculateString.replaceAll(" ","");
        BigDecimal d;
        if(!isParantheseCorrect(str))
            throw new IllegalArgumentException("Paranthese Error");
        str = removeLetters(str);
        str = removePi(str);
        str = removeE(str);
        str = replaceAnsValue(str);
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
        if((d.doubleValue()+"").equals("Infinity"))
            throw new IllegalArgumentException("Calculated number too big");
        return d;
    }
    public Result getResult(){
        return new Result(getTempResult(), mathContext, piPossible);
    }
    public double getDoubleResult(){
        return getTempResult().doubleValue();
    }
    private BigDecimal getResultFromFormatedString(String formatedString){
        if(formatedString.equals(""))
            throw new IllegalArgumentException("getting result from Null String not Possible");
        formatedString = calculatePowers(formatedString);
        formatedString = removeFunctions(formatedString);
        formatedString = removeParantheses(formatedString);
        return calculateBasic(formatedString);
    }
    private String removePi(String piString){
        if(piString.contains("π")||piString.contains("PI")||piString.contains("Pi")||piString.contains("pi"))
            piPossible=true;
        else
            return piString;
        return piString
        .replaceAll("π", "("+BigDecimalMath.pi(mathContext)+")")
        .replaceAll("PI","("+BigDecimalMath.pi(mathContext)+")")
        .replaceAll("Pi","("+BigDecimalMath.pi(mathContext)+")")
        .replaceAll("pi","("+BigDecimalMath.pi(mathContext)+")")
        ;
    }
    private String removeE(String eString){
        return eString.replaceAll("e", "("+E+")");
    }
    private String replaceAnsValue(String ansString){
        if(ansValue.equals("")&&ansString.contains("Ans"))
            throw new NullPointerException("No ansValue given");
        return ansString.replaceAll("Ans", ansValue);
    }
    private String removeLetters(String letterString){
        return letterString
        .replaceAll("zero","(0)")
        .replaceAll("one","(1)")
        .replaceAll("two","(2)")
        .replaceAll("three","(3)")
        .replaceAll("four","(4)")
        .replaceAll("five","(5)")
        .replaceAll("six","(6)")
        .replaceAll("seven","(7)")
        .replaceAll("eight","(8)")
        .replaceAll("nine","(9)")
        .replaceAll("ten","(10)")
        .replaceAll("plus","+")
        .replaceAll("minus","-")
        .replaceAll("times","*")
        .replaceAll("dividedby","/")
        .replaceAll("null","(0)")
        .replaceAll("eent","(1)")
        .replaceAll("zwee","(2)")
        .replaceAll("drai","(3)")
        .replaceAll("veier","(4)")
        .replaceAll("fennef","(5)")
        .replaceAll("secks","(6)")
        .replaceAll("sieven","(7)")
        .replaceAll("aacht","(8)")
        .replaceAll("neng","(9)")
        .replaceAll("zeng","(10)")
        .replaceAll("plus","+")
        .replaceAll("minus","-")
        .replaceAll("mol","*")
        .replaceAll("gedeelt","/")
        ;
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
        return logString;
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
                if(new BigDecimal(1).divide(getResultFromFormatedString(power), mathContext).remainder(BigDecimal.TWO, mathContext).doubleValue()==1&&getResultFromFormatedString(base).compareTo(BigDecimal.ZERO)<0){
                    result = "-"+BigDecimalMath.pow(getResultFromFormatedString(base).abs(), getResultFromFormatedString(power), mathContext);
                }else
                    result = ""+BigDecimalMath.pow(getResultFromFormatedString(base), getResultFromFormatedString(power), mathContext);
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
                BigDecimal result = getResultFromFormatedString(basicString);
                BigDecimal toDegrees = (new BigDecimal("180")).divide(BigDecimalMath.pi(mathContext), mathContext);
                int action=255;
                if(functionString.substring(0, i).endsWith("sqrt")){
                    result = BigDecimalMath.sqrt(result, mathContext);
                    action = 0;
                }else if(functionString.substring(0, i).endsWith("!")){
                    if(!result.remainder(BigDecimal.ONE).equals(BigDecimal.ZERO))
                        throw new IllegalArgumentException("Factoriel Error");
                    result = factoriel(result);
                    action =1;
                }else if(functionString.substring(0, i).endsWith("round")){
                    result.setScale(1, RoundingMode.HALF_UP);
                    action = 2;
                }else if(functionString.substring(0, i).endsWith("asin")){
                    if(isRadiants){
                        result = BigDecimalMath.asin(result, mathContext);
                        piPossible = true;
                    }else
                        result = BigDecimalMath.asin(result, mathContext).multiply(toDegrees,mathContext);
                    action = 3;
                }else if(functionString.substring(0, i).endsWith("sin")){
                    if(isRadiants){
                        if(result.remainder(BigDecimalMath.pi(mathContext)).equals(BigDecimal.ZERO))
                            result = BigDecimal.ZERO;
                        else
                            result = BigDecimalMath.sin(result,mathContext);
                    }else{
                        if(result.remainder(new BigDecimal("180")).equals(BigDecimal.ZERO))
                            result = BigDecimal.ZERO;
                        else
                            result = BigDecimalMath.sin(result.divide(toDegrees, mathContext), mathContext);
                    }
                    action = 4;
                }else if(functionString.substring(0, i).endsWith("acos")){
                    if(isRadiants){
                        result = BigDecimalMath.acos(result, mathContext);
                        piPossible=true;
                    }else
                        result = BigDecimalMath.acos(result, mathContext).multiply(toDegrees,mathContext);
                    action = 5;
                }else if(functionString.substring(0, i).endsWith("cos")){
                    if(isRadiants){
                        if(result.remainder(BigDecimalMath.pi(mathContext)).equals(BigDecimalMath.pi(mathContext).divide(new BigDecimal("2"),mathContext)))
                            result = BigDecimal.ZERO;
                        else
                            result = BigDecimalMath.cos(result,mathContext);
                    }else{
                        if(result.remainder(new BigDecimal("180")).equals(new BigDecimal("90")))
                            result = BigDecimal.ZERO;
                        else
                            result = BigDecimalMath.cos(result.divide(toDegrees, mathContext), mathContext);
                    }
                    action = 6;
                }else if(functionString.substring(0, i).endsWith("atan")){
                    if(isRadiants)
                        result = BigDecimalMath.atan(result, mathContext);
                    else
                        result = BigDecimalMath.atan(result, mathContext).multiply(toDegrees, mathContext);
                    action = 7;
                }else if(functionString.substring(0, i).endsWith("tan")){
                    if(isRadiants)
                        result = BigDecimalMath.tan(result,mathContext);
                    else
                        result = BigDecimalMath.tan(result.divide(toDegrees, mathContext), mathContext);
                    action = 8;
                }else if(functionString.substring(0, i).endsWith("f")){
                    result = new StringCalculator(function.replaceAll("x", "("+result+")")).getResult().getDecimal();
                    action = 9;
                }else if(functionString.substring(0, i).endsWith("ln")){
                    result = new BigDecimal(Math.log(result.doubleValue()));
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
    private BigDecimal calculateBasic(String numberString){
        //puts String to an array of numbers and symbols what to do
        ArrayList<BigDecimal> numbers = convertStringToDoubleArrayList(numberString);
        ArrayList<Character> actions = convertStringToChracacterArrayList(numberString);
        //makes multiplications
        for(int i=0; i<numbers.size(); i++){
            if(actions.get(i)=='*'){
                numbers.set(i-1, numbers.get(i-1).multiply(numbers.get(i)));
                numbers.remove(i);
                actions.remove(i);
                i--;
            }
            if(actions.get(i)=='/'){
                if (numbers.get(i).equals(BigDecimal.ZERO)) 
                    throw new IllegalArgumentException("Division by zero");
                numbers.set(i-1, numbers.get(i-1).divide(numbers.get(i), mathContext));
                numbers.remove(i);
                actions.remove(i);
                i--;
            }
        }
        //adds the rest and returns the sum
        BigDecimal result=BigDecimal.ZERO;
        for(BigDecimal number:numbers)
            result = result.add(number);
    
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
    private ArrayList<BigDecimal> convertStringToDoubleArrayList(String pInputString){
        String inputString = " " + pInputString.replaceAll(" ","") + " ";
        ArrayList<BigDecimal> numbers = new ArrayList<>();
        char[] characterArray = inputString.toCharArray();
        String currentNumber = "";
        boolean isNextNegative=false;
        for(int i=0; i<characterArray.length; i++){
            if(Character.isDigit(characterArray[i])||characterArray[i]=='.'||characterArray[i]=='E'||(characterArray[i]=='-'&&characterArray[i-1]=='E')||(characterArray[i]=='+'&&characterArray[i-1]=='E')/* ||(characterArray[i]=='(') */){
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
                    numbers.add(new BigDecimal(currentNumber));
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
    private BigDecimal factoriel(BigDecimal currentValue){
        BigDecimal sum = BigDecimal.ONE;
        for(long i=1; i<=currentValue.doubleValue(); i++){
            sum = sum.multiply(new BigDecimal(i));
        }
        return sum;
    }
}