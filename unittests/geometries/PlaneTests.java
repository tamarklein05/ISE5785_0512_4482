package geometries;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Vector;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for geometries.Tube class
 */
class PlaneTests {

    /**
     * Test method for {@link geometries.Plane#Plane(primitives.Point, primitives.Point, primitives.Point)}.
     */
    @Test
    void testConstructor() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Verify successful Plane construction
        assertDoesNotThrow(() -> new Plane(new Point(2, 1, 0), new Point(0, 3, 1), new Point(1, 0, 4)), "Failed to create a valid plane");

        // =============== Boundary Values Tests =================
        // TC02: Verify exception for collinear points
        assertThrows(IllegalArgumentException.class, () -> new Plane(new Point(2, 0, 0), new Point(4, 0, 0), new Point(6, 0, 0)), "Exception not thrown for collinear points");

        // TC03: Verify exception for duplicate points
        assertThrows(IllegalArgumentException.class, () -> new Plane(new Point(1, 1, 1), new Point(3, 3, 3), new Point(3, 3, 3)), "Exception not thrown for duplicate points");
    }

    /**
     * Test method for {@link geometries.Plane#getNormal(primitives.Point)}.
     */
    @Test
    void testGetNormal() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Verify correct normal vector computation
        Vector normal = new Plane(new Point(2, 0, 0), new Point(0, 2, 0), new Point(2, 2, 0)).getNormal(new Point(1, 1, 0));
        assertTrue(normal.equals(new Vector(0, 0, 1)) || normal.equals(new Vector(0, 0, -1)), "Incorrect normal vector computation for the plane");
    }
}