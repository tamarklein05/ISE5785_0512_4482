package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

/**
 * The Tube class represents an infinite cylindrical surface in 3D space.
 * It is defined by a central axis and a radius.
 */
public class Tube extends RadialGeometry {

    /**
     * The central axis of the tube, represented as a Ray.
     */
    protected final Ray axis;

    /**
     * Constructs a Tube with a specified axis and radius.
     *
     * @param axis   the central axis of the tube
     * @param radius the radius of the tube
     */
    public Tube(Ray axis, double radius) {
        super(radius);
        this.axis = axis;
    }

    @Override
    public Vector getNormal(Point point) {

        Point p0 = this.axis.getPoint(0);

        //calculate the projection of the point on the axis
        double t = this.axis.getDirection().dotProduct(point.subtract(p0));
        if (t == 0)//if the vector is orthogonal to the axis
            return point.subtract(p0).normalize();

        //find center of the tube
        //return the normalized vector from the center of the tube to the point
        return point.subtract(this.axis.getPoint(t)).normalize();
    }

    @Override
    public List<Intersection> calculateIntersectionsHelper(Ray ray,double maxDistance) {
        return null;
    }
}
