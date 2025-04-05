package primitives;

/**
 * This class represents a ray in 3D space. A ray is defined by a starting point (head) and a direction vector.
 * The direction vector is normalized to ensure that it has a magnitude of 1.
 */
public final class Ray {
    /**
     * The starting point of the ray. This is where the ray originates.
     */
    private final Point head;

    /**
     * The direction vector of the ray. This vector defines the direction in which the ray extends.
     * The direction is normalized to ensure it has a magnitude of 1.
     */
    private final Vector direction;

    /**
     * Constructs a Ray object with the specified starting point and direction.
     * The direction vector is normalized to ensure a unit vector.
     *
     * @param head      The starting point of the ray.
     * @param direction The direction vector of the ray.
     */
    public Ray(Point head, Vector direction) {
        this.head = head;
        this.direction = direction.normalize();
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        return obj instanceof Ray other
                && head.equals(other.head)
                && direction.equals(other.direction);
    }

    public Point getPoint(double t) {
        // if t is zero, return the head point
        if(Util.isZero(t))
            return head;
        return head.add(direction.scale(t));
    }

    @Override
    public String toString() {
        return "" + head + direction;
    }

    public Vector getDirection() {
        return direction;
    }
    public Point getHead() {
        return head;
    }
}
