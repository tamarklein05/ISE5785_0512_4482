package geometries;

import org.junit.jupiter.api.Test;
import primitives.Point;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for geometries.Sphere class
 */
class SphereTests {

    /**
     * Test method for {@link geometries.Sphere#getNormal(primitives.Point)}.
     */
    @Test
    void testGetNormal() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Test for a sphere with a different center and point
        assertEquals(new Point(1, 0, 0), new Sphere(new Point(1, 0, 0), 1).getNormal(new Point(2, 0, 0)), "Failed to get the normal vector for a sphere");
    }
}