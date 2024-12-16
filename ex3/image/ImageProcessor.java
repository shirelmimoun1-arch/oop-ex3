package image;

import java.awt.*;
import java.util.ArrayList;

/**
 * This class represents an image processor that can pad and divide an image into smaller images.
 */
public class ImageProcessor {
    private Image image;
    private int widthImage;
    private int heightImage;
    private int resolution;

    /**
     * Constructor for ImageProcessor
     *
     * @param image      - the image to be processed
     * @param resolution - the resolution of the image
     */
    public ImageProcessor(Image image, int resolution) {
        this.image = image;
        this.widthImage = image.getWidth();
        this.heightImage = image.getHeight();
        this.resolution = resolution;
    }

    /**
     * This method pads and divides an image into smaller images.
     *
     * @return ArrayList of images
     */
    public ArrayList<Image> padderAndDivider() {
        Image paddedImage = padderImage();
        return divideImage(paddedImage);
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
        int[] newSize = closePower2(heightImage, widthImage);
        int newHeight = newSize[0];
        int newWidth = newSize[1];
        //for simetry padder:
        int padTop = (newHeight - heightImage) / 2;
        int padLeft = (newWidth - widthImage) / 2;
        Color[][] newPixelArray = new Color[newHeight][newWidth];
        // Fill with white
        for (int i = 0; i < newHeight; i++) {
            for (int j = 0; j < newWidth; j++) {
                newPixelArray[i][j] = Color.WHITE;
            }
        }
        // Copy original image
        for (int i = 0; i < heightImage; i++) {
            for (int j = 0; j < widthImage; j++) {
                newPixelArray[i + padTop][j + padLeft] = image.getPixel(i, j);
            }
        }
        this.widthImage = newWidth;
        this.heightImage = newHeight;
        return new Image(newPixelArray, newWidth, newHeight);
    }

    private ArrayList<Image> divideImage(Image paddedImage) {
        int subImageWidth = paddedImage.getWidth() / this.resolution;
        int subImageHeight = paddedImage.getHeight() / this.resolution;
        ArrayList<Image> subImages = new ArrayList<>();
        // for create subImage:
        for (int row = 0; row < this.resolution; row++) {
            for (int col = 0; col < this.resolution; col++) {
                Color[][] subPixelArray = new Color[subImageHeight][subImageWidth];

                for (int i = 0; i < subImageHeight; i++) {
                    for (int j = 0; j < subImageWidth; j++) {
                        int x = row * subImageHeight + i;
                        int y = col * subImageWidth + j;
                        subPixelArray[i][j] = image.getPixel(x, y);
                    }
                }
                Image subImage = new Image(subPixelArray, subImageWidth, subImageHeight);
                subImages.add(subImage);
            }
        }
        return subImages;
    }


    private double calcImageBrightness(Image image) {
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
                double grey = red * 0.2126 + green * 0.7152 + blue * 0.0722;
                sumGrey += grey;
            }
        }
        double avgGrey = sumGrey / numPixels;
        return avgGrey / 255.0;
    }
}




