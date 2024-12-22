package image;

import java.awt.*;

/**
 * This class represents an image with padding. The padding is done by adding white pixels to the image.
 * The padding is done to make the image dimensions power of 2.
 */
public class ImagePadder {
    private final Image originalImage;
    private Image paddedImage;

    /**
     * Constructs a new PaddedImage object.
     * @param image - the image to be padded
     */
    public ImagePadder(Image image) {
        this.originalImage = image;
    }

    private boolean isPowerOfTwo(int number) {
        return number > 0 && (number & (number - 1)) == 0;
    }

    private int newDimension (int imageDimension){
        if (isPowerOfTwo(imageDimension)) {
            return imageDimension;
        } else {
            double log2 = Math.log(imageDimension) / Math.log(2);
            return  (int) Math.pow(2, Math.ceil(log2));
        }
    }

    private int[] closePower2(int heightImage, int widthImage) {
        return new int[] {newDimension(heightImage), newDimension(widthImage)};
    }


    private void createPaddedImage() {
        int[] newSize = closePower2(originalImage.getHeight(), originalImage.getWidth());
        int newHeight = newSize[0];
        int newWidth = newSize[1];
        // For symmetry padding:
        int padTop = (newHeight - originalImage.getHeight()) / 2;
        int padLeft = (newWidth - originalImage.getWidth()) / 2;
        Color[][] newPixelArray = new Color[newHeight][newWidth];
        // Fill with white
        for (int i = 0; i < newHeight; i++) {
            for (int j = 0; j < newWidth; j++) {
                newPixelArray[i][j] = Color.WHITE;
            }
        }
        // Copy original image
        for (int i = 0; i < originalImage.getHeight(); i++) {
            for (int j = 0; j < originalImage.getWidth(); j++) {
                newPixelArray[i + padTop][j + padLeft] = originalImage.getPixel(i, j);
            }
        }
        this.paddedImage = new Image(newPixelArray, newWidth, newHeight);
    }

    /**
     * Returns the padded image.
     * @return the padded image
     */
    public Image getPaddedImage() {
        if (paddedImage == null) {
            createPaddedImage();
        }
        return paddedImage;
    }


}