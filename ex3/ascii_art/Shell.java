package ascii_art;

import ascii_output.AsciiOutput;
import ascii_output.ConsoleAsciiOutput;
import ascii_output.HtmlAsciiOutput;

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
    public static final String ROUND_MESSAGE = "round";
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
     * The error message for an invalid command.
     */
    public static final String COMMAND_ERROR_MESSAGE = "Did not execute due to incorrect command.";
    /**
     * The error message for an invalid add operation.
     */
    public static final String ADD_ERROR_MESSAGE = "Did not add due to incorrect format.";
    /**
     * The error message for an invalid remove operation.
     */
    public static final String REMOVE_ERROR_MESSAGE = "Did not remove due to incorrect format.";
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
    public static final String RESOLUTION_ERROR_MESSAGE =
            "Did not change resolution due to incorrect format.";
    /**
     * The error message for an invalid output command.
     */
    public static final String OUTPUT_ERROR_MESSAGE =
            "Did not change output method due to incorrect format.";
    /**
     * The error message for running the ASCII algorithm with a small charset.
     */
    public static final String ASCII_ALGORITHM_ERROR_MESSAGE = "Did not execute. Charset is too small.";
    /**
     * The error message for an invalid rounding command.
     */
    public static final String ROUND_ERROR_MESSAGE =
            "Did not change rounding method due to incorrect format.";

    /**
     * The factor by which to increase the resolution.
     */
    public static final int FACTOR_TWO = 2;


    private AsciiArtAlgorithm asciiAlgorithm;
    private AsciiOutput outPut;
    private int minRes;
    private int maxRes;

    /**
     * Constructs a new Shell instance and initializes the output to the console.
     */
    public Shell() {
        this.outPut = new ConsoleAsciiOutput();
    }

    /**
     * Runs the ASCII art shell interface.
     * @param imageName The name of the image file to be processed.
     */
    public void run(String imageName) {
//        try {
//            this.asciiAlgorithm = new AsciiArtAlgorithm(imageName, DEFAULT_RESOLUTION, DEAFAULT_ASCII_CHARS);
//            this.minRes = Math.max(1, this.asciiAlgorithm.image.getWidth() /
//                    this.asciiAlgorithm.image.getHeight());
//            this.maxRes = this.asciiAlgorithm.image.getWidth();
//        } catch(IOException e){
//            return;
//        }

        String userInput;
        do {
            System.out.print(PROMPT_MESSAGE);
            userInput = KeyboardInput.readLine();
            try {
                processCommand(userInput, imageName);
            } catch (AddIOException | RemoveIOException | ResIOException | RoundIOException |
                    OutputIOException | AsciiAlgorithmIOException | CommandIOException e) {
                System.out.println(e.getMessage());
            }
        } while (!userInput.equals(EXIT_MESSAGE.trim()) && !userInput.startsWith(EXIT_MESSAGE));
    }

    private void processCommand(String userInput, String imageName) throws AddIOException, RemoveIOException,
            ResIOException, RoundIOException, OutputIOException, AsciiAlgorithmIOException,
            CommandIOException{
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
        } else if (userInput.equals(RUN_ASCII_ALGORITHM.trim()) || userInput.startsWith(RUN_ASCII_ALGORITHM)) {
            handleAsciiAlgorithm(imageName);
        } else if (!userInput.equals(EXIT_MESSAGE.trim()) && !userInput.startsWith(EXIT_MESSAGE)) {
            throw new CommandIOException(COMMAND_ERROR_MESSAGE);
        }
    }

    private void handleAsciiAlgorithm(String imageName) throws AsciiAlgorithmIOException {
        try {
            this.asciiAlgorithm = new AsciiArtAlgorithm(imageName, DEFAULT_RESOLUTION, DEAFAULT_ASCII_CHARS);
            this.minRes = Math.max(1, this.asciiAlgorithm.image.getWidth() /
                    this.asciiAlgorithm.image.getHeight());
            this.maxRes = this.asciiAlgorithm.image.getWidth();
        } catch(IOException e){
            return;
        }
        if (this.asciiAlgorithm.charMatcher.getAsciiList().size() < 2) {
            throw new AsciiAlgorithmIOException(ASCII_ALGORITHM_ERROR_MESSAGE);
        }
        char[][] asciiImage = this.asciiAlgorithm.run();
        outPut.out(asciiImage);
        asciiAlgorithm.resolutionChangeFlag=false;
    }

    private void handleOutput(String userInput) throws OutputIOException {
        String[] parts = userInput.split(SPACE);
        if (parts.length == 1){
            throw new OutputIOException(OUTPUT_ERROR_MESSAGE);
        }
        String operation = parts[1];
        switch (operation) {
            case HTML_OPTION :
                this.outPut = new HtmlAsciiOutput(HTML_FILE_NAME, HTML_FONT);
                break;
            case CONSOLE_OPTION :
                this.outPut = new ConsoleAsciiOutput();
                break;
            default :
                throw new OutputIOException(OUTPUT_ERROR_MESSAGE);
        }
    }

    private void handleAddAndRemoveRequest(String userInput) throws AddIOException, RemoveIOException {
        String[] parts = userInput.split(SPACE);
        String command = parts[0];
        if (parts.length == 1){
            throwAddOrRemoveException(command);
        }
        String operation = parts[1];
        if (operation.length() == 1) {
            addOrRemoveSingleChar(operation, command);
        } else if (operation.equals(ALL_MESSAGE)) {
            addOrRemoveAllAsciiCharacters(command);
        } else if (operation.equals(SPACE_MESSAGE)){
            addOrRemoveWithParameter(command, SPACE.charAt(0));
        } else if (operation.contains(HYPHEN)){
            addOrRemoveRangeOfCharacters(operation, command);
        } else {
            throwAddOrRemoveException(command);
        }
    }

    private void addOrRemoveWithParameter(String command, char charToAddOrRemove) {
        if (command.equals(ADD_MESSAGE.trim())){
            this.asciiAlgorithm.charMatcher.addChar(charToAddOrRemove);
        } else {
            this.asciiAlgorithm.charMatcher.removeChar(charToAddOrRemove);
        }
    }

    private void throwAddOrRemoveException(String command) throws AddIOException, RemoveIOException {
        if(command.equals(ADD_MESSAGE.trim())){
            throw new AddIOException(ADD_ERROR_MESSAGE);
        } else {
            throw new RemoveIOException(REMOVE_ERROR_MESSAGE);
        }
    }

    private void addOrRemoveRangeOfCharacters(String command, String userInput)
            throws AddIOException, RemoveIOException {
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
    throws AddIOException, RemoveIOException {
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

    private void printAsciiList(){
        for (Character asciiCar: this.asciiAlgorithm.charMatcher.getAsciiList()){
            System.out.print(asciiCar);
        }
        System.out.println();
    }

    private void upAndDownResolution(String userInput) throws ResIOException {
        String[] parts = userInput.split(SPACE);
        if (parts.length == 1){
            throw new ResIOException(RESOLUTION_ERROR_MESSAGE);
        }
        if (parts[1].equals(UP_MESSAGE)){
            int tempRes =  this.asciiAlgorithm.imageProcessor.getResolution() * FACTOR_TWO;
            if(tempRes > maxRes){
                throw new ResIOException(RESOLUTION_OUT_OF_RANGE_MESSAGE);
            }
            asciiAlgorithm.resolutionChangeFlag=true;
            this.asciiAlgorithm.imageProcessor.setResolution(tempRes);
            String message = String.format(RESOLUTION_SET,
                    this.asciiAlgorithm.imageProcessor.getResolution());
            System.out.println(message);
        } else if (parts[1].equals(DOWN_MESSAGE)) {
            int tempRes =  this.asciiAlgorithm.imageProcessor.getResolution()/ FACTOR_TWO;
            if(tempRes < minRes){
                throw new ResIOException(RESOLUTION_OUT_OF_RANGE_MESSAGE);
            }
            asciiAlgorithm.resolutionChangeFlag=true;
            this.asciiAlgorithm.imageProcessor.setResolution(tempRes);
            String message = String.format(RESOLUTION_SET,
                    this.asciiAlgorithm.imageProcessor.getResolution());
            System.out.println(message);
        } else {
            throw new ResIOException(RESOLUTION_ERROR_MESSAGE);
        }
    }

    // check if you can use it in the method above.
    // sugested by the chat
    // I think it doesn't work because it's only for the increase case
    private void changeResolution(int factor) throws ResIOException {
        int tempRes = asciiAlgorithm.imageProcessor.getResolution() * FACTOR_TWO;
        if (tempRes < minRes || tempRes > maxRes) {
            throw new ResIOException(RESOLUTION_OUT_OF_RANGE_MESSAGE);
        }
        asciiAlgorithm.imageProcessor.setResolution(tempRes);
        asciiAlgorithm.resolutionChangeFlag = true;
        System.out.printf(RESOLUTION_SET, tempRes);
    }

    private void changeRound(String userInput) throws RoundIOException {
        String[] parts = userInput.split(SPACE);
        if (parts.length == 1){
            throwRoundException();
        }
        switch (parts[1]) {
            case DOWN_MESSAGE -> asciiAlgorithm.charMatcher.setRound(DOWN_MESSAGE);
            case UP_MESSAGE -> asciiAlgorithm.charMatcher.setRound(UP_MESSAGE);
            case ABSOLUTE_ROUND -> asciiAlgorithm.charMatcher.setRound(ABSOLUTE_ROUND);
            default -> throwRoundException();
        }
        System.out.println(asciiAlgorithm.charMatcher.kindOfRound);
    }

    private void throwRoundException() throws RoundIOException {
        throw new RoundIOException(ROUND_ERROR_MESSAGE);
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
//  1) Did we make the exceptions right?
//  2) If we make getter and setter to resolution in ImageProcess dont we need to make it public?
//  3) See if we can you the helper func in line 229 to the func in 199. (from chet)
//  4) Is it better to use getters and setters or the field itself? resolution we made as a private field
//     and made getter and setters but for all the rest we didnt.
