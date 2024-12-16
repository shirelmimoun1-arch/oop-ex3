package ascii_art;

import image.Image;
import image.ImageProcessor;
import image_char_matching.SubImgCharMatcher;

import javax.xml.stream.events.Characters;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class AsciiArtAlgorithm {
    public static final String IMAGE_PATH = "cat.jpeg";
    public static final String BOARD_PATH = "r/Users/shirelmimoun/IdeaProjects/ex3git/ex3/ascii_art";

    private Image image;
    private int resolution;
    private Set<Character> asciiSet;
    private ArrayList<ArrayList<Integer>> subImageBrightness;
    private SubImgCharMatcher charMatcher;
    private ImageProcessor imageProcessor;

    public AsciiArtAlgorithm(String imagePath, int resolution, char[] asciiChars){
        try{
            this.image = new Image(imagePath);
        }
        catch (IOException e){
            e.printStackTrace();
        }
        this.resolution = resolution;
        this.asciiSet = new HashSet<>();
        for (char c : asciiChars) {
            this.asciiSet.add(c);
        }
        this.charMatcher = new SubImgCharMatcher(asciiChars);
        this.imageProcessor = new ImageProcessor(this.image, this.resolution);
    }

    public char[][] run(){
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

    public static void main(String[] args) {
        char[] asciiChars = {'m', 'o'};
        AsciiArtAlgorithm a = new AsciiArtAlgorithm(BOARD_PATH, 2, asciiChars);
        System.out.println(a.run());

    }
}
