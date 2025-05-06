package renderer;

import org.junit.jupiter.api.Test;
import primitives.Color;

class ImageWriterTests {

    @Test
    void FirstImage() {
        Color yellow = new Color(255, 255, 0);
        Color red = new Color(255, 0, 0);
        ImageWriter imageWriter = new ImageWriter(800, 500);
        int nX = imageWriter.nX();
        int nY = imageWriter.nY();
        for (int j = 0; j < nX; j++)
            for (int i = 0; i < nY; i++)
                imageWriter.writePixel(j, i, (j % 50 == 0) || (i % 50 == 0) ? red : yellow);
        imageWriter.writeToImage("images");
    }
}
