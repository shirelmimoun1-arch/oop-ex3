package ascii_art;

import image.Image;
import image.ImageProcessor;
import image_char_matching.SubImgCharMatcher;

import java.io.IOException;
import java.util.ArrayList;

/**
 * This class provides an algorithm for converting images into ASCII art.
 * It processes an image and maps its brightness levels to ASCII characters.
 */
public class AsciiArtAlgorithm {
    /**
     * The input image to be processed.
     */
    public Image image;
    /**
     * A matcher that maps sub-image brightness to ASCII characters.
     */
    public SubImgCharMatcher charMatcher;
    /**
     * An image processor that handles image resolution and sub-image operations.
     */
    public ImageProcessor imageProcessor;

    /**
     * Flag if the resolution has changed.
     * If true, the subImageBrightness array needs to be recalculated.
     */
    public boolean resolutionChangeFlag;

    private double[][] subImageBrightness;

    /**
     * Constructs an AsciiArtAlgorithm instance with the specified parameters.
     *
     * @param imagePath  the path to the image file to be processed.
     * @param resolution the initial resolution for dividing the image.
     * @param asciiChars the array of ASCII characters to use for the conversion.
     * @throws IOException if the image file cannot be loaded.
     */
    public AsciiArtAlgorithm(String imagePath, int resolution, char[] asciiChars) throws IOException {
        this.image = new Image(imagePath);
        this.charMatcher = new SubImgCharMatcher(asciiChars);
        this.imageProcessor = new ImageProcessor(image, resolution);
        this.subImageBrightness = new double[image.getHeight()][image.getWidth()];
        this.resolutionChangeFlag = false;
    }

    private double[][] createSubImageBrightnessArray(int numOfRows, int numOfCols, ArrayList<ArrayList<Image>> subImages) {
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfCols; j++) {
                Image subImage = subImages.get(i).get(j);
                double subImageBrightness = this.imageProcessor.subImageBrightness(subImage);
                // double[][] array of the sub image brightness
                this.subImageBrightness[i][j] = subImageBrightness;
            }
        }
        return this.subImageBrightness;
    }

    /**
     * Runs the ASCII art conversion algorithm on the image.
     *
     * @return a 2D char array representing the ASCII art.
     */
    public char[][] run() {
        ArrayList<ArrayList<Image>> subImages = imageProcessor.padderAndDivider();
        int numOfRows = subImages.size();
        int numOfCols = subImages.get(0).size();
        if(this.subImageBrightness == null || this.resolutionChangeFlag){
            this.subImageBrightness = createSubImageBrightnessArray(numOfRows, numOfCols, subImages);
        }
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
}


