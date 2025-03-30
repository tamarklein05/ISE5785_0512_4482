package geometries;

import org.junit.jupiter.api.Test;
import primitives.Point;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for geometries.Sphere class
 */
class SphereTests {
    /**
     * Test method for {@link geometries.Sphere#Sphere(primitives.Point, double)}.
     */
    @Test
    void testConstructor() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Test for a sphere with a positive radius and a point at (2, 3, 4)
        assertDoesNotThrow(() -> new Sphere(new Point(2, 3, 4), 3), "Failed to create a sphere with a positive radius and a point at (2, 3, 4)");

        // =============== Boundary Values Tests =================
        // TC02: Test for a sphere with a negative radius
        assertThrows(IllegalArgumentException.class, () -> new Sphere(new Point(1, 0, 0), -5), "Failed to throw an exception when creating a sphere with a negative radius");
    }

    /**
     * Test method for {@link geometries.Sphere#getNormal(primitives.Point)}.
     */
    @Test
    void testGetNormal() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Test for a sphere with a different center and point
        assertEquals(new Point(0.6, 0.8, 0), new Sphere(new Point(0, 0, 0), 2).getNormal(new Point(1, 2, 0)), "Failed to get the normal vector for a sphere with center at (0, 0, 0) and point (1, 2, 0)");

        // =============== Boundary Values Tests =================
        // TC02: Test for a sphere with a center at the origin and point on the x-axis
        assertEquals(new Point(1, 0, 0), new Sphere(new Point(0, 0, 0), 1).getNormal(new Point(1, 0, 0)), "Failed to get the normal vector for a sphere with center at the origin and point on the x-axis");
    }
}