package primitives;

/**
 * The Point class represents a point in 3D space.
 * It is defined by three coordinates (x, y, z).
 */
public class Point {

    /**
     * The coordinates of the point, stored as a Double3 object.
     */
    protected final Double3 xyz;

    /**
     * A constant representing the origin point (0,0,0).
     */
    public static final Point ZERO = new Point(0, 0, 0);

    /**
     * Constructs a Point using three double values for the coordinates.
     *
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param z the z-coordinate
     */
    public Point(double x, double y, double z) {
        this.xyz = new Double3(x, y, z);
    }

    /**
     * Constructs a Point from an existing Double3 object.
     *
     * @param xyz a Double3 object representing the coordinates
     */
    public Point(Double3 xyz) {
        this.xyz = xyz;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        return (obj instanceof Point other)
                && this.xyz.equals(other.xyz);
    }

    @Override
    public String toString() {
        return "" + xyz;
    }

    /**
     * Adds a vector to this point and returns the resulting point.
     *
     * @param vector the vector to add
     * @return a new Point representing the sum of this point and the vector
     */
    public Point add(Vector vector) {
        return new Point(xyz.add(vector.xyz));
    }

    /**
     * Subtracts another point from this point and returns the resulting vector.
     *
     * @param other the point to subtract
     * @return a Vector representing the difference between the points
     */
    public Vector subtract(Point other) {
        return new Vector(xyz.subtract(other.xyz));
    }

    /**
     * Calculates the Euclidean distance between this point and another point.
     *
     * @param other the other point
     * @return the distance between the points
     */
    public double distance(Point other) {
        return Math.sqrt(distanceSquared(other));
    }

    /**
     * Calculates the squared Euclidean distance between this point and another point.
     *
     * @param other the other point
     * @return the squared distance between the points
     */
    public double distanceSquared(Point other) {
        Double3 temp = this.xyz.subtract(other.xyz);
        temp = temp.product(temp);
        return temp.d1() + temp.d2() + temp.d3();
    }
}