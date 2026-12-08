package BackEnd.FileSaving;

import BackEnd.Constants;
import GUI.MainFrame;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;

import javax.swing.JOptionPane;

public class FileIO {

    private static SaveFile saveFile;
    private static final String DATA_FILE_LOCATION = "C://ProgramData//CalculatorAd";
    private static final String DATA_FILE_PATH = "C://ProgramData//CalculatorAd//DataFile.json";
    private static final String ERROR_LOG_FILE_PATH = "C://ProgramData//CalculatorAd//ErrorLog.txt";

    public static void begin() {
        Gson gson = new Gson();
        saveFile = gson.fromJson(getContentFromFile(), SaveFile.class);
        if (saveFile == null) {
            addContentToFile(Constants.DEFAULT_SAVE_FILE);
            saveFile = Constants.DEFAULT_SAVE_FILE;
        }
    }

    public static void checkFiles() throws Exception {
        if (!new File(DATA_FILE_PATH).isFile()) {
            throw new Exception("Datafile does not exist");
        }
        if (!new File(ERROR_LOG_FILE_PATH).isFile()) {
            throw new Exception("Logfile does not exist");
        }
        if (new File(DATA_FILE_PATH).length() < 100) {
            throw new Exception("Datafile is Empty");
        }
    }

    @SuppressWarnings("deprecation")
    public static SaveFile getSavedFile() {
        if (saveFile == null) {
            Object[] options = { "Show Savefile", "Show Logfile", "Ok", "Cancel" };
            int choice = JOptionPane.showOptionDialog(
                    null, // Parent component (null means center on screen)
                    "Startup File Error", // Message to display
                    "Error", // Dialog title
                    JOptionPane.YES_NO_OPTION, // Option type (Yes, No, Cancel)
                    JOptionPane.ERROR_MESSAGE, // Message type (question icon)
                    null, // Custom icon (null means no custom icon)
                    options, // Custom options array
                    options[2] // Initial selection
            );
            switch (choice) {
                case 0 -> {
                    try {
                        Runtime runtime = Runtime.getRuntime();
                        runtime.exec("C:\\Windows\\notepad.exe C://ProgramData//CalculatorAd//DataFile.json");
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(null,
                                "unknown Error while opening notepad\ncheck if notepad is installed correctly\nAdress of File: C:/ProgramData/CalculatorAd/DataFile.json",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
                case 1 -> {
                    try {
                        Runtime runtime = Runtime.getRuntime();
                        runtime.exec("C:\\Windows\\notepad.exe C://ProgramData//CalculatorAd//ErrorLog.txt");
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(null,
                                "unknown Error while opening notepad\ncheck if notepad is installed correctly\nAdress of File: C:/ProgramData/CalculatorAd/DataFile.json",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
                case 2 -> {
                    return Constants.DEFAULT_SAVE_FILE;
                }
                case 3 -> {
                    System.exit(0);
                }
            }
        }
        return saveFile;
    }

    public static void onClose(SaveFile saveFile) {
        addContentToFile(saveFile);
    }

    private static String getContentFromFile() {
        if (!new File(DATA_FILE_PATH).isFile() || !new File(ERROR_LOG_FILE_PATH).isFile()) {
            createContentFileAndDirectory();
        }
        String text = "";
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(DATA_FILE_PATH), "UTF-8"))) {
            while (true) {
                String s = reader.readLine();
                if (s == null) {
                    break;
                }
                text += s;
            }
            reader.close();
        } catch (Exception e) {
            throw new IllegalArgumentException("Could not read from file");
        }
        return text;
    }

    private static void createContentFileAndDirectory() {
        try {
            new File(DATA_FILE_LOCATION).mkdirs();
            new File(DATA_FILE_PATH).createNewFile();
            new File(ERROR_LOG_FILE_PATH).createNewFile();
            addContentToFile(
                    Constants.DEFAULT_SAVE_FILE);
        } catch (IOException ex) {
            throw new IllegalArgumentException("Could not create File or Directory");
        }
    }

    private static void addContentToFile(SaveFile saveFile) {
        if (saveFile == null) {
            writeToLogFile(new Exception("Savefile null"), " [ Fileinput Error ] : ");
            return;
        }
        Gson gson = new Gson();
        String s = gson.toJson(saveFile);
        if (s.isEmpty()) {
            writeToLogFile(new Exception("Savefile Empty"), " [ Fileinput Error ] : ");
            return;
        }
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(DATA_FILE_PATH), StandardCharsets.UTF_8))) {
            writer.write(s);
            writer.close();
            writeToLogFile(new Exception("File Success"), " [ Fileinput Success ] : ");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "saving files: " + e.toString(), "Error", JOptionPane.ERROR_MESSAGE);
            writeToLogFile(new Exception("Saving failed"), " [ Fileinput Error ] : ");
        }
    }

    @SuppressWarnings("ConvertToTryWithResources")
    public static void writeToLogFile(Exception e, String calculation) {
        String currentText = "";
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(ERROR_LOG_FILE_PATH), "UTF-8"));
            while (true) {
                String s = reader.readLine();
                if (s == null) {
                    break;
                }
                if (!s.equals(" ")) {
                    currentText += ("\n" + s);
                }
            }
            reader.close();

            @SuppressWarnings("deprecation")
            Locale locale = new Locale("fr", "FR");
            DateFormat dateFormat = DateFormat.getDateInstance(DateFormat.DEFAULT, locale);
            String date = dateFormat.format(new Date());
            DateFormat tf = DateFormat.getTimeInstance(DateFormat.DEFAULT, locale);
            String time = tf.format(new Date());
            BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(ERROR_LOG_FILE_PATH), StandardCharsets.UTF_8));
            if (currentText.length() < 100000) {
                writer.write(("\ntime: " + time + "\nDate: " + date + "\nCalculation: [" + calculation + "]:\n\n"
                        + e.toString() + "  at:  \n" + Arrays.toString(e.getStackTrace()).replaceAll(", ", ", \n")
                        + "\n\n---------------------------------------------------------------\n" + currentText));
            } else {
                writer.write(("\ntime: " + time + "\nDate: " + date + "\nCalculation: [" + calculation + "]:\n\n"
                        + e.toString() + "  at:  \n" + Arrays.toString(e.getStackTrace()).replaceAll(", ", ", \n")
                        + "\n\n\n"));
            }
            writer.close();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null,
                    "unknown Error while writing unknown Error to log-file:\n" + ex.toString(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("deprecation")
    public static void showQuestionDialog(Exception e, MainFrame frame) {
        writeToLogFile(e, " [ Very unknown Error ] : ");
        Object[] options = { "Yes", "No" };
        int choice = JOptionPane.showOptionDialog(
                frame, // Parent component (null means center on screen)
                "Unknown Error, show message?", // Message to display
                "Error", // Dialog title
                JOptionPane.YES_NO_OPTION, // Option type (Yes, No, Cancel)
                JOptionPane.ERROR_MESSAGE, // Message type (question icon)
                null, // Custom icon (null means no custom icon)
                options, // Custom options array
                options[1] // Initial selection (default is "Cancel")
        );
        if (choice == 0) {
            try {
                Runtime runtime = Runtime.getRuntime();
                runtime.exec("C:\\Windows\\notepad.exe C://ProgramData//CalculatorAd//ErrorLog.txt");
            } catch (IOException ex) {
                System.err.println(
                        "There is no hope left, Unknown error while handling unknown error to write unknown error to log file, \n please give up in life it's not worth to try again, it is only getting worse");
            }
        }
    }

}
