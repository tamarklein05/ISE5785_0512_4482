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
    /**
     * Returns the point at a specific time (t) along the direction from the head.
     * If t is zero, the head point is returned. Otherwise, the point is calculated
     * by scaling the direction vector by t and adding it to the head.
     *
     * @param t The time (or scale factor) at which to calculate the point.
     *          If t is zero, the head point is returned.
     * @return The point at the specified time t along the direction from the head.
     */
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
    /**
     * Returns the direction vector of the object.
     *
     * @return The direction vector of the object.
     */
    public Vector getDirection() {
        return direction;
    }
    /**
     * Returns the head point of the object.
     *
     * @return The head point of the object.
     */
    public Point getHead() {
        return head;
    }
}
