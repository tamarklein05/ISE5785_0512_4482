package geometries;

import org.junit.jupiter.api.Test;
import primitives.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for geometries.Geometries class
 */
class GeometriesTest {

    // Create a Geometries collection containing:
    // - A Sphere centered at (0, 0, 1) with radius 1
    // - A Triangle in the XY plane
    // - A Plane located at z = 3
    private final Geometries geometries = new Geometries(new Sphere(new Point(0, 0, 1), 1),
            new Triangle(new Point(1, 0, 0), new Point(1, 1, 0), new Point(0, 1, 0)),
            new Plane(new Point(0, 0, 3), new Vector(0, 0, 1)));

    /**
     * Test method for {@link geometries.Geometries#findIntersections(primitives.Ray)}.
     */
    @Test
    void findIntersections() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: The ray intersects both the sphere, the triangle, and the plane (total 3 intersections)
        assertEquals(3, geometries.findIntersections(new Ray(new Point(0, -2, 0), new Vector(0, 1, 1))).size(), "some geometries are intersected");

        // ================= Boundary Values Tests =================

        // TC02: No geometries exist, so the result should be null (no intersections)
        assertNull(new Geometries().findIntersections(new Ray(new Point(1, 1, 1), new Vector(1, 1, 1))), "empty geometries list");

        // TC03: The ray does not intersect with any of the geometries
        assertNull(geometries.findIntersections(new Ray(new Point(1, 1, 2.5), new Vector(1, 0, 0))), "no geometry is intersected");

        // TC04: The ray intersects only one geometry (the sphere), resulting in two intersection points
        assertEquals(2, geometries.findIntersections(new Ray(new Point(0, -2, 1), new Vector(0, 1, 0))).size(), "one geometry is intersected");

        // TC05: The ray intersects all geometries: the sphere (twice), the triangle, and the plane (total 4 intersections)
        assertEquals(4, geometries.findIntersections(new Ray(new Point(0.6, 0.6, -2), new Vector(0, 0, 1))).size(), "all geometries are intersected");
    }
}