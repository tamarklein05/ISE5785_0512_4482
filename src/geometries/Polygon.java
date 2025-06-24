package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Util;
import primitives.Vector;


import java.util.LinkedList;
import java.util.List;

import static primitives.Util.*;

/**
 * Polygon class represents two-dimensional polygon in 3D Cartesian coordinate
 * system
 *
 * @author Dan
 */
public class Polygon extends Geometry {
    /**
     * List of polygon's vertices
     */
    protected final List<Point> vertices;
    /**
     * Associated plane in which the polygon lays
     */
    protected final Plane plane;
    /**
     * The size of the polygon - the amount of the vertices in the polygon
     */
    private final int size;

    /**
     * Polygon constructor based on vertices list. The list must be ordered by edge
     * path. The polygon must be convex.
     *
     * @param vertices list of vertices according to their order by
     *                 edge path
     * @throws IllegalArgumentException in any case of illegal combination of
     *                                  vertices:
     *                                  <ul>
     *                                  <li>Less than 3 vertices</li>
     *                                  <li>Consequent vertices are in the same
     *                                  point
     *                                  <li>The vertices are not in the same
     *                                  plane</li>
     *                                  <li>The order of vertices is not according
     *                                  to edge path</li>
     *                                  <li>Three consequent vertices lay in the
     *                                  same line (180&#176; angle between two
     *                                  consequent edges)
     *                                  <li>The polygon is concave (not convex)</li>
     *                                  </ul>
     */
    public Polygon(Point... vertices) {
        if (vertices.length < 3)
            throw new IllegalArgumentException("A polygon can't have less than 3 vertices");
        this.vertices = List.of(vertices);
        size = vertices.length;

        // Generate the plane according to the first three vertices and associate the
        // polygon with this plane.
        // The plane holds the invariant normal (orthogonal unit) vector to the polygon
        plane = new Plane(vertices[0], vertices[1], vertices[2]);
        if (size == 3) return; // no need for more tests for a Triangle

        Vector n = plane.getNormal(vertices[0]);
        // Subtracting any subsequent points will throw an IllegalArgumentException
        // because of Zero Vector if they are in the same point
        Vector edge1 = vertices[size - 1].subtract(vertices[size - 2]);
        Vector edge2 = vertices[0].subtract(vertices[size - 1]);

        // Cross Product of any subsequent edges will throw an IllegalArgumentException
        // because of Zero Vector if they connect three vertices that lay in the same
        // line.
        // Generate the direction of the polygon according to the angle between last and
        // first edge being less than 180deg. It is hold by the sign of its dot product
        // with the normal. If all the rest consequent edges will generate the same sign
        // - the polygon is convex ("kamur" in Hebrew).
        boolean positive = edge1.crossProduct(edge2).dotProduct(n) > 0;
        for (var i = 1; i < size; ++i) {
            // Test that the point is in the same plane as calculated originally
            if (!isZero(vertices[i].subtract(vertices[0]).dotProduct(n)))
                throw new IllegalArgumentException("All vertices of a polygon must lay in the same plane");
            // Test the consequent edges have
            edge1 = edge2;
            edge2 = vertices[i].subtract(vertices[i - 1]);
            if (positive != (edge1.crossProduct(edge2).dotProduct(n) > 0))
                throw new IllegalArgumentException("All vertices must be ordered and the polygon must be convex");
        }
    }

    @Override
    public Vector getNormal(Point point) {
        return plane.getNormal(point);
    }

//    @Override
//    public List<Intersection> calculateIntersectionsHelper(Ray ray) {
//
//        // Initialize a list to hold the normals (perpendicular vectors) of the polygon's edges
//        List<Vector> edgeNormals = new LinkedList<>();
//
//        // Get the starting point and direction of the ray
//        final Point rayOrigin = ray.getPoint(0);
//        final Vector rayDirection = ray.getDirection();
//
//        // Calculate the normal vector for each edge of the polygonal base:
//
//        // Start with the first vector from the ray origin to the first vertex
//        Vector vectorToPreviousVertex = vertices.getFirst().subtract(rayOrigin);
//
//        // Iterate over each vertex (starting from the second one)
//        for (Point vertex : vertices.subList(1, size)) {
//            // Create the vector from the ray origin to the current vertex
//            Vector vectorToCurrentVertex = vertex.subtract(rayOrigin);
//
//            // Calculate the normal of the triangle formed by rayOrigin, previous vertex, and current vertex
//            edgeNormals.add(vectorToPreviousVertex.crossProduct(vectorToCurrentVertex).normalize());
//
//            // Update for the next iteration
//            vectorToPreviousVertex = vectorToCurrentVertex;
//        }
//
//        // Add the normal for the edge connecting the last vertex back to the first vertex
//        edgeNormals.add(
//                vertices.getLast().subtract(rayOrigin)
//                        .crossProduct(vertices.getFirst().subtract(rayOrigin))
//                        .normalize()
//        );
//
//        // Determine if the ray direction is consistently on one side of all the polygon's edges:
//
//        // Check the initial side (positive or negative) based on the first edge normal
//        boolean allDotProductsPositive = rayDirection.dotProduct(edgeNormals.getFirst()) > 0;
//
//        // Verify that all dot products have the same sign
//        for (Vector edgeNormal : edgeNormals) {
//            double dotProduct = rayDirection.dotProduct(edgeNormal);
//
//            // If the dot product is zero (ray is parallel to edge) or changes sign, no intersection occurs
//            if (Util.isZero(dotProduct) || (dotProduct > 0 != allDotProductsPositive)) {
//                return null;
//            }
//        }
//
//        // If the ray passes the side test for all edges, check the intersection with the base plane:
//
//        // Create the base plane defined by the first three vertices
//        Plane basePlane = new Plane(vertices.getFirst(), vertices.get(1), vertices.get(2));
//
//        // Find and return the intersection points of the ray with the base plane
//        return basePlane.calculateIntersectionsHelper(ray)

//    }

    @Override
    public List<Intersection> calculateIntersectionsHelper(Ray ray) {
        // Check if the ray intersects the plane
        var intersections = plane.calculateIntersectionsHelper(ray);
        if (intersections == null) return null; // no intersection with the plane

        // Check if the intersection point is inside the polygon
        Point p0 = ray.getHead();
        Vector v = ray.getDirection();
        double product;
        double sign = 0;
        Vector edge1, edge2;
        for (int i = 0; i < size; ++i) {
            edge1 = vertices.get(i).subtract(p0);
            edge2 = vertices.get((i + 1) % size).subtract(p0);
            Vector n = edge1.crossProduct(edge2);
            product = v.dotProduct(n);
            if (isZero(product)) return null; // intersection point is on the edge
            if (isZero(sign))
                sign = product > 0 ? 1 : -1;
            if (sign == -1 && product > 0 || sign == 1 && product < 0) return null;
        }
        return List.of(new Intersection(this, intersections.getFirst().point)); // intersection point is inside the polygon
    }


}