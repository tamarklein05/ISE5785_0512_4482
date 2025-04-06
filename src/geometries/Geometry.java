package geometries;

import primitives.*;

import java.util.List;

/**
 * The Geometry class serves as an abstract base class for all geometric shapes.
 * It enforces the implementation of a method to retrieve the normal vector at a given point.
 */
public abstract class Geometry implements Intersectable {

    /**
     * Returns the normal vector to the surface of the geometry at a given point.
     *
     * @param point the point on the geometry's surface
     * @return the normal vector at the given point
     */
    public abstract Vector getNormal(Point point);

    @Override
    public abstract List<Point> findIntersections(Ray ray);
}