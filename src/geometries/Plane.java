package geometries;

import primitives.Point;
import primitives.Vector;
import primitives.Ray;

import java.util.List;

import primitives.Util;

/**
 * The Plane class represents a plane in 3D space.
 * A plane is defined either by three non-collinear points or by a point and a normal vector.
 */
public class Plane extends Geometry {

    /**
     * A reference point on the plane.
     */
    private final Point q;

    /**
     * The normal vector of the plane.
     */
    private final Vector normal;

    /**
     * Constructs a Plane using three non-collinear points.
     * The normal vector is computed as the cross product of two edges formed by the points.
     *
     * @param p1 the first point
     * @param p2 the second point
     * @param p3 the third point
     */
    public Plane(Point p1, Point p2, Point p3) {
        this.q = p1;
        this.normal = p2.subtract(p1).crossProduct(p3.subtract(p1)).normalize();
    }

    /**
     * Constructs a Plane using a reference point and a normal vector.
     *
     * @param point  a point on the plane
     * @param normal the normal vector to the plane
     */
    public Plane(Point point, Vector normal) {
        this.q = point;
        if (normal.length() != 1)
            normal = normal.normalize();
        this.normal = normal;
    }

    @Override
    public Vector getNormal(Point point) {
        return normal;
    }

    @Override
    public List<Point> findIntersections(Ray ray) {
        Vector direction = ray.getDirection();
        Point p0 = ray.getPoint(0);
        // If the ray is parallel to the plane or originates at the reference point q, there is no intersection
        if (Util.isZero(direction.dotProduct(normal)) || q.equals(p0))
            return null;

        // Compute the intersection distance t using the plane equation
        double t = normal.dotProduct(q.subtract(p0)) / normal.dotProduct(direction);

        // If t is negative or zero, the intersection is behind or on the ray's origin, so return null
        return t <= 0 ? null : List.of(p0.add(direction.scale(t)));
    }
}