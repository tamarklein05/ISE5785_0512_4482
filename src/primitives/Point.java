package primitives;

public class Point {
    protected final Double3 xyz;

    public static final Point ZERO = new Point(0, 0, 0);

    public Point(double x, double y, double z) {
        this.xyz = new Double3(x, y, z);
    }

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

    public Point add(Vector vector) {
        return new Point(xyz.add(vector.xyz));
    }

    public Vector subtract(Point other) {
        return new Vector(xyz.subtract(other.xyz));
    }

    public double distance(Point other) {
        return Math.sqrt(distanceSquared(other));
    }

    public double distanceSquared(Point other) {
        Double3 temp = this.xyz.subtract(other.xyz);
        temp = temp.product(temp);
        return temp.d1() + temp.d2() + temp.d3();
    }
}
