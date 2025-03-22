package primitives;

public class Vector extends Point {
    public Vector(double x, double y, double z) {
        super(x, y, z);
        if (xyz.equals(Double3.ZERO)) {
            throw new IllegalArgumentException("A vector cannot be the zero vector");
        }
    }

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

    public double lengthSquared() {
        return this.dotProduct(this);
    }

    public double length() {
        return Math.sqrt(this.lengthSquared());
    }

    public Vector add(Vector v) {
        return new Vector(this.xyz.add(v.xyz));
    }

    public Vector scale(double scalar) {
        return new Vector(this.xyz.scale(scalar));
    }

    public double dotProduct(Vector v) {
        return this.xyz.d1() * v.xyz.d1() + this.xyz.d2() * v.xyz.d2() + this.xyz.d3() * v.xyz.d3();
    }

    public Vector crossProduct(Vector v) {
        return new Vector(this.xyz.d2() * v.xyz.d3() - this.xyz.d3() * v.xyz.d2(),
                this.xyz.d3() * v.xyz.d1() - this.xyz.d1() * v.xyz.d3(),
                this.xyz.d1() * v.xyz.d2() - this.xyz.d2() * v.xyz.d1());
    }

    public Vector normalize() {
        return new Vector(this.xyz.reduce(this.length()));
    }
}
