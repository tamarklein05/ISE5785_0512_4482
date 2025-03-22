package geometries;

/**
 * The RadialGeometry class serves as an abstract base class for all geometries with a radius.
 * It extends the Geometry class and provides a common radius property.
 */
public abstract class RadialGeometry extends Geometry {

    /**
     * The radius of the geometric shape.
     */
    protected final double radius;

    /**
     * Constructs a RadialGeometry object with the specified radius.
     *
     * @param radius the radius of the geometry
     */
    public RadialGeometry(double radius) {
        this.radius = radius;
    }
}