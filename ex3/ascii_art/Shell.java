package ascii_art;

import ascii_output.AsciiOutput;
import ascii_output.ConsoleAsciiOutput;
import ascii_output.HtmlAsciiOutput;
import image.Image;
import image.ImageProcessor;
import image_char_matching.SubImgCharMatcher;

import java.io.IOException;

/**
 * This class represents a shell for interacting with the ASCII art generator.
 */
public class Shell {
    /**
     * The ASCII chars array from 0 to 9.
     * Used as the default character set for the ASCII art generator.
     *
     */
    public static final char[] DEAFAULT_ASCII_CHARS = {'0', '1', '2', '3', '4', '5', '6', '7', '9', '8'};
    /**
     * The prompt message displayed to the user in the console.
     */
    public static final String PROMPT_MESSAGE = ">>> ";
    /**
     * The message to exit the program.
     */
    public static final String EXIT_MESSAGE = "exit ";
    /**
     * The command to show the list of ASCII characters.
     */
    public static final String CHARS_MESSAGE = "chars ";
    /**
     * The command to add a character to the ASCII set.
     */
    public static final String ADD_MESSAGE = "add ";
    /**
     * The command to remove a character from the ASCII set.
     */
    public static final String REMOVE_MESSAGE = "remove ";
    /**
     * The command to add or remove all printable ASCII characters.
     */
    public static final String ALL_MESSAGE = "all";
    /**
     * The command to change the resolution of the ASCII art.
     */
    public static final String RESOLUTION_MESSAGE = "res ";
    /**
     * The default resolution for the ASCII art generation.
     */
    public static final int DEFAULT_RESOLUTION = 2;
    /**
     * The command to increase the resolution setting up rounding.
     */
    public static final String UP_MESSAGE = "up";
    /**
     * The command to decrease the resolution or setting down rounding .
     */
    public static final String DOWN_MESSAGE = "down";
    /**
     * The command for setting absolute rounding.
     */
    public static final String ABSOLUTE_ROUND = "abs";
    /**
     * The command to change the rounding method.
     */
    public static final String ROUND_MESSAGE = "round ";
    /**
     * The command to add or remove the space character.
     */
    public static final String SPACE_MESSAGE = "space";
    /**
     * Represents the space character.
     */
    public static final String SPACE = " ";
    /**
     * Represents the hyphen sign used for specifying character ranges.
     */
    public static final String HYPHEN = "-";
    /**
     * The command to choose the output method for displaying the ASCII art.
     */
    public static final String OUTPUT_MESSAGE = "output ";
    /**
     * The option to display the ASCII art in HTML format.
     */
    public static final String HTML_OPTION = "html";
    /**
     * The name of the HTML file to which the ASCII art will be written.
     */
    public static final String HTML_FILE_NAME = "out.html";
    /**
     * The font to be used for HTML output.
     */
    public static final String HTML_FONT = "Courier New";
    /**
     * The option to display the ASCII art in the console.
     */
    public static final String CONSOLE_OPTION = "console";
    /**
     * The command to run the ASCII art generation algorithm.
     */
    public static final String RUN_ASCII_ALGORITHM = "asciiArt ";
    /**
     * The error message for an incorrect format from user input.
     */
    public static final String INCORRECT_FORMAT_MESSAGE = "Did not %sdue to incorrect format.";

    /**
     * The error message for an invalid command.
     */
    public static final String COMMAND_ERROR_MESSAGE = "execute ";
    /**
     * The error message for a resolution out of range.
     */
    public static final String RESOLUTION_OUT_OF_RANGE_MESSAGE = "Did not change resolution due to " +
            "exceeding boundaries.";
    /**
     * The message indicating that the resolution has been successfully set.
     */
    public static final String RESOLUTION_SET = "Resolution set to %s.";
    /**
     * The error message for an invalid resolution command.
     */
    public static final String RESOLUTION_ERROR_MESSAGE = "change resolution ";
    /**
     * The error message for an invalid output command.
     */
    public static final String OUTPUT_ERROR_MESSAGE =
            "change output ";
    /**
     * The error message for running the ASCII algorithm with a small charset.
     */
    public static final String ASCII_ALGORITHM_ERROR_MESSAGE = "Did not execute. Charset is too small.";

    /**
     * The error message for an invalid rounding command.
     */
    public static final String ROUND_ERROR_MESSAGE =
            "change rounding ";
    /**
     * The factor by which to increase the resolution.
     */
    public static final int FACTOR_TWO = 2;

    private final SubImgCharMatcher subImgCharMatcher;
    private AsciiOutput outPut;
    private ImageProcessor imageProcessor;

    /**
     * Constructs a new Shell instance and initializes the output to the console.
     */
    public Shell() {
        this.outPut = new ConsoleAsciiOutput();
        this.subImgCharMatcher = new SubImgCharMatcher(DEAFAULT_ASCII_CHARS);
    }

    /**
     * Runs the ASCII art shell interface.
     * @param imageName The name of the image file to be processed.
     */
    public void run(String imageName) {
        Image image;
        try {
            image = new Image(imageName);
        } catch (IOException e) {
            return;
        }
        this.imageProcessor = new ImageProcessor(image, DEFAULT_RESOLUTION);
        String userInput;
        do {
            System.out.print(PROMPT_MESSAGE);
            userInput = KeyboardInput.readLine();
            try {
                processCommand(userInput);
            } catch (IncorrectFormatIOException | InvalidOperationException e) {
                System.out.println(e.getMessage());
            }
        } while (!userInput.equals(EXIT_MESSAGE.trim()) && !userInput.startsWith(EXIT_MESSAGE));
    }

    private void processCommand(String userInput) throws IncorrectFormatIOException, InvalidOperationException {
        if (userInput.equals(CHARS_MESSAGE.trim()) || userInput.startsWith(CHARS_MESSAGE)) {
            printAsciiList();
        } else if (userInput.equals(ADD_MESSAGE.trim()) || userInput.startsWith(ADD_MESSAGE) ||
                userInput.equals(REMOVE_MESSAGE.trim()) || userInput.startsWith(REMOVE_MESSAGE)) {
            handleAddAndRemoveRequest(userInput);
        } else if (userInput.startsWith(RESOLUTION_MESSAGE)) {
            upAndDownResolution(userInput);
        } else if (userInput.startsWith(ROUND_MESSAGE)) {
            changeRound(userInput);
        } else if (userInput.equals(OUTPUT_MESSAGE.trim()) || userInput.startsWith(OUTPUT_MESSAGE)) {
            handleOutput(userInput);
        } else if (userInput.equals(RUN_ASCII_ALGORITHM.trim()) ||
                userInput.startsWith(RUN_ASCII_ALGORITHM)) {
            handleAsciiAlgorithm();
        } else if (!userInput.equals(EXIT_MESSAGE.trim()) && !userInput.startsWith(EXIT_MESSAGE)) {
            String message = String.format(INCORRECT_FORMAT_MESSAGE, COMMAND_ERROR_MESSAGE);
            throw new IncorrectFormatIOException(message);
            //COMMAND_ERROR_MESSAGE
        }
    }

    private void handleAsciiAlgorithm() throws InvalidOperationException {
        AsciiArtAlgorithm asciiAlgorithm = new AsciiArtAlgorithm(this.imageProcessor, this.subImgCharMatcher);
        if (this.subImgCharMatcher.asciiSet.size() < 2) {
            throw new InvalidOperationException(ASCII_ALGORITHM_ERROR_MESSAGE);
        }
        char[][] asciiImage = asciiAlgorithm.run();
        outPut.out(asciiImage);
        imageProcessor.setResolutionHasChangedFlag(false);
    }

    private void handleOutput(String userInput) throws IncorrectFormatIOException {
        String[] parts = userInput.split(SPACE);
        String message = String.format(INCORRECT_FORMAT_MESSAGE, OUTPUT_ERROR_MESSAGE);
        if (parts.length == 1) {
            throw new IncorrectFormatIOException(message);
        }
        String operation = parts[1];
        switch (operation) {
            case HTML_OPTION:
                this.outPut = new HtmlAsciiOutput(HTML_FILE_NAME, HTML_FONT);
                break;
            case CONSOLE_OPTION:
                this.outPut = new ConsoleAsciiOutput();
                break;
            default:
                throw new IncorrectFormatIOException(message);
        }
    }

    private void handleAddAndRemoveRequest(String userInput) throws IncorrectFormatIOException {
        String[] parts = userInput.split(SPACE);
        String command = parts[0];
        if (parts.length == 1) {
            throwAddOrRemoveException(command);
        }
        String operation = parts[1];
        if (operation.length() == 1) {
            addOrRemoveSingleChar(operation, command);
        } else if (operation.equals(ALL_MESSAGE)) {
            addOrRemoveAllAsciiCharacters(command);
        } else if (operation.equals(SPACE_MESSAGE)) {
            addOrRemoveWithParameter(command, SPACE.charAt(0));
        } else if (operation.contains(HYPHEN)) {
            addOrRemoveRangeOfCharacters(operation, command);
        } else {
            throwAddOrRemoveException(command);
        }
    }

    private void addOrRemoveWithParameter(String command, char charToAddOrRemove) {
        if (command.equals(ADD_MESSAGE.trim())) {
            this.subImgCharMatcher.addChar(charToAddOrRemove);
        } else {
            this.subImgCharMatcher.removeChar(charToAddOrRemove);
        }
    }

