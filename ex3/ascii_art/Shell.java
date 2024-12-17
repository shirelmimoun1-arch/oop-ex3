package ascii_art;

import ascii_output.AsciiOutput;
import ascii_output.ConsoleAsciiOutput;
import ascii_output.HtmlAsciiOutput;

import java.io.IOException;

public class Shell {
    //    public static final String IMAGE_PATH = "cat.jpeg";
//    public static final String BOARD_PATH = "/Users/shirelmimoun/IdeaProjects/ex3git/board.jpeg";
//    public static final String CAT_PATH = "/Users/shirelmimoun/IdeaProjects/ex3git/cat.jpeg";
    public static final char[] DEAFAULT_ASCII_CHARS = {'0', '1', '2', '3', '4', '5', '6', '7', '9', '8'};
    public static final String PROMPT_MESSAGE = ">>> ";
    public static final String EXIT_MESSAGE = "exit ";
    public static final String CHARS_MESSAGE = "chars ";
    public static final String ADD_MESSAGE = "add ";
    public static final String REMOVE_MESSAGE = "remove ";
    public static final String ALL_MESSAGE = "all";
    public static final String RESOLUTION_MESSAGE = "res ";
    public static final String UP_MESSAGE = "up";
    public static final String DOWN_MESSAGE = "down";
    public static final String ABSOLUTE_ROUND = "abs";
    public static final String ROUND_MESSAGE = "round";
    public static final String SPACE_MESSAGE = "space";
    public static final String SPACE = " ";
    public static final String HYPHEN = "-";
    public static final String OUTPUT_MESSAGE = "output ";
    public static final String HTML_OPTION = "html";
    public static final String HTML_FILE_NAME = "out.html";
    public static final String HTML_FONT = "Courier New";
    public static final String CONSOLE_OPTION = "console";
    public static final String RUN_ASCII_ALGORITHM = "asciiArt ";
    public static final String COMMAND_ERROR_MESSAGE = "Did not execute due to incorrect command.";
    public static final String ADD_ERROR_MESSAGE = "Did not add due to incorrect format.";
    public static final String REMOVE_ERROR_MESSAGE = "Did not remove due to incorrect format.";
    public static final String RESOLUTION_OUT_OF_RANGE_MESSAGE = "Did not change resolution due to " +
            "exceeding boundaries.";
    public static final String RESOLUTION_SET = "Resolution set to %s.";
    public static final String RESOLUTION_ERROR_MESSAGE =
            "Did not change resolution due to incorrect format.";
    public static final String OUTPUT_ERROR_MESSAGE =
            "Did not change output method due to incorrect format.";
    public static final String ASCII_ALGORITHM_ERROR_MESSAGE = "Did not execute. Charset is too small.";
    public static final String ROUND_ERROR_MESSAGE =
            "Did not change rounding method due to incorrect format.";
    public static final int DEFAULT_RESOLUTION = 2;

    private AsciiArtAlgorithm asciiAlgorithm;
    private AsciiOutput outPut;
    private int minRes;
    private int maxRes;

    public Shell() {
        this.outPut = new ConsoleAsciiOutput();
    }

    public void run(String imageName) {
        try {
            this.asciiAlgorithm = new AsciiArtAlgorithm(imageName, DEFAULT_RESOLUTION, DEAFAULT_ASCII_CHARS);
            this.minRes = Math.max(1, this.asciiAlgorithm.image.getWidth() /
                    this.asciiAlgorithm.image.getHeight());
            this.maxRes = this.asciiAlgorithm.image.getWidth();
        } catch(IOException e){
            return;
        }
        String userInput;
        do {
            System.out.print(PROMPT_MESSAGE);
            userInput = KeyboardInput.readLine();
            try {
                processCommand(userInput);
            } catch (AddIOException | RemoveIOException | ResIOException | RoundIOException |
                    OutputIOException | AsciiAlgorithmIOException | CommandIOException e) {
                System.out.println(e.getMessage());
            }
        } while (!userInput.equals(EXIT_MESSAGE.trim()) && !userInput.startsWith(EXIT_MESSAGE));
    }

    private void processCommand(String userInput) throws AddIOException, RemoveIOException,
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
            handleAsciiAlgorithm();
        } else if (!userInput.equals(EXIT_MESSAGE.trim()) && !userInput.startsWith(EXIT_MESSAGE)) {
            throw new CommandIOException(COMMAND_ERROR_MESSAGE);
        }
    }

    private void handleAsciiAlgorithm() throws AsciiAlgorithmIOException {
        if (this.asciiAlgorithm.charMatcher.getAsciiList().size() < 2) {
            throw new AsciiAlgorithmIOException(ASCII_ALGORITHM_ERROR_MESSAGE);
        }
        char[][] asciiImage = this.asciiAlgorithm.run();
        outPut.out(asciiImage);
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
            int tempRes =  this.asciiAlgorithm.imageProcessor.getResolution() * 2;
            if(tempRes > maxRes){
                throw new ResIOException(RESOLUTION_OUT_OF_RANGE_MESSAGE);
            }
            this.asciiAlgorithm.imageProcessor.setResolution(tempRes);
            String message = String.format(RESOLUTION_SET,
                    this.asciiAlgorithm.imageProcessor.getResolution());
            System.out.println(message);
        } else if (parts[1].equals(DOWN_MESSAGE)) {
            int tempRes =  this.asciiAlgorithm.imageProcessor.getResolution()/ 2;
            if(tempRes < minRes){
                throw new ResIOException(RESOLUTION_OUT_OF_RANGE_MESSAGE);
            }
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
    private void changeResolution(int factor) throws ResIOException {
        int tempRes = asciiAlgorithm.imageProcessor.getResolution() * factor;
        if (tempRes < minRes || tempRes > maxRes) {
            throw new ResIOException(RESOLUTION_OUT_OF_RANGE_MESSAGE);
        }
        asciiAlgorithm.imageProcessor.setResolution(tempRes);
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
