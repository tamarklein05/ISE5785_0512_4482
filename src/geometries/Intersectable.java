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

    public final List<Point> findIntersections(Ray ray) {
        var list = calculateIntersections(ray);
        return list == null ? null : list.stream().map(intersection -> intersection.point).toList();
    }

    protected List<Intersection> calculateIntersectionsHelper(Ray ray){
        return null;
    }

    public final List<Intersection> calculateIntersections(Ray ray) {
        return calculateIntersectionsHelper(ray);
    }


    public static class Intersection {
        public final Geometry geometry;
        public final Point point;
        public final Material material;
        public Vector rayDirection;                      // direction of the ray that caused the intersection
        public Vector normal;                            // normal vector at the intersection point
        public double nv;                                // dot product of ray direction and normal
        public LightSource light;                        // the light source being considered
        public Vector lightDirection;                    // direction from light source to the point
        public double nl;                                // dot product of light direction and normal


        public Intersection(Geometry geometry, Point point) {
            this.geometry = geometry;
            this.point = point;
            this.material = geometry != null ? geometry.getMaterial() : null;
        }


        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            return (obj instanceof Intersection other)
                    && this.geometry == other.geometry && this.point.equals(other.point);
        }

        @Override
        public String toString() {
            return "" + geometry + point;
        }
    }
}
