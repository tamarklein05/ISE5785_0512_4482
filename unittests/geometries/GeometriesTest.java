package geometries;

import org.junit.jupiter.api.Test;
import primitives.*;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Unit tests for geometries.Geometries class
 */
class GeometriesTest {


    private final Geometries geometries = new Geometries(new Sphere(new Point(0, 0, 1), 1),
            new Triangle(new Point(1, 0, 0), new Point(1, 1, 0), new Point(0, 1, 0)),
            new Plane(new Point(0, 0, 3), new Vector(0, 0, 1)));

     @Test
    void add() {
    }
/**
 * Test method for {@link Geometries#findIntersections(primitives.Ray)}.
 */
    @Test
    void findIntersections() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: some geometries are intersected
        assertEquals(3, geometries.findIntersections(new Ray(new Point(0, -2, 0), new Vector(0, 1, 1))).size(), "some geometries are intersected");

        // ================= Boundary Values Tests =================

        // TC02: empty geometries list
        assertNull(new Geometries().findIntersections(new Ray(new Point(1, 1, 1), new Vector(1, 1, 1))), "empty geometries list");

        // TC03: no geometry is intersected
        assertNull(geometries.findIntersections(new Ray(new Point(1, 1, 2.5), new Vector(1, 0, 0))), "no geometry is intersected");

        // TC04: one geometry is intersected
        assertEquals(2, geometries.findIntersections(new Ray(new Point(0, -2, 1), new Vector(0, 1, 0))).size(), "one geometry is intersected");

        // TC05: all geometries are intersected
        assertEquals(4, geometries.findIntersections(new Ray(new Point(0.6, 0.6, -2), new Vector(0, 0, 1))).size(), "all geometries are intersected");
    }
}