package ascii_art;

import image.ImageDivider;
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
    public ImageDivider imageDivider;

    /**
     *  Constructs an AsciiArtAlgorithm instance.
     * @param imageDivider An ImageDivider instance used to divide the image into smaller regions.
     * @param subImgCharMatcher A SubImgCharMatcher instance used to match sub-images to ASCII characters.
     */
    public AsciiArtAlgorithm(ImageDivider imageDivider, SubImgCharMatcher subImgCharMatcher) {
        this.imageDivider = imageDivider;
        this.subImgCharMatcher = subImgCharMatcher;
    }

    /**
     * Runs the ASCII art conversion algorithm on the image.
     * @return a 2D char array representing the ASCII art.
     */
    public char[][] run() {
        int numOfRows = imageDivider.getSubImageBrightnessMatrix().length;
        int numOfCols = imageDivider.getSubImageBrightnessMatrix()[0].length;
        char[][] asciiImage = new char[numOfRows][numOfCols];
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfCols; j++) {
                asciiImage[i][j] = this.subImgCharMatcher.getCharByImageBrightness(
                        imageDivider.getSubImageBrightnessMatrix()[i][j]);
            }
        }
        return asciiImage;
    }
}


