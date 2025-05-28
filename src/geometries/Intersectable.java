package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import lighting.LightSource;
import primitives.Material;


import java.util.List;

/**
 * Intersectable interface for geometries that can be intersected by rays.
 * It provides a method to find intersections between a ray and the geometry.
 */
public abstract class Intersectable {

    /**
     * Finds the intersections of a ray with the geometry.
     *
     * @param ray the ray to check for intersections
     * @return a list of intersection points, or null if there are no intersections
     */
    public final List<Point> findIntersections(Ray ray) {
        var list = calculateIntersections(ray);
        return list == null ? null : list.stream().map(intersection -> intersection.point).toList();
    }

    /**
     * Calculates the intersections of a ray with the geometry.
     * This method should be implemented by subclasses to provide specific intersection logic.
     *
     * @param ray the ray to check for intersections
     * @return a list of Intersection objects, or null if there are no intersections
     */
    protected abstract List<Intersection> calculateIntersectionsHelper(Ray ray);

    /**
     * Calculates the intersections of a ray with the geometry.
     * This method is a wrapper around the protected method to provide a public interface.
     *
     * @param ray the ray to check for intersections
     * @return a list of Intersection objects, or null if there are no intersections
     */
    public final List<Intersection> calculateIntersections(Ray ray) {
        return calculateIntersectionsHelper(ray);
    }

    /**
     * Represents an intersection between a ray and a geometry.
     * Contains information about the geometry, intersection point, material, and related vectors.
     */
    public static class Intersection {

        /**
         * The geometry of the intersection
         */
        public final Geometry geometry;
        /**
         * The point of intersection
         */
        public final Point point;
        /**
         * The material of the intersection
         */
        public final Material material;
        /**
         * Vector of the ray direction for which we got the intersection point
         */
        public Vector v;
        /**
         * The normal vector in front of the body at the intersection point
         */
        public Vector normal;
        /**
         * The scalar product of the ray direction and normal vectors above
         */
        public double vNormal;
        /**
         * The light source (of type LightSource)
         */
        public LightSource light;
        /**
         * Direction vector from the light source to the intersection point
         */
        public Vector l;
        /**
         * The scalar product of the direction vectors from the light source and the normal above
         */
        public double lNormal;

        /**
         * Constructor for the Intersection class.
         */
        public Intersection(Geometry geometry, Point point) {
            this.geometry = geometry;
            this.point = point;
            this.material = geometry != null ? geometry.getMaterial() : null;

        }

        @Override
        public boolean equals(Object obj) {
            if (obj == null)
                return false;

            return obj instanceof Intersection other && other.geometry == this.geometry && this.point.equals(other.point);
        }

        @Override
        public String toString() {
            return "geometry=" + geometry +
                    ", point=" + point;
        }
    }
}

