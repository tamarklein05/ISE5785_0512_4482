package geometries;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Testing Polygons
 *
 * @author Dan
 */
class PolygonTests {
    /**
     * Delta value for accuracy when comparing the numbers of type 'double' in
     * assertEquals
     */
    private static final double DELTA = 0.000001;

    /**
     * Test method for {@link geometries.Polygon#Polygon(primitives.Point...)}.
     */
    @Test
    void testConstructor() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Correct concave quadrangular with vertices in correct order
        assertDoesNotThrow(() -> new Polygon(new Point(0, 0, 1),
                        new Point(1, 0, 0),
                        new Point(0, 1, 0),
                        new Point(-1, 1, 1)),
                "Failed constructing a correct polygon");

        // TC02: Wrong vertices order
        assertThrows(IllegalArgumentException.class, //
                () -> new Polygon(new Point(0, 0, 1), new Point(0, 1, 0), new Point(1, 0, 0), new Point(-1, 1, 1)), //
                "Constructed a polygon with wrong order of vertices");

        // TC03: Not in the same plane
        assertThrows(IllegalArgumentException.class, //
                () -> new Polygon(new Point(0, 0, 1), new Point(1, 0, 0), new Point(0, 1, 0), new Point(0, 2, 2)), //
                "Constructed a polygon with vertices that are not in the same plane");

        // TC04: Concave quadrangular
        assertThrows(IllegalArgumentException.class, //
                () -> new Polygon(new Point(0, 0, 1), new Point(1, 0, 0), new Point(0, 1, 0),
                        new Point(0.5, 0.25, 0.5)), //
                "Constructed a concave polygon");

        // =============== Boundary Values Tests ==================

        // TC10: Vertex on a side of a quadrangular
        assertThrows(IllegalArgumentException.class, //
                () -> new Polygon(new Point(0, 0, 1), new Point(1, 0, 0), new Point(0, 1, 0),
                        new Point(0, 0.5, 0.5)),
                "Constructed a polygon with vertix on a side");

        // TC11: Last point = first point
        assertThrows(IllegalArgumentException.class, //
                () -> new Polygon(new Point(0, 0, 1), new Point(1, 0, 0), new Point(0, 1, 0), new Point(0, 0, 1)),
                "Constructed a polygon with vertice on a side");

        // TC12: Co-located points
        assertThrows(IllegalArgumentException.class, //
                () -> new Polygon(new Point(0, 0, 1), new Point(1, 0, 0), new Point(0, 1, 0), new Point(0, 1, 0)),
                "Constructed a polygon with vertice on a side");

    }

    /**
     * Test method for {@link geometries.Polygon#getNormal(primitives.Point)}.
     */
    @Test
    void testGetNormal() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: There is a simple single test here - using a quad
        Point[] pts =
                {new Point(0, 0, 1), new Point(1, 0, 0), new Point(0, 1, 0), new Point(-1, 1, 1)};
        Polygon pol = new Polygon(pts);
        // ensure there are no exceptions
        assertDoesNotThrow(() -> pol.getNormal(new Point(0, 0, 1)), "");
        // generate the test result
        Vector result = pol.getNormal(new Point(0, 0, 1));
        // ensure |result| = 1
        assertEquals(1, result.length(), DELTA, "Polygon's normal is not a unit vector");
        // ensure the result is orthogonal to all the edges
        for (int i = 0; i < 3; ++i)
            assertEquals(0d, result.dotProduct(pts[i].subtract(pts[i == 0 ? 3 : i - 1])), DELTA,
                    "Polygon's normal is not orthogonal to one of the edges");
    }
    /**
     * Test method for {@link geometries.Polygon#findIntersections(primitives.Ray)}.
     */
    @Test
    public void testFindIntersections() {

        // Reusable vector for ray direction in the tests
        Vector v1 = new Vector(0, 0, 1);

        // Reusable polygon object for intersection tests
        Polygon pol = new Polygon(new Point(0, 0, 1), new Point(2, 0, 1), new Point(2, 2, 1), new Point(0, 2, 1));

        // Reusable plane object for intersection tests
        Plane pl = new Plane(new Point(0, 0, 1), new Point(1, 0, 1), new Point(0, 1, 1));

        // Variable for reusable ray in the tests
        Ray ray;

        // ============ Equivalence Partitions Tests ==============

        // TC01: Test case where the point is inside the polygon
        ray = new Ray(new Point(1, 1, 0), v1);
        assertEquals(List.of(new Point(1, 1, 1)), pol.findIntersections(ray),
                "Unexpected intersection with polygon when the point is inside");

        // TC02: Test case where the point is on the edge of the plane
        ray = new Ray(new Point(-1, 1, 0), v1);
        // Check intersection with plane
        assertEquals(List.of(new Point(-1, 1, 1)), pl.findIntersections(ray),
                "Unexpected intersection with plane when the point is on the edge");
        // Ensure no intersection with the polygon
        assertNull(pol.findIntersections(ray), "Unexpected intersection with polygon when the point is on the edge");

        // TC03: Test case where the point is on the vertex of the polygon
        ray = new Ray(new Point(-1, -1, 0), v1);
        // Check intersection with plane
        assertEquals(List.of(new Point(-1, -1, 1)), pl.findIntersections(ray),
                "Unexpected intersection with plane when the point is on the vertex");
        // Ensure no intersection with the polygon
        assertNull(pol.findIntersections(ray), "Unexpected intersection with polygon when the point is on the vertex");

        // =============== Boundary Values Tests ==================

        // TC11: Test case where the point is exactly on a vertex of the polygon
        ray = new Ray(new Point(0, 2, 0), v1);
        // Check intersection with plane at the vertex
        assertEquals(List.of(new Point(0, 2, 1)), pl.findIntersections(ray),
                "Unexpected intersection with plane when the point is exactly on a vertex");
        // Ensure no intersection with the polygon
        assertNull(pol.findIntersections(ray), "Unexpected intersection with polygon when the point is exactly on a vertex");

        // TC12: Test case where the point is exactly on the edge of the polygon
        ray = new Ray(new Point(0, 1, 0), v1);
        // Check intersection with plane at the edge
        assertEquals(List.of(new Point(0, 1, 1)), pl.findIntersections(ray),
                "Unexpected intersection with plane when the point is on the edge");
        // Ensure no intersection with the polygon
        assertNull(pol.findIntersections(ray), "Unexpected intersection with polygon when the point is on the edge");

        // TC13: Test case where the point is on the continuation of the edge
        ray = new Ray(new Point(0, 3, 0), v1);
        // Check intersection with plane at the continuation of the edge
        assertEquals(List.of(new Point(0, 3, 1)), pl.findIntersections(ray),
                "Unexpected intersection with plane when the point is on the continuation of the edge");
        // Ensure no intersection with the polygon
        assertNull(pol.findIntersections(ray), "Unexpected intersection with polygon when the point is on the continuation of the edge");


    }
}