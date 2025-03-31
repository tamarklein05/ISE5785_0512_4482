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
        assertDoesNotThrow(() -> new Plane(new Point(1, 0, 0), new Point(0, 1, 0), new Point(0, 0, 1)), "Failed to create a valid plane");

        // =============== Boundary Values Tests =================
        // TC02: Test for a plane that the points are on the same line
        assertThrows(IllegalArgumentException.class, () -> new Plane(new Point(1, 0, 0), new Point(2, 0, 0), new Point(3, 0, 0)), "Failed to throw an exception when creating a plane with points on the same line");

        // TC03: Test for a plane that the points are converge-the second and the third points
        assertThrows(IllegalArgumentException.class, () -> new Plane(new Point(0, 0, 0), new Point(1, 1, 1), new Point(1, 1, 1)), "Failed to throw an exception when creating a plane with points that converge");

        // TC04: Test for a plane that the points are converge-the second and the first points
        assertThrows(IllegalArgumentException.class, () -> new Plane(new Point(1, 1, 1), new Point(1, 1, 1), new Point(0, 0, 0)), "Failed to throw an exception when creating a plane with points that converge");

        // TC05: Test for a plane that the points are converge-the first and the third points
        assertThrows(IllegalArgumentException.class, () -> new Plane(new Point(1, 1, 1), new Point(0, 0, 0), new Point(1, 1, 1)), "Failed to throw an exception when creating a plane with points that converge");

        // TC06: Test for a plane that the points are converge-all the points
        assertThrows(IllegalArgumentException.class, () -> new Plane(new Point(1, 1, 1), new Point(1, 1, 1), new Point(1, 1, 1)), "Failed to throw an exception when creating a plane with points that converge");// TC02: Test for a plane that the points are on the same line
        assertThrows(IllegalArgumentException.class, () -> new Plane(new Point(1, 0, 0), new Point(2, 0, 0), new Point(3, 0, 0)), "Failed to throw an exception when creating a plane with points on the same line");

        // TC03: Test for a plane that the points are converge-the second and the third points
        assertThrows(IllegalArgumentException.class, () -> new Plane(new Point(0, 0, 0), new Point(1, 1, 1), new Point(1, 1, 1)), "Failed to throw an exception when creating a plane with points that converge");

        // TC04: Test for a plane that the points are converge-the second and the first points
        assertThrows(IllegalArgumentException.class, () -> new Plane(new Point(1, 1, 1), new Point(1, 1, 1), new Point(0, 0, 0)), "Failed to throw an exception when creating a plane with points that converge");

        // TC05: Test for a plane that the points are converge-the first and the third points
        assertThrows(IllegalArgumentException.class, () -> new Plane(new Point(1, 1, 1), new Point(0, 0, 0), new Point(1, 1, 1)), "Failed to throw an exception when creating a plane with points that converge");

        // TC06: Test for a plane that the points are converge-all the points
        assertThrows(IllegalArgumentException.class, () -> new Plane(new Point(1, 1, 1), new Point(1, 1, 1), new Point(1, 1, 1)), "Failed to throw an exception when creating a plane with points that converge");
    }

    /**
     * Test method for {@link geometries.Plane#getNormal(primitives.Point)}.
     */
    @Test
    void testGetNormal() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Verify correct normal vector computation
        Vector normal = new Plane(new Point(1, 0, 0), new Point(0, 1, 0), new Point(1, 1, 0)).getNormal(new Point(1, 1, 0));
        assertTrue(normal.equals(new Vector(0, 0, 1)) || normal.equals(new Vector(0, 0, -1)), "Incorrect normal vector computation for the plane");
    }
}