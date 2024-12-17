package ascii_art;

import ascii_output.HtmlAsciiOutput;
import image.Image;
import image.ImageProcessor;
import image_char_matching.SubImgCharMatcher;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

public class AsciiArtAlgorithm {
    public static final String IMAGE_PATH = "cat.jpeg";
    public static final String BOARD_PATH = "C:/Users/97258/IdeaProjects/ex3/ex3/examples/board.jpeg";
    public static final String CAT_PATH = "C:/Users/97258/IdeaProjects/ex3/ex3/examples/cat.jpeg";
    public static final String MOANA_PATH = "C:/Users/97258/IdeaProjects/ex3/ex3/examples/Moana.jpeg";

    public Image image;
    private ArrayList<ArrayList<Integer>> subImageBrightness;
    public SubImgCharMatcher charMatcher;
    public ImageProcessor imageProcessor;

    public AsciiArtAlgorithm(String imagePath, int resolution, char[] asciiChars) throws IOException {
        try {
            this.image = new Image(imagePath);
        } catch (IOException e) {
            throw e;
        }
        this.charMatcher = new SubImgCharMatcher(asciiChars);
        this.imageProcessor = new ImageProcessor(this.image, resolution);
    }
    public  Image getImage() {
        return this.image;
    }

    public char[][] run() {
        ArrayList<ArrayList<Image>> subImages = imageProcessor.padderAndDivider();
        //ArrayList<Image> subImages = imageProcessor.padderAndDivider();
        int numOfRows = subImages.size();
        int numOfCols = subImages.get(0).size();
        char[][] asciiImage = new char[numOfRows][numOfCols];
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfCols; j++) {
                Image subImage = subImages.get(i).get(j);
                double subImageBrightness = this.imageProcessor.subImageBrightness(subImage);
                asciiImage[i][j] = this.charMatcher.getCharByImageBrightness(subImageBrightness);
            }
        }
        return asciiImage;
    }

    private static char[] getPrintableAsciiChars() {
        char[] asciiChars = new char[126 - 32 + 1]; // Size: 95 printable characters
        for (int i = 32; i <= 126; i++) {
            asciiChars[i - 32] = (char) i;
        }
        return asciiChars;
    }
    public static char[] getNumberAsciiChars(int number) {
        char[] asciiChars = new char[number];
        for (int i = 0; i <number; i++) {
            asciiChars[i] = (char)('0'+i);
        }
        return asciiChars;
    }
//
//    public static void main(String[] args) throws IOException {
//        //char[] asciiChars = {'m','o','a','n','1','a','2','3','4'};
//        //char[] asciiChars = getPrintableAsciiChars(); // Use all printable ASCII characters
//        char[] asciiChars = getNumberAsciiChars(20);
//        AsciiArtAlgorithm a = new AsciiArtAlgorithm(MOANA_PATH, Shell.r, asciiChars);
//        char[][] res = a.run();
////        ConsoleAsciiOutput consoleAsciiOutput = new ConsoleAsciiOutput();
////        consoleAsciiOutput.out(res);
//        HtmlAsciiOutput htmlAsciiOutput = new HtmlAsciiOutput("cat1.html", "Courier New");
//        htmlAsciiOutput.out(res);
//
//    }
}

