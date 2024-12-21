package ascii_art;

import image.ImageProcessor;
import image_char_matching.SubImgCharMatcher;

/**
 * This class provides an algorithm for converting images into ASCII art.
 * It processes an image and maps its brightness levels to ASCII characters.
 */
public class AsciiArtAlgorithm {
    /**
     * A matcher that maps sub-image brightness to ASCII characters.
     */
    public SubImgCharMatcher subImgCharMatcher;
    /**
     * An image processor that handles image resolution and sub-image operations.
     */
    public ImageProcessor imageProcessor;


    public AsciiArtAlgorithm(ImageProcessor imageProcessor, SubImgCharMatcher subImgCharMatcher) {
        this.subImgCharMatcher = subImgCharMatcher;
        this.imageProcessor = imageProcessor;
    }

    /**
     * Runs the ASCII art conversion algorithm on the image.
     *
     * @return a 2D char array representing the ASCII art.
     */
    public char[][] run() {
        if(imageProcessor.getSubImageBrightnessMatrix() == null ||
                imageProcessor.getResolutionHasChangedFlag()) {
            imageProcessor.createSubImageBrightness2DArray();
        }
        int numOfRows = imageProcessor.getSubImageBrightnessMatrix().length;
        int numOfCols = imageProcessor.getSubImageBrightnessMatrix()[0].length;
        char[][] asciiImage = new char[numOfRows][numOfCols];
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfCols; j++) {
                asciiImage[i][j] = this.subImgCharMatcher.getCharByImageBrightness(
                        imageProcessor.getSubImageBrightnessMatrix()[i][j]);
            }
        }
        return asciiImage;
    }
}


