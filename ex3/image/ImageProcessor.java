package image;

import java.awt.*;
import java.util.ArrayList;

/**
 * This class represents an image processor that can pad and divide an image into smaller images.
 */
public class ImageProcessor {
    /**
     * Constants for the red color factors used in the grayscale conversion.
     */
    public static final double RED_FACTOR = 0.2126;
    /**
     * Constants for the green color factors used in the grayscale conversion.
     */
    public static final double GREEN_FACTOR = 0.7152;
    /**
     * Constants for the blue color factors used in the grayscale conversion.
     */
    public static final double BLUE_FACTOR = 0.0722;
    /**
     * Constants for the maximum color value.
     */
    public static final double MAX_COLOR_VALUE = 255.0;

    private final Image image;
    private int resolution ;

    /**
     * Constructor for ImageProcessor
     * @param image      - the image to be processed
     * @param resolution - the resolution of the image
     */
    public ImageProcessor(Image image, int resolution) {
        this.image = image;
        this.resolution = resolution;
    }

    /**
     * This method pads and divides an image into smaller images.
     * @return ArrayList of images
     */
    public ArrayList<ArrayList<Image>> padderAndDivider() {
        Image padderImage = padderImage();
        return divideImage(padderImage);
    }

    /**
     * This method returns the resolution of the image.
     * @return the resolution of the image
     */
    public int getResolution(){
        return this.resolution;
    }

    /**
     * This method sets the resolution of the image.
     * @param newResolution - the new resolution of the image
     */
    public void setResolution(int newResolution){
        this.resolution = newResolution;
    }

    private boolean isPowerOfTwo(int n) {
        return n > 0 && (n & (n - 1)) == 0;
    }

    private int[] closePower2(int heightImage, int widthImage) {
        int[] sizeImage = new int[2];
        if (isPowerOfTwo(heightImage)) {
            sizeImage[0] = heightImage;
        } else {
            double log2 = Math.log(heightImage) / Math.log(2);
            sizeImage[0] = (int) Math.pow(2, Math.ceil(log2));
        }
        if (isPowerOfTwo(widthImage)) {
            sizeImage[1] = widthImage;
        } else {
            double log2 = Math.log(widthImage) / Math.log(2);
            sizeImage[1] = (int) Math.pow(2, Math.ceil(log2));
        }
        return sizeImage;
    }

    private Image padderImage() {
        int[] newSize = closePower2(image.getHeight(), image.getWidth());
        int newHeight = newSize[0];
        int newWidth = newSize[1];
        //for simetry padder:
        int padTop = (newHeight - image.getHeight()) / 2;
        int padLeft = (newWidth - image.getWidth()) / 2;
        Color[][] newPixelArray = new Color[newHeight][newWidth];
        // Fill with white
        for (int i = 0; i < newHeight; i++) {
            for (int j = 0; j < newWidth; j++) {
                newPixelArray[i][j] = Color.WHITE;
            }
        }
        // Copy original image
        for (int i = 0; i < image.getHeight(); i++) {
            for (int j = 0; j < image.getWidth(); j++) {
                newPixelArray[i + padTop][j + padLeft] = image.getPixel(i, j);
            }
        }
        return new Image(newPixelArray, newWidth, newHeight);
    }

    private  ArrayList<ArrayList<Image>> divideImage(Image padderImage) {
        int subImageWidth = padderImage.getWidth() / this.resolution;
        int subImageHeight = padderImage.getHeight() / this.resolution;
        ArrayList<ArrayList<Image>> subImagesMatrix = new ArrayList<>();
        // for create subImage:
        for (int row = 0; row < this.resolution; row++) {
            ArrayList<Image> rowImages = new ArrayList<>();
            for (int col = 0; col < this.resolution; col++) {
                Color[][] subPixelArray = new Color[subImageHeight][subImageWidth];

                for (int i = 0; i < subImageHeight; i++) {
                    for (int j = 0; j < subImageWidth; j++) {
                        int x = row * subImageHeight + i;
                        int y = col * subImageWidth + j;
                        subPixelArray[i][j] = padderImage.getPixel(x, y);
                    }
                }
                Image subImage = new Image(subPixelArray, subImageWidth, subImageHeight);
                rowImages.add(subImage);
            }
            subImagesMatrix.add(rowImages);
        }
        return subImagesMatrix;
    }

    /**
     * This method returns the average brightness of the image.
     * @param image - the image to be processed
     * @return the average brightness of sub-image
     */

    public double subImageBrightness(Image image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int numPixels = width * height;
        double sumGrey = 0.0;
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                Color pixel = image.getPixel(j, i);
                int red = pixel.getRed();
                int green = pixel.getGreen();
                int blue = pixel.getBlue();
                double grey = red * RED_FACTOR + green * GREEN_FACTOR + blue * BLUE_FACTOR;
                sumGrey += grey;
            }
        }
        double avgGrey = sumGrey / numPixels;
        return avgGrey / MAX_COLOR_VALUE;
    }
}




