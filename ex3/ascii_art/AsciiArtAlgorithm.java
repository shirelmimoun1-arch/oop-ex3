package ascii_art;

import ascii_output.HtmlAsciiOutput;
import image.Image;
import image.ImageProcessor;
import image_char_matching.SubImgCharMatcher;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

public class AsciiArtAlgorithm {

    private Image image;
    private final int resolution;
    private ArrayList<ArrayList<Integer>> subImageBrightness;
    public SubImgCharMatcher charMatcher;
    private ImageProcessor imageProcessor;

    public AsciiArtAlgorithm(String imagePath, int resolution, char[] asciiChars) throws IOException {
        try {
            this.image = new Image(imagePath);
        } catch (IOException e) {
            throw e;
        }
        this.resolution = resolution;
        this.charMatcher = new SubImgCharMatcher(asciiChars);
        this.imageProcessor = new ImageProcessor(this.image, this.resolution);
    }


    public char[][] run() {
        ArrayList<Image> subImages = imageProcessor.padderAndDivider();
        int numOfRows = subImages.size() / this.resolution;
        char[][] asciiImage = new char[numOfRows][this.resolution];
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < this.resolution; j++) {
                Image subImage = subImages.get(i * this.resolution + j);
                double subBrightness = this.imageProcessor.subImageBrightness(subImage);
                asciiImage[i][j] = this.charMatcher.getCharByImageBrightness(subBrightness);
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

    public static void main(String[] args) {
//        char[] asciiChars = {'0','1','2','3','4','5'};
        char[] asciiChars = getPrintableAsciiChars(); // Use all printable ASCII characters

//        AsciiArtAlgorithm a = new AsciiArtAlgorithm(Shell.CAT_PATH, 256, asciiChars);
//        char[][] res = a.run();
//        ConsoleAsciiOutput consoleAsciiOutput = new ConsoleAsciiOutput();
//        consoleAsciiOutput.out(res);
        HtmlAsciiOutput htmlAsciiOutput = new HtmlAsciiOutput("cat1.html", "Courier New");
//        htmlAsciiOutput.out(res);

    }
}

