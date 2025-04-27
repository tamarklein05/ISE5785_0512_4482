package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

/**
 * The Triangle class represents a triangle in 3D space.
 * It is a specific type of Polygon with three vertices.
 */
public class Triangle extends Polygon {

    /**
     * Constructs a Triangle using three points.
     *
     * @param p1 the first vertex of the triangle
     * @param p2 the second vertex of the triangle
     * @param p3 the third vertex of the triangle
     */
    public Triangle(Point p1, Point p2, Point p3) {
        super(p1, p2, p3);
    }

    @Override
    public List<Point> findIntersections(Ray ray) {

        // Find the intersection points between the ray and the plane of the triangle
        List<Point> points = plane.findIntersections(ray);

        // If there are no intersection points, the ray does not intersect the triangle
        if (points == null) {
            return null;
        }

        // Get the first (and only) intersection point with the plane
        Point p = points.getFirst();

        // If the intersection point is exactly one of the triangle's vertices, we consider no intersection
        if (p.equals(vertices.get(0)) || p.equals(vertices.get(1)) || p.equals(vertices.get(2)))
            return null;

        // Calculate vectors from vertex 0 to the other two vertices
        Vector v0 = vertices.get(1).subtract(vertices.get(0));
        Vector v1 = vertices.get(2).subtract(vertices.get(0));

        // Calculate vector from vertex 0 to the intersection point
        Vector v2 = p.subtract(vertices.get(0));

        // Compute dot products needed for barycentric coordinates
        double dot00 = v0.dotProduct(v0);
        double dot01 = v0.dotProduct(v1);
        double dot02 = v0.dotProduct(v2);
        double dot11 = v1.dotProduct(v1);
        double dot12 = v1.dotProduct(v2);

        /*
         * Compute barycentric coordinates:
         * To determine if the point lies inside the triangle, we solve a system of two equations
         * using the dot products we computed. The system is:
         *   d00 * v + d01 * u = d02
         *   d01 * v + d11 * u = d12
         * Using Cramer's rule, we solve for u and v, and then compute w = 1 - u - v
         */

        // Calculate the inverse of the determinant of the system (for efficiency)
        double inverse = 1 / (dot00 * dot11 - dot01 * dot01);

        // Solve for barycentric coordinates u and v
        double u = (dot11 * dot02 - dot01 * dot12) * inverse;
        double v = (dot00 * dot12 - dot01 * dot02) * inverse;

        // Compute w as 1 - u - v
        double w = 1.0 - u - v;

        // Check if the point lies strictly inside the triangle
        // (All barycentric coordinates must be positive, and their sum must be 1)
        if (u > 0 && v > 0 && w > 0 && u + v + w <= 1) {
            return points; // Intersection point is inside the triangle
        }
        return null; // Otherwise, the intersection point is outside the triangle
    }
}
