package geometries;

import primitives.Point;
import primitives.Ray;
import java.util.List;

/**
 * The Triangle class represents a triangle in 3D space.
 * It is a specific type of Polygon with three vertices.
 */
public class Triangle extends Polygon {

    /**
     * Constructs a Triangle using three points.
     *
     * @param p1 the first vertex of the triangle
     * @param p2 the second vertex of the triangle
     * @param p3 the third vertex of the triangle
     */
    public Triangle(Point p1, Point p2, Point p3) {
        super(p1, p2, p3);
    }

    @Override
    public List<Point> findIntersections(Ray ray) {
        return null;
    }
}