    private void throwAddOrRemoveException(String command) throws IncorrectFormatIOException {
        if (command.equals(ADD_MESSAGE.trim())) {
            String message = String.format(INCORRECT_FORMAT_MESSAGE, ADD_MESSAGE);
            throw new IncorrectFormatIOException(message);
        } else {
            String message = String.format(INCORRECT_FORMAT_MESSAGE, REMOVE_MESSAGE);
            throw new IncorrectFormatIOException(message);
        }
    }

    private void addOrRemoveRangeOfCharacters(String command, String userInput)
            throws IncorrectFormatIOException {
        String[] parts = command.split(HYPHEN);
        if (parts.length != 2 || parts[0].length() != 1 || parts[1].length() != 1) {
            throwAddOrRemoveException(command);
        }
        char smallChar = parts[0].charAt(0) < parts[1].charAt(0) ? parts[0].charAt(0) : parts[1].charAt(0);
        char bigChar = parts[0].charAt(0) < parts[1].charAt(0) ? parts[1].charAt(0) : parts[0].charAt(0);
        for (char i = smallChar; i <= bigChar; i++) {
            addOrRemoveWithParameter(userInput, i);
        }
    }

    private void addOrRemoveSingleChar(String operation, String command)
            throws IncorrectFormatIOException {
        char charToAdd = operation.charAt(0);
        if (charToAdd >= 32 && charToAdd <= 126) {
            addOrRemoveWithParameter(command, charToAdd);
        } else {
            throwAddOrRemoveException(command);
        }
    }

    private void addOrRemoveAllAsciiCharacters(String userInput) {
        for (char i = 32; i <= 126; i++) {
            addOrRemoveWithParameter(userInput, i);
        }
    }

//    private void printAsciiList() {
//        for (Character asciiCar : this.subImgCharMatcher.asciiSet) {
    private void printAsciiList(){
        for (Character asciiCar: this.subImgCharMatcher.getAsciiSet()){
            System.out.print(asciiCar);
        }
        System.out.println();
    }

    private void upAndDownResolution(String userInput) throws IncorrectFormatIOException, InvalidOperationException {
        String[] parts = userInput.split(SPACE);
        String message = String.format(INCORRECT_FORMAT_MESSAGE, RESOLUTION_ERROR_MESSAGE);
        if (parts.length == 1) {
            throw new IncorrectFormatIOException(message);
        }
        if (parts[1].equals(UP_MESSAGE)) {
            changeResolution(FACTOR_TWO);
        } else if (parts[1].equals(DOWN_MESSAGE)) {
            changeResolution((float) 1 / FACTOR_TWO);
        } else {
            throw new IncorrectFormatIOException(message);
        }
    }

    // check if you can use it in the method above.
    // sugested by the chat
    private void changeResolution(float factor) throws InvalidOperationException {
        float tempRes = this.imageProcessor.getResolution() * factor;
        if (tempRes < this.imageProcessor.getMinResolution() || tempRes >
                this.imageProcessor.getMaxResolution()) {
            throw new InvalidOperationException(RESOLUTION_OUT_OF_RANGE_MESSAGE);
        }
        this.imageProcessor.setResolution((int)tempRes);
        System.out.printf(RESOLUTION_SET, (int)tempRes);
        this.imageProcessor.setResolution((int) tempRes);
        System.out.printf(RESOLUTION_SET, (int) tempRes);
        System.out.println();
    }

    private void changeRound(String userInput) throws IncorrectFormatIOException {
        String[] parts = userInput.split(SPACE);
        if (parts.length == 1) {
            throwRoundException();
//        if (parts.length == 1){
//            throw new RoundIOException(ROUND_ERROR_MESSAGE);
        }
        switch (parts[1]) {
            case DOWN_MESSAGE -> subImgCharMatcher.setRound(DOWN_MESSAGE);
            case UP_MESSAGE -> subImgCharMatcher.setRound(UP_MESSAGE);
            case ABSOLUTE_ROUND -> subImgCharMatcher.setRound(ABSOLUTE_ROUND);
            default -> throwRoundException();
        }
    }


    private void throwRoundException() throws IncorrectFormatIOException {
        String message = String.format(INCORRECT_FORMAT_MESSAGE, ROUND_ERROR_MESSAGE);
        throw new IncorrectFormatIOException(message);
    }

    /**
     * The main method to run the ASCII art shell.
     * @param args the command-line arguments. The argument is the name of the image file.
     */
    public static void main(String[] args) {
        Shell shell = new Shell();
        shell.run(args[0]);
    }

}

// TODO:
//  1) Handle the exception classes better: כמובן רק הצעה ובטוחה שיש משהו טוב יותר
//      1. IncorrectFormatIOException for all incorrect command
//      2. IncorrectSettingsIOException for chars too small
//      3. IncorrectResolution IOException for resolution exceeding boundaries.
//  2) Check in which package to put the exception classes.
//  3) Is it better to use getters and setters or the field itself? resolution we made as a private field
//     and made getter and setters but for all the rest we didnt.
//  5) handle image field of shell.
//  6) Handle the problem of a k.
