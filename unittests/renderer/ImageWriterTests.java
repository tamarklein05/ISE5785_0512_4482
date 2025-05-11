package renderer;

import org.junit.jupiter.api.Test;
import primitives.Color;

/**
 * Unit test for {@link ImageWriter}.
 * <p>
 * This test generates an image composed of a yellow background with a red grid,
 * and writes it to an image file.
 */
class ImageWriterTests {

    /**
     * Test method for creating and writing a simple image using {@link ImageWriter}.
     * <p>
     * The image consists of a yellow background and red grid lines every 50 pixels.
     * The resulting image is written to disk with the name "images".
     */
    @Test
    void FirstImage() {
        // Define the colors for the image
        Color yellow = new Color(255, 255, 0); // Yellow color (R=255, G=255, B=0)
        Color red = new Color(255, 0, 0);      // Red color (R=255, G=0, B=0)

        // Create an ImageWriter for a resolution of 800x500 pixels
        ImageWriter imageWriter = new ImageWriter(800, 500);

        // Get the number of pixels in each direction
        int nX = imageWriter.nX(); // Width in pixels
        int nY = imageWriter.nY(); // Height in pixels

        // Iterate over all pixels in the image
        for (int j = 0; j < nX; j++) {
            for (int i = 0; i < nY; i++) {
                // If current pixel is on a grid line (every 50 pixels), paint it red
                // Otherwise, paint it yellow
                imageWriter.writePixel(j, i, (j % 50 == 0) || (i % 50 == 0) ? red : yellow);
            }
        }

        // Write the image to file with the name "images"
        imageWriter.writeToImage("images");
    }
}
