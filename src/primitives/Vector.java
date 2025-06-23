package primitives;

/**
 * This class represents a vector in 3D space. A vector is defined by its components (x, y, z),
 * and it supports various vector operations such as addition, scaling, dot product, and cross product.
 * Vectors cannot be zero vectors (0, 0, 0).
 */
public class Vector extends Point {

    public static final Vector AXIS_X = new Vector(1, 0, 0);
    public static final Vector AXIS_Y = new Vector(0, 1, 0);
    public static final Vector AXIS_Z = new Vector(0, 0, 1);

    /**
     * Constructs a vector using the provided x, y, and z components.
     * Throws an IllegalArgumentException if the vector is a zero vector.
     *
     * @param x The x component of the vector.
     * @param y The y component of the vector.
     * @param z The z component of the vector.
     */
    public Vector(double x, double y, double z) {
        super(x, y, z);
        if (xyz.equals(Double3.ZERO)) {
            throw new IllegalArgumentException("A vector cannot be the zero vector");
        }
    }

    /**
     * Constructs a vector using the provided Double3 object.
     * Throws an IllegalArgumentException if the vector is a zero vector.
     *
     * @param xyz The components of the vector as a Double3 object.
     */
    public Vector(Double3 xyz) {
        super(xyz);
        if (xyz.equals(Double3.ZERO)) {
            throw new IllegalArgumentException("A vector cannot be the zero vector");
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        return obj instanceof Vector other && super.equals(other);
    }

    @Override
    public String toString() {
        return "->" + super.toString();
    }

    /**
     * Returns the squared length (magnitude) of the vector.
     * This is useful for comparing lengths without computing a square root.
     *
     * @return The squared length of the vector.
     */
    public double lengthSquared() {
        return this.dotProduct(this);
    }

    /**
     * Returns the length (magnitude) of the vector.
     *
     * @return The length of the vector.
     */
    public double length() {
        return Math.sqrt(this.lengthSquared());
    }

    /**
     * Adds this vector to another vector.
     *
     * @param v The vector to add to this vector.
     * @return A new vector that is the sum of the two vectors.
     */
    public Vector add(Vector v) {
        return new Vector(this.xyz.add(v.xyz));
    }

    /**
     * Scales the vector by a given scalar.
     *
     * @param scalar The scalar value to scale the vector by.
     * @return A new vector that is scaled by the given scalar.
     */
    public Vector scale(double scalar) {
        return new Vector(this.xyz.scale(scalar));
    }

    /**
     * Computes the dot product of this vector with another vector.
     *
     * @param v The vector to compute the dot product with.
     * @return The dot product of the two vectors.
     */
    public double dotProduct(Vector v) {
        return this.xyz.d1() * v.xyz.d1() + this.xyz.d2() * v.xyz.d2() + this.xyz.d3() * v.xyz.d3();
    }

    /**
     * Computes the cross product of this vector with another vector.
     * The cross product of two vectors results in a new vector that is perpendicular to both.
     *
     * @param v The vector to compute the cross product with.
     * @return A new vector representing the cross product of the two vectors.
     */
    public Vector crossProduct(Vector v) {
        return new Vector(this.xyz.d2() * v.xyz.d3() - this.xyz.d3() * v.xyz.d2(),
                this.xyz.d3() * v.xyz.d1() - this.xyz.d1() * v.xyz.d3(),
                this.xyz.d1() * v.xyz.d2() - this.xyz.d2() * v.xyz.d1());
    }

    /**
     * Normalizes the vector to have a length of 1.
     * This is done by dividing each component by the length of the vector.
     *
     * @return A new vector that is the normalized version of this vector.
     */
    public Vector normalize() {
        return new Vector(this.xyz.reduce(this.length()));
    }

    public Vector createNormal() {
        if (xyz.equals(Double3.ZERO)) {
            throw new IllegalArgumentException("Cannot create a normal from a zero vector");
        }
        return new Vector(xyz.d2(), -xyz.d1(), 0);
    }
}
