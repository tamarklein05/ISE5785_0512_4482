package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import primitives.Util;

import java.util.List;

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
    public List<Intersection> calculateIntersectionsHelper(Ray ray) {

        // Get the starting point (origin) of the ray
        Point p0 = ray.getPoint(0);

        // Get the direction vector of the ray
        Vector dir = ray.getDirection();

        // Special case: if the ray starts exactly at the center of the sphere
        if (center.equals(p0)) {
            // The intersection point is along the ray direction at a distance of the radius
            Point intersectionPoint = p0.add(dir.scale(radius));
            return List.of(new Intersection(this, intersectionPoint));
        }

        // Vector from ray origin to sphere center
        Vector u = (center.subtract(p0));

        // Project vector u onto the ray direction to find centerProjection (the distance along the ray to the closest approach)
        double centerProjection = dir.dotProduct(u);

        // Compute the perpendicular distance from the center to the ray
        double centerToRayDistance = Util.alignZero(Math.sqrt(u.lengthSquared() - centerProjection * centerProjection));

        // If the distance from the center to the ray is greater than or equal to the radius, there is no intersection
        if (centerToRayDistance >= radius)
            return null;

        // Compute the distance from the point of closest approach to the intersection points
        double th = Math.sqrt(radius * radius - centerToRayDistance * centerToRayDistance);

        // Compute the two intersection distances along the ray
        double t1 = Util.alignZero(centerProjection - th);
        double t2 = Util.alignZero(centerProjection + th);

        // Case 1: the ray starts before the sphere and intersects at two points
        if (t1 > 0 && t2 > 0)
            return List.of(
                    new Intersection(this, p0.add(dir.scale(t1))), // First intersection point
                    new Intersection(this, p0.add(dir.scale(t2)))  // Second intersection point
            );
        if (t1 > 0)
            return List.of(new Intersection(this, p0.add(dir.scale(t1))));
        if (t2 > 0)
            return List.of(new Intersection(this, p0.add(dir.scale(t2))));
        return null;
    }
}