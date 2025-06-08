package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

import static primitives.Util.alignZero;
import static primitives.Util.isZero;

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
    public List<Intersection> calculateIntersectionsHelper(Ray ray) {

        //Check if the ray starts at one of the triangle 's vertices
        Point rayP0 = ray.getHead();
        if (rayP0.equals(this.vertices.get(0)) || rayP0.equals(this.vertices.get(1))
                || rayP0.equals(this.vertices.get(2))) {
            return null;
        }

        // Calculate the normals of the triangle's three edges
        Vector v1 = this.vertices.get(0).subtract(rayP0);
        Vector v2 = this.vertices.get(1).subtract(rayP0);
        Vector v3 = this.vertices.get(2).subtract(rayP0);
        Vector n1, n2, n3;
        try {
            n1 = v1.crossProduct(v2).normalize();
            n2 = v2.crossProduct(v3).normalize();
            n3 = v3.crossProduct(v1).normalize();
        } catch (IllegalArgumentException e) {
            return null;
        }

        // Check if the ray is parallel to any of the triangle's edges
        Vector rayDir = ray.getDirection();
        double vn1 = rayDir.dotProduct(n1);
        double vn2 = rayDir.dotProduct(n2);
        double vn3 = rayDir.dotProduct(n3);
        if (isZero(vn1) || isZero(vn2) || isZero(vn3)) {
            return null;
        }

        // Check if the ray intersects the triangle
        if ((vn1 > 0 && vn2 > 0 && vn3 > 0) || (vn1 < 0 && vn2 < 0 && vn3 < 0)) {
            List<Point> points = plane.findIntersections(ray);
            return points == null ? null : List.of(new Intersection(this, points.getFirst()));
        }
        return null;
    }

    @Override
    public Vector getNormal(Point point) {
        return super.getNormal(point);
    }
}


