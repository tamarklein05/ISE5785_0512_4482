package geometries;

import primitives.Point;
import primitives.Vector;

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
//        this.normal = p2.subtract(p1)
//                .crossProduct(p3.subtract(p1))
//                .normalize();
        this.normal = null;
    }

    /**
     * Constructs a Plane using a reference point and a normal vector.
     *
     * @param point  a point on the plane
     * @param normal the normal vector to the plane
     */
    public Plane(Point point, Vector normal) {
        this.q = point;
        this.normal = normal.normalize();
    }

    /**
     * Returns the normal vector of the plane.
     *
     * @return the normal vector of the plane
     */
    public Vector getNormal() {
        return normal;
    }

    @Override
    public Vector getNormal(Point point) {
        return normal;
    }
}