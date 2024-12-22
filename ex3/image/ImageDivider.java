package image;

import java.awt.*;

/**
 * This class represents an image processor that can pad and divide an image into smaller images.
 */
public class ImageDivider {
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
    private final int minResolution;
    private final int maxResolution;
    private final Image paddedImage;
    private double[][] subImageBrightnessMatrix;

    /**
     * Constructor for ImageProcessor
     * @param originalImage      - the originalImage to be processed
     * @param resolution - the resolution of the originalImage
     */
    public ImageDivider(Image originalImage, int resolution) {
        this.paddedImage = new ImagePadder(originalImage).getPaddedImage();
        this.resolution = resolution;
        this.minResolution = Math.max(1, this.paddedImage.getWidth() / this.paddedImage.getHeight());
        this.maxResolution = this.paddedImage.getWidth();
    }

    /**
     * This method returns the sub-images matrix.
     * @return the sub-images matrix
     */
    public double[][] getSubImageBrightnessMatrix(){
        if(subImageBrightnessMatrix == null ||
                getResolutionHasChangedFlag()) {
            createSubImageBrightnessMatrix();
            setResolutionHasChangedFlag(false);
        }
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

    /**
     * Creates a 2D array representing the brightness of sub-images.
     * The main image is divided into smaller sub-images, and the brightness
     * of each sub-image is calculated and stored in a matrix.
     */
    public void createSubImageBrightness2DArray() {
    private void createSubImageBrightnessMatrix() {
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

    /**
     * Flag indicating whether the resolution has changed.
     * @return true if the resolution has changed, false otherwise.
     */
    public boolean getResolutionHasChangedFlag() {
        return resolutionHasChangedFlag;
    }

    /**
     * Sets the flag to indicate whether the resolution has changed.
     * @param resolutionChangeFlag the new value for the resolution change flag.
     */
    public void setResolutionHasChangedFlag(boolean resolutionChangeFlag) {
        this.resolutionHasChangedFlag = resolutionChangeFlag;
    }
    /**
     * The minimum resolution setting.
     * @return the minimum resolution value.
     */
    public int getMinResolution() {
        return minResolution;
    }

    /**
     * The maximum resolution setting.
     * @return the maximum resolution value.
     */
    public int getMaxResolution() {
        return maxResolution;
    }
}




