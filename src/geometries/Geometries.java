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
    protected List<Intersection> calculateIntersectionsHelper(Ray ray) {
        List<Intersection> intersections = null; // Final result: list of intersection points found

        for (Intersectable geometry : geometries) { // For each shape (geometry) in the Geometries collection
            List<Intersection> geoIntersections = geometry.calculateIntersections(ray); // Calculate its intersections

            if (geoIntersections != null) { // If intersections were found for this geometry
                if (intersections == null) { // Create the result list if this is the first time we find intersections
                    intersections = new LinkedList<>();
                }
                intersections.addAll(geoIntersections); // Add the found intersections to the final list
            }
        }

        return intersections; // Return all intersections found (or null if none)
    }

}
