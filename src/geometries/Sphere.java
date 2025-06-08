package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

import static primitives.Util.alignZero;

/**
 * The Sphere class represents a sphere in 3D space.
 * It extends RadialGeometry and is defined by a center point and a radius.
 */
public class Sphere extends RadialGeometry {

    /**
     * The center point of the sphere.
     */
    private final Point center;

    /**
     * Constructs a Sphere with a given center point and radius.
     *
     * @param center the center of the sphere
     * @param radius the radius of the sphere
     */
    public Sphere(Point center, double radius) {
        super(radius);
        this.center = center;
    }

    @Override
    public Vector getNormal(Point point) {
        return point.subtract(center).normalize();
    }

    @Override

    protected List<Intersection> calculateIntersectionsHelper (Ray ray,double maxDistance) {


        // If the beginning point of the ray is on the sphere center, return the point
        // on the sphere's radius
        if (ray.getHead().equals(center))
            return List.of(new Intersection(this, ray.getPoint(radius)));

        Vector u = center.subtract(ray.getHead());
        double tM = alignZero(ray.getDirection().dotProduct(u));
        double d = alignZero(Math.sqrt(u.lengthSquared() - tM * tM));
        double tH = alignZero(Math.sqrt(radius * radius - d * d));
        double t1 = alignZero(tM + tH);
        double t2 = alignZero(tM - tH);

        // If there are no intersections, return null
        if (d >= radius)
            return null;
        if (t1 <= 0 && t2 <= 0)
            return null;

        // If there are two intersections, return them as a list
        if (t1 > 0 && t2 > 0)
            return List.of(new Intersection(this, ray.getPoint(t2)), new Intersection(this, ray.getPoint(t1))); // P1 & P2
        // If there is one intersection, return it as a list
        if (t1 > 0)
            return List.of(new Intersection(this, ray.getPoint(t1)));
        else
            return List.of(new Intersection(this, ray.getPoint(t2)));
    }

}