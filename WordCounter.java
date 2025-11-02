import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WordCounter {

    public static int processText(StringBuffer textBuffer, String stopword) 
            throws InvalidStopwordException, TooSmallText {

        Pattern wordPattern = Pattern.compile("[a-zA-Z0-9']+");
        Matcher matcher = wordPattern.matcher(textBuffer);
        int wordCount = 0;
        boolean stopwordFound = false;

        while (matcher.find()) {
            wordCount++;
            String word = matcher.group();
            if (stopword != null && word.equalsIgnoreCase(stopword)) {
                stopwordFound = true;
                break;
            }
        }

        if (wordCount < 5) {
            throw new TooSmallText("TooSmallText: Only found " + wordCount + " words.");
        } else if (stopword != null && !stopwordFound) {
            throw new InvalidStopwordException(
                "InvalidStopwordException: Couldn't find stopword: " + stopword
            );
        } else {
            return wordCount;
        }
    }

    @SuppressWarnings("resource")
    public static StringBuffer processFile(String filePath) throws EmptyFileException {
        File file = new File(filePath);
        Scanner fileScanner = null;
        StringBuffer fileContent = new StringBuffer();

        while (true) {
            try {
                fileScanner = new Scanner(file);
                break;
            } catch (FileNotFoundException e) {
                System.out.println("File not found. Please enter a valid file path:");
                Scanner inputScanner = new Scanner(System.in);
                filePath = inputScanner.nextLine();
                file = new File(filePath);
            }
        }

        while (fileScanner.hasNextLine()) {
            fileContent.append(fileScanner.nextLine());
        }

        fileScanner.close();

        if (fileContent.length() == 0) {
            throw new EmptyFileException(filePath + " was empty");
        } else {
            return fileContent;
        }
    }

    public static void main(String[] args) {
        Scanner inputScanner = new Scanner(System.in);
        int choice = 0;

        while (choice != 1 && choice != 2) {
            System.out.println("Enter 1 to process a file or 2 to process text:");
            try {
                choice = Integer.parseInt(inputScanner.nextLine().trim());
            } catch (Exception e) {
                choice = 0;
            }
        }

        String stopword = null;
        if (args.length > 1) {
            stopword = args[1];
        }

        StringBuffer textBuffer;
        if (choice == 1) {
            String filePath = args[0];
            try {
                textBuffer = processFile(filePath);
            } catch (EmptyFileException e) {
                System.out.println(e);
                textBuffer = new StringBuffer("");
            }
        } else {
            textBuffer = new StringBuffer(args[0]);
        }

        try {
            int totalWords = processText(textBuffer, stopword);
            System.out.println("Found " + totalWords + " words.");
        } catch (InvalidStopwordException e) {
            System.out.println(e);
            System.out.println("Enter another stopword:");
            String newStopword = inputScanner.nextLine();
            try {
                int totalWords = processText(textBuffer, newStopword);
                System.out.println("Found " + totalWords + " words.");
            } catch (InvalidStopwordException | TooSmallText ex) {
                System.out.println(ex);
            }
        } catch (TooSmallText e) {
            System.out.println(e);
        }
    }
}
