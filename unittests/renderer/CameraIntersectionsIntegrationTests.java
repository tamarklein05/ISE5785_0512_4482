package renderer;

import geometries.Geometry;
import geometries.Intersectable;
import geometries.Sphere;
import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Vector;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Integration tests for the Camera class in conjunction with various geometries.
 * <p>
 * This class verifies that the {@link Camera#constructRay(int, int, int, int)} method
 * correctly computes rays through the view plane and that these rays intersect
 * geometric objects (spheres, planes, triangles) as expected.
 */
public class CameraIntersectionsIntegrationTests {

    /** Y-axis direction for camera orientation (pointing downward) */
    private final Vector yAxis = new Vector(0, -1, 0);

    /** Z-axis direction for camera orientation (pointing into the scene) */
    private final Vector zAxis = new Vector(0, 0, -1);

    /** Base camera builder with fixed direction, view plane size, and distance */
    private final Camera.Builder cameraBuilder = Camera.getBuilder()
            .setDirection(zAxis, yAxis)
            .setVpDistance(1)
            .setVpSize(3, 3);

    /** Default camera instance located at (0,0,0.5) */
    private final Camera camera = cameraBuilder.setLocation(new Point(0, 0, 0.5)).build();

    /**
     * Helper method to check how many intersections there are between the rays constructed by the camera
     * and a given geometry over a 3x3 pixel grid.
     *
     * @param camera          the camera used to construct rays
     * @param geometry        the geometry to intersect with the rays
     * @param expectedAmount  the expected number of intersection points
     */
    private void amountOfIntersections(Camera camera, Geometry geometry, int expectedAmount) {
        int intersections = 0;

        // Loop over each pixel (i, j) in the 3x3 view plane
        for (int j = 0; j < 3; j++)
            for (int i = 0; i < 3; i++) {
                List<Intersectable.Intersection> intersectionsList = geometry.findIntersections(camera.constructRay(3, 3, j, i));
                intersections += intersectionsList != null ? intersectionsList.size() : 0;
            }

        // Assert that the number of intersection points matches expectation
        assertEquals(expectedAmount, intersections, "Wrong amount of intersections");
    }

    /**
     * Test camera ray intersections with various spheres.
     * Validates how many rays intersect a sphere placed in front of the camera.
     */
    @Test
    void testSphereIntersection() {
        // TC01: A small sphere in front of the center pixel (2 intersections expected)
        amountOfIntersections(cameraBuilder.setLocation(Point.ZERO).build(), new Sphere(new Point(0, 0, -3), 1), 2);

        // TC02: Large sphere enclosing the whole view plane (18 intersections expected)
        amountOfIntersections(camera, new Sphere(new Point(0, 0, -2.5), 2.5), 18);

        // TC03: Medium sphere intersecting some rays (10 intersections expected)
        amountOfIntersections(camera, new Sphere(new Point(0, 0, -2), 2), 10);

        // TC04: Very large sphere in front of the camera (9 intersections, all rays intersect)
        amountOfIntersections(camera, new Sphere(new Point(0, 0, -1), 4), 9);

        // TC05: Sphere behind the camera (no intersections expected)
        amountOfIntersections(camera, new Sphere(new Point(0, 0, 1), 0.5), 0);
    }

    /**
     * Test camera ray intersections with various planes.
     * Tests how view rays intersect planes with different orientations.
     */
    @Test
    void testPlaneIntersection() {
        // TC01: Plane perpendicular to the camera direction (all rays intersect)
        amountOfIntersections(camera, new geometries.Plane(new Point(0, 0, -1), new Vector(0, 0, -1)), 9);

        // TC02: Plane tilted slightly upward (still intersects all rays)
        amountOfIntersections(camera, new geometries.Plane(new Point(0, 0, -1), new Vector(0, 1, -10)), 9);

        // TC03: Plane tilted more steeply (some rays miss)
        amountOfIntersections(camera, new geometries.Plane(new Point(0, 0, -1), new Vector(0, -1, -1)), 6);
    }

    /**
     * Test camera ray intersections with various triangles.
     * Checks how many rays intersect small or large triangles in the scene.
     */
    @Test
    void testTriangleIntersection() {
        // TC01: Small triangle in the center of the view (1 ray intersects)
        amountOfIntersections(camera, new geometries.Triangle(new Point(0, 1, -2),
                new Point(1, -1, -2),
                new Point(-1, -1, -2)), 1);

        // TC02: Slightly larger triangle (2 rays intersect)
        amountOfIntersections(camera, new geometries.Triangle(new Point(0, 20, -2),
                new Point(1, -1, -2),
                new Point(-1, -1, -2)), 2);
    }
}