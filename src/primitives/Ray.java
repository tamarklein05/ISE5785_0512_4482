package primitives;
import java.util.List;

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

    /**
     * Returns the point at a given parameter value along the ray.
     * <p>
     * The point is calculated by adding the direction vector scaled by the parameter t
     * to the ray's starting point (head). If t is zero, the method returns the head point itself.
     *
     * @param t The parameter value along the ray. A value of zero corresponds to the head point of the ray.
     * @return The point at the given parameter t along the ray.
     */
    public Point getPoint(double t) {
        // if t is zero, return the head point
        if(Util.isZero(t))
            return head;
        return head.add(direction.scale(t));
    }

    public Vector getDirection() {
        return direction;
    }
    public Point getHead() {
        return head;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        return obj instanceof Ray other
                && head.equals(other.head)
                && direction.equals(other.direction);
    }


    @Override
    public String toString() {
        return "" + head + direction;
    }

    /**
     *  method to find the closest point to the head of the ray
     * @param points list of points
     * @return the closest point to the head of the ray
     */
    public Point findClosestPoint(List<Point> points) {
        Point closest = null;
        double minDistance = Double.POSITIVE_INFINITY;
        for (Point point : points) {
            double distance = head.distance(point);
            if (distance < minDistance) {
                minDistance = distance;
                closest = point;
            }
        }
        return closest;
    }
}
