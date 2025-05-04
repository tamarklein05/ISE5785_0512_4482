package renderer;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for {@link Camera} class functionality.
 */
class CameraTests {

    /**
     * Preconfigured builder object used for creating camera instances in the tests.
     * The camera is:
     * - located at origin (0,0,0)
     * - looking toward -Z direction (vTo = (0,0,-1))
     * - with up vector pointing down in Y axis (vUp = (0,-1,0))
     * - and view plane distance of 10 units
     */
    private final Camera.Builder cameraBuilder = Camera.getBuilder()
            .setLocation(Point.ZERO)
            .setDirection(new Vector(0, 0, -1), new Vector(0, -1, 0))
            .setVpDistance(10);

    /**
     * Test method for {@link Camera#constructRay(int, int, int, int)}.
     */
    @Test
    void testConstructRay() {
        final String badRay = "Bad ray"; // Error message for assertion failure

        // ============ Equivalence Partitions Tests ==============

        // EP01: View plane size 8x8 units, image grid 4x4 pixels.
        // Ray through pixel (1,1) should be directed to (1,-1,-10)
        Camera camera1 = cameraBuilder.setVpSize(8, 8).build();
        assertEquals(new Ray(Point.ZERO, new Vector(1, -1, -10)),
                camera1.constructRay(4, 4, 1, 1), badRay);

        // =============== Boundary Values Tests ==================

        // BV01: Top-left corner (pixel 0,0)
        // Expected ray goes through (3, -3, -10)
        assertEquals(new Ray(Point.ZERO, new Vector(3, -3, -10)),
                camera1.constructRay(4, 4, 0, 0), badRay);

        // BV02: Left side (pixel 0,1)
        // Expected ray goes through (1, -3, -10)
        assertEquals(new Ray(Point.ZERO, new Vector(1, -3, -10)),
                camera1.constructRay(4, 4, 1, 0), badRay);

        // BV03: Center pixel in 3x3 grid — (1,1)
        // Expected ray goes through (0, 0, -10)
        Camera camera2 = cameraBuilder.setVpSize(6, 6).build();
        assertEquals(new Ray(Point.ZERO, new Vector(0, 0, -10)),
                camera2.constructRay(3, 3, 1, 1), badRay);

        // BV04: Center of upper side — (0,1)
        // Expected ray through (0, -2, -10)
        assertEquals(new Ray(Point.ZERO, new Vector(0, -2, -10)),
                camera2.constructRay(3, 3, 1, 0), badRay);

        // BV05: Center of left side — (1,0)
        // Expected ray through (2, 0, -10)
        assertEquals(new Ray(Point.ZERO, new Vector(2, 0, -10)),
                camera2.constructRay(3, 3, 0, 1), badRay);

        // BV06: Top-left corner — (0,0)
        // Expected ray through (2, -2, -10)
        assertEquals(new Ray(Point.ZERO, new Vector(2, -2, -10)),
                camera2.constructRay(3, 3, 0, 0), badRay);
    }
}