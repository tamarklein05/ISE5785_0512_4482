package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

import static primitives.Util.*;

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
    protected List<Intersection> calculateIntersectionsHelper(Ray ray, double maxDistance) {
        // Calculate the dot product of the plane's normal vector with the ray's direction vector
        double nv = normal.dotProduct(ray.getDirection());
        if (isZero(nv)) { // if the dot product is zero, the ray is parallel to the plane and doesn't
            // intersect
            return null;
        }
        try {
            // Calculate the parameter t at which the ray intersects the plane
            Vector pSubtractP0 = q.subtract(ray.getHead());
            double t = alignZero((normal.dotProduct(pSubtractP0)) / nv);
            if (t <= 0) { // if t is negative or zero, the intersection point is behind the ray's origin
                return null;
            }
            // Return a list containing the intersection point
            return List.of(new Intersection(this, ray.getPoint(t)));
        } catch (Exception ex) { // if an exception occurs during the calculation, return null
            return null;
        }

    }
}