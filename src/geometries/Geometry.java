package geometries;

import primitives.*;

import java.util.List;

/**
 * The Geometry class serves as an abstract base class for all geometric shapes.
 * It enforces the implementation of a method to retrieve the normal vector at a given point.
 */
public abstract class Geometry extends Intersectable {

    protected Color emission = Color.BLACK;

    private Material material = new Material();

    public Material getMaterial() {
        return material;
    }

    public Geometry setMaterial(Material material) {
        this.material = material;
        return this;
    }

    /**
     * Returns the normal vector to the surface of the geometry at a given point.
     *
     * @param point the point on the geometry's surface
     * @return the normal vector at the given point
     */
    public abstract Vector getNormal(Point point);

    public Color getEmission() {
        return emission;
    }

    public Geometry setEmission(Color emission) {
        this.emission = emission;
        return this;
    }

    @Override
    protected List<Intersection> calculateIntersectionsHelper(Ray ray, double maxDistance) {
        var list = calculateIntersections(ray, maxDistance);
        return list == null ? null : list.stream().map(intersection -> intersection).toList();
    }
}
