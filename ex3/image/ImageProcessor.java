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

    private boolean resolutionHasChangedFlag;
    private int resolution ;
    private final Image originalImage;
    private final int minResolution;
    private final int maxResolution;
    private Image paddedImage;
    private ArrayList<ArrayList<Double>> subImageBrightness2DArray;
    private ArrayList<ArrayList<Image>> subImages2DArray;

    /**
     * Constructor for ImageProcessor
     * @param originalImage      - the originalImage to be processed
     * @param resolution - the resolution of the originalImage
     */
    public ImageProcessor(Image originalImage, int resolution) {
        this.originalImage = originalImage;
        this.resolution = resolution;
        this.subImageBrightness2DArray = null;
        this.subImages2DArray = null;
        createPaddedImage();
        this.minResolution = Math.max(1, paddedImage.getWidth() / paddedImage.getHeight());
        this.maxResolution = paddedImage.getWidth();
    }

    public ArrayList<ArrayList<Double>> getSubImageBrightness2DArray(){
        return subImageBrightness2DArray;
    }

    /**
     * This method returns the resolution of the image.
     * @return the resolution of the image
     */
    public int getResolution(){
        return this.resolution;
    }

    /**
     * This method sets the resolution of the image, And updates the resolution change flag to true.
     * @param newResolution - the new resolution of the image
     */
    public void setResolution(int newResolution){
        this.resolution = newResolution;
        setResolutionHasChangedFlag(true);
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

    private ArrayList<ArrayList<Image>> divideImage() {
        int subImageWidth = this.paddedImage.getWidth() / this.resolution;
        int subImageHeight = this.paddedImage.getHeight() / this.resolution;
        ArrayList<ArrayList<Image>> subImagesMatrix = new ArrayList<>();
        // For create subImage:
        for (int row = 0; row < this.resolution; row++) {
            ArrayList<Image> rowImages = new ArrayList<>();
            for (int col = 0; col < this.resolution; col++) {
                Color[][] subPixelArray = new Color[subImageHeight][subImageWidth];

                for (int i = 0; i < subImageHeight; i++) {
                    for (int j = 0; j < subImageWidth; j++) {
                        int x = row * subImageHeight + i;
                        int y = col * subImageWidth + j;
                        subPixelArray[i][j] = this.paddedImage.getPixel(x, y);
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
    private double subImageBrightness(Image image) {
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

    public void createSubImageBrightness2DArray() {
        this.subImages2DArray = divideImage();
        this.subImageBrightness2DArray = new ArrayList<>();
        int numOfCols = this.subImages2DArray.get(0).size();
        for (ArrayList<Image> images : this.subImages2DArray) {
            ArrayList<Double> brightnessRow = new ArrayList<>();
            for (int j = 0; j < numOfCols; j++) {
                Image subImage = images.get(j);
                double subImageBrightness = subImageBrightness(subImage);
                brightnessRow.add(subImageBrightness);
            }
            this.subImageBrightness2DArray.add(brightnessRow);
        }
    }

    public boolean getResolutionHasChangedFlag() {
        return resolutionHasChangedFlag;
    }

    public void setResolutionHasChangedFlag(boolean resolutionChangeFlag) {
        this.resolutionHasChangedFlag = resolutionChangeFlag;
    }

    public int getMinResolution() {
        return minResolution;
    }

    public int getMaxResolution() {
        return maxResolution;
    }
}




