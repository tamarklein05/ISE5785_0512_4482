package primitives;

import geometries.Intersectable.Intersection;

import java.util.List;

/**
 * This class represents a ray in 3D space. A ray is defined by a starting point (head) and a direction vector.
 * The direction vector is normalized to ensure that it has a magnitude of 1.
 */
public final class Ray {
    private static final double DELTA = 0.000001;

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

    public Ray(Point head, Vector direction, Vector normal) {
        this.direction = direction;
        double nv = normal.dotProduct(this.direction);
        this.head = head.add(normal.scale(nv > 0 ? DELTA : -DELTA));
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
        if (Util.isZero(t))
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
     * Finds and returns the point from the provided list that is closest to the head point.
     *
     * @param intersections a list of {@link Point} objects to search through
     * @return the {@link Point} from the list that is closest to the head, or {@code null} if the list is empty
     */
    public Intersection findClosestIntersection(List<Intersection> intersections) {
        if (intersections == null || intersections.isEmpty()) return null;
        // Variable to store the closest point found so far; initially null
        Intersection closest = null;
        ;

        // Initialize the minimum distance with the largest possible value
        double minDistance = Double.POSITIVE_INFINITY;

        // Iterate through each point in the list
        for (Intersection inter : intersections) {
            // Calculate the distance between the current point and the head point
            double distance = head.distance(inter.point);

            // If the current distance is smaller than the current minimum, update both
            if (distance < minDistance) {
                minDistance = distance;
                closest = inter;
            }
        }

        // Return the closest point found, or null if list was empty
        return closest;
    }

    public Point findClosestPoint(List<Point> points) {
        return points == null ? null
                : findClosestIntersection(points.stream().map(p -> new Intersection(null, p)).toList()).point;
    }

}


