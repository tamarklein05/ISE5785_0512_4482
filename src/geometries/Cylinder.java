package geometries;

import org.junit.jupiter.api.Test;
import primitives.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for geometries.Cylinder class
 */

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
        // If the point is the head of the axis
        if (point.equals(axis.getHead()))
            return axis.getDirection().scale(-1);

        // If the point is the end of the axis
        if (point.equals(axis.getHead().add(axis.getDirection().scale(height))))
            return axis.getDirection();

        // If the point is on the top or bottom surface of the cylinder
        if (axis.getHead().subtract(point).dotProduct(axis.getDirection()) == 0)
            return axis.getDirection().scale(-1);

        if (axis.getHead().add(axis.getDirection().scale(height)).subtract(point).dotProduct(axis.getDirection()) == 0)
            return axis.getDirection();

        // Otherwise, call the superclass method
        return super.getNormal(point);
    }

}

