package primitives;

public final class Ray
{
    private final Point head;
    private final Vector direction;
    private static final double DELTA = 0.1;

    public Ray(Point head, Vector direction)
    {
        this.head = head;
        this.direction = direction.normalize();
    }

    @Override
    public boolean equals(Object obj)
    {
        if (this == obj) return true;
        return obj instanceof Ray other
                && head.equals(other.head)
                && direction.equals(other.direction);
    }

    @Override
    public String toString()
    {
        return "" + head + direction;
    }
}
