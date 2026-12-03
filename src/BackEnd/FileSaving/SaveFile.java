package BackEnd.FileSaving;

import GUI.GaphingTool.Function;
import java.awt.Rectangle;
import java.math.BigDecimal;
import java.util.ArrayList;

public class SaveFile {

    private final Rectangle bounds;
    private final Rectangle gBounds;
    private final int extendedState;
    private final int gExtendedState;
    private final BigDecimal ansValue;
    private final boolean isRadiants;
    private final boolean isDark;
    private final boolean isPower;
    private final boolean isPrev;
    private final boolean isFraction;
    private final String startUpText;
    private final double eqPrecision;
    private final long eqMin;
    private final long eqMax;
    private final int piHighScore;
    private final String savedFunction;
    private final double optionsPanelWidth;
    private final ArrayList<String> historyList;
    private final ArrayList<Function.saveFunction> savedFunctions;
    private final boolean saveFunction;
    

    public SaveFile(
            Rectangle bounds,
            Rectangle gBounds,
            int extendedState,
            int gExtendedState,
            BigDecimal ansValue,
            boolean isRadiants,
            boolean isDark,
            boolean isPower,
            boolean isPrev,
            boolean isFraction,
            String startUpText,
            double eqPrecision,
            long eqMin,
            long eqMax,
            int piHighScore,
            String savedFunction,
            double optionsPanelWidth,
            ArrayList<String> historyList,
            ArrayList<Function.saveFunction> savedFunctions,
            boolean saveFunction
        ) {
        this.bounds = bounds;
        this.gBounds = gBounds;
        this.extendedState = extendedState;
        this.gExtendedState = gExtendedState;
        this.ansValue = ansValue;
        this.isRadiants = isRadiants;
        this.isDark = isDark;
        this.isPower = isPower;
        this.isPrev = isPrev;
        this.isFraction = isFraction;
        this.startUpText = startUpText;
        this.eqMin = eqMin;
        this.eqMax = eqMax;
        this.eqPrecision = eqPrecision;
        this.piHighScore = piHighScore;
        this.savedFunction = savedFunction;
        this.optionsPanelWidth = optionsPanelWidth;
        this.historyList = historyList;
        this.savedFunctions = savedFunctions;
        this.saveFunction = saveFunction;
    }

    public Rectangle getBounds() {
        if (bounds == null) {
            return BackEnd.Constants.Sizes.DEFAULT_BOUNDS;
        }
        return bounds;
    }

    public int getExtendedState() {
        return extendedState;
    }

    public BigDecimal getAnsValue() {
        return ansValue;
    }

    public boolean isRadiants() {
        return isRadiants;
    }

    public boolean isDark() {
        return isDark;
    }

    public boolean isPower() {
        return isPower;
    }

    public boolean isPrev() {
        return isPrev;
    }

    public boolean isFraction() {
        return isFraction;
    }

    public long getEqMin() {
        return eqMin;
    }

    public long getEqMax() {
        return eqMax;
    }

    public double getEqPrecision() {
        return eqPrecision;
    }

    public String getStartUpText() {
        return startUpText;
    }

    public int getPiHighScore() {
        return piHighScore;
    }

    public ArrayList<String> getHistoryList() {
        if (historyList == null) {
            return new ArrayList<>();
        }
        return historyList;
    }

    public String getSavedFunction() {
        if (savedFunction == null) {
            return "";
        }
        return savedFunction;
    }

    public double getOptionsPanelWidth() {
        return optionsPanelWidth;
    }

    public Rectangle getgBounds() {
        if (gBounds == null) {
            return BackEnd.Constants.Sizes.DEFAULT_GBOUNDS;
        }
        return gBounds;
    }

    public int getgExtendedState() {
        return gExtendedState;
    }

    public ArrayList<Function.saveFunction> getSavedFunctions() {
        return savedFunctions;
    }

    public boolean isSaveFunction() {
        return saveFunction;
    }
}
