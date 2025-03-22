package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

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
        return null; // Implementation needed
    }
}

