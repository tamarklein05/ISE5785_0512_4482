package geometries;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import primitives.Point;
import primitives.Ray;

/**
 * The Geometries class represents a collection of geometric objects that can be intersected by a ray.
 * It allows adding multiple geometries and finding intersections with a given ray.
 */
public class Geometries extends Intersectable {

    /**
     * A list containing all geometric objects in the collection.
     */
    private final List<Intersectable> geometries = new LinkedList<>();

    /**
     * Default constructor that initializes an empty collection of geometries.
     */
    public Geometries() {
    }

    /**
     * Constructor that initializes the collection with given geometric objects.
     *
     * @param geometries One or more geometric objects to be added to the collection.
     */
    public Geometries(Intersectable... geometries) {
        add(geometries);
    }

    /**
     * Adds one or more geometric objects to the collection.
     *
     * @param geometries One or more geometric objects to be added.
     */
    public void add(Intersectable... geometries) {
        // Convert the array of geometries to a list and add all elements to the collection
        this.geometries.addAll(Arrays.asList(geometries));
    }

    @Override
    public List<Intersection> calculateIntersectionsHelper(Ray ray, double maxDistance) {
        List<Intersection> result = null;
        List<Intersection> toAdd = null;
        for (Intersectable geo : geometries) {
            toAdd = geo.calculateIntersections(ray, maxDistance);
            if (toAdd != null) {
                if (result == null) {
                    result = new LinkedList<>();
                }
                result.addAll(toAdd);
            }
        }
        return result;
    }
}
