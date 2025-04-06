package geometries;

import primitives.*;

/**
 * The Cylinder class represents a finite cylinder in 3D space.
 * It extends the Tube class and includes a height parameter.
 */
public class Cylinder extends Tube {

    /**
     * The height of the cylinder.
     */
    private final double height;

    /**
     * Constructs a Cylinder object with a specified axis, height, and radius.
     *
     * @param axis   the central axis of the cylinder, represented as a Ray
     * @param height the height of the cylinder
     * @param radius the radius of the cylinder's base
     */
    public Cylinder(Ray axis, double height, double radius) {
        super(axis, radius);
        this.height = height;
    }

    @Override
    public Vector getNormal(Point point) {
        // The base center of the cylinder (starting point of the axis)
        Point p0 = axis.getPoint(0);
        // The direction vector of the cylinder's axis
        Vector dir = this.axis.getDirection();
        // A vector representing the displacement from the base to the top of the cylinder
        Vector dirP1 = dir.scale(height);

        // If the point is at the base of the axis, return the inverted direction
        if (point.equals(p0))
            return dir.scale(-1);

        // If the point is at the top end of the axis, return the direction as the normal
        if (point.equals(p0.add(dirP1)))
            return dir;

        // If the point is on one of the flat circular surfaces, return the appropriate normal
        if (p0.subtract(point).dotProduct(dir) == 0)
            return dir.scale(-1);

        if (p0.add(dirP1).subtract(point).dotProduct(dir) == 0)
            return dir;

        // If none of the previous conditions were met, use the normal calculation from the superclass
        return super.getNormal(point);
    }
}

