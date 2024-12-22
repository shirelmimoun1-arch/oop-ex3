package image;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * A package-private class of the package image.
 * @author Dan Nirel
 */
public class Image {
    private final Color[][] pixelArray;
    private final int width;
    private final int height;

    /**
     * Constructor for the Image class.
     * @param filename - the name of the image file.
     * @throws IOException - if the file does not exist.
     */
    public Image(String filename) throws IOException {
        BufferedImage im = ImageIO.read(new File(filename));
        this.width = im.getWidth();
        this.height = im.getHeight();

        pixelArray = new Color[height][width];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                pixelArray[i][j]=new Color(im.getRGB(j, i));
            }
        }
    }

    /**
     * Constructor for the Image class.
     * @param pixelArray - the pixel array of the image.
     * @param width - the width of the image.
     * @param height - the height of the image.
     */
    public Image(Color[][] pixelArray, int width, int height) {
        this.pixelArray = pixelArray;
        this.width = width;
        this.height = height;
    }

    /**
     * Getter to the width of the image.
     * @return the width of the image.
     */
    public int getWidth() {
        return width;
    }

    /**
     * Getter to  the height of the image.
     * @return the height of the image.
     */
    public int getHeight() {
        return height;
    }

    /**
     * Getter to the pixel array of the image.
     * @param x - the x coordinate of the pixel.
     * @param y - the y coordinate of the pixel.
     * @return the color of the pixel at the given coordinates.
     */
    public Color getPixel(int x, int y) {
        return pixelArray[x][y];
    }

    /**
     * Saves the image to a file.
     * @param fileName - the name of the file to save the image to.
     */
    public void saveImage(String fileName){
        // Initialize BufferedImage, assuming Color[][] is already properly populated.
        BufferedImage bufferedImage = new BufferedImage(pixelArray[0].length, pixelArray.length,
                BufferedImage.TYPE_INT_RGB);
        // Set each pixel of the BufferedImage to the color from the Color[][].
        for (int x = 0; x < pixelArray.length; x++) {
            for (int y = 0; y < pixelArray[x].length; y++) {
                bufferedImage.setRGB(y, x, pixelArray[x][y].getRGB());
            }
        }
        File outputfile = new File(fileName+".jpeg");
        try {
            ImageIO.write(bufferedImage, "jpeg", outputfile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
