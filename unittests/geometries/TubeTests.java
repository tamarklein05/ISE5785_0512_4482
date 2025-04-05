package geometries;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import static org.junit.jupiter.api.Assertions.assertEquals;
/**
 * Unit tests for geometries.Tube class
 */
class TubeTests {

    /**
     * Test method for {@link geometries.Tube#getNormal(primitives.Point)}.
     */
    @Test
    void testGetNormal() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Test for a tube with a different axis and normal calculation
        Tube tube = new Tube(new Ray(
                new Point(2, 3, 4),
                new Vector(0, 1, 0)), 2);
        assertEquals(new Vector(1, 0, 0), tube.getNormal(new Point(3, 3, 4)), "Failed to get the correct normal for the tube");

        // =============== Boundary Values Tests =================
        // TC02: Test when the point is orthogonal to the tube's axis
        assertEquals(new Vector(1, 0, 0), tube.getNormal(new Point(4, 3, 4)), "Failed to calculate the correct normal when point is orthogonal to tube axis");
    }

}