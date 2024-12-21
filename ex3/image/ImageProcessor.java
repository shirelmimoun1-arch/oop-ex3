package image;

import java.awt.*;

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
    private double[][] subImageBrightnessMatrix;

    /**
     * Constructor for ImageProcessor
     * @param originalImage      - the originalImage to be processed
     * @param resolution - the resolution of the originalImage
     */
    public ImageProcessor(Image originalImage, int resolution) {
        this.originalImage = originalImage;
        this.resolution = resolution;
        createPaddedImage();
        this.minResolution = Math.max(1, paddedImage.getWidth() / paddedImage.getHeight());
        this.maxResolution = paddedImage.getWidth();
    }

    public double[][] getSubImageBrightnessMatrix(){
        return subImageBrightnessMatrix;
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

    private Image[][] divideImage() {
        int subImageSize = this.paddedImage.getWidth() / this.resolution;
        int subImagesMatrixNumOfRows = this.paddedImage.getHeight() / subImageSize;
        int subImagesMatrixNumOfCols = this.resolution;
        Image[][] subImagesMatrix = new Image[subImagesMatrixNumOfRows][subImagesMatrixNumOfCols];
        for (int row = 0; row < subImagesMatrixNumOfRows; row++) {
            for (int col = 0; col < subImagesMatrixNumOfCols; col++) {
                Color[][] subPixelArray = new Color[subImageSize][subImageSize];

                for (int i = 0; i < subImageSize; i++) {
                    for (int j = 0; j < subImageSize; j++) {
                        int x = row * subImageSize + i;
                        int y = col * subImageSize + j;
                        subPixelArray[i][j] = this.paddedImage.getPixel(x, y);
                    }
                }
                Image subImage = new Image(subPixelArray, subImageSize, subImageSize);
                subImagesMatrix[row][col] = subImage;
            }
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
        Image[][] subImagesMatrix = divideImage();
        int numOfRows = subImagesMatrix.length;
        int numOfCols = subImagesMatrix[0].length;
        this.subImageBrightnessMatrix =
                new double[numOfRows][numOfCols];
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfCols; j++) {
                Image subImage = subImagesMatrix[i][j];
                double subImageBrightness = subImageBrightness(subImage);
                this.subImageBrightnessMatrix[i][j] = subImageBrightness;
            }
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




