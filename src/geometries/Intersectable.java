package geometries;
import primitives.Point;
import primitives.Ray;
import java.util.List;

/**
 * Intersectable interface for geometries that can be intersected by rays.
 * It provides a method to find intersections between a ray and the geometry.
 */
public interface Intersectable {

    /**
     * Finds the intersections between a ray and the geometry.
     *
     * @param ray The ray to check for intersections.
     * @return A list of intersection points, or an empty list if there are no intersections.
     */
    public List<Point> findIntersections(Ray ray);
}
