package geometries;

import primitives.Ray;
import primitives.Point;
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

    /**
     * Returns the normal vector to the tube at a given point on its surface.
     *
     * @param point the point on the tube's surface
     * @return the normal vector at the given point
     */
    @Override
    public Vector getNormal(Point point) {

        double t = this.axis.getDirection().dotProduct(point.subtract(this.axis.getHead()));
        if(t == 0)//if the vector is orthogonal to the axis
            return point.subtract(this.axis.getHead()).normalize();
        //find center of the tube
        Point o = this.axis.getHead().add(this.axis.getDirection().scale(t));
        //return the normalized vector from the center of the tube to the point
        return point.subtract(o).normalize();
    }

    @Override
    public List<Point> findIntersections(Ray ray){
        return null;
    }


}
