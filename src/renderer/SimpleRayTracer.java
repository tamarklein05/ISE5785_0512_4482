package renderer;
import geometries.Intersectable.Intersection;
import primitives.Color;
import primitives.Ray;
import scene.Scene;

import java.util.List;

/**
 * A simple ray tracer implementation that calculates color at the closest intersection point
 * using only ambient lighting. This serves as a basic demonstration of ray tracing
 * without full lighting or shading models.
 */
public class SimpleRayTracer extends RayTracerBase {

    /**
     * Constructs a SimpleRayTracer with a given scene.
     *
     * @param scene the 3D scene to trace rays in
     */
    public SimpleRayTracer(Scene scene) {
        super(scene); // Call the base class constructor to set the scene
    }

    /**
     * Traces a ray through the scene and returns the color of the closest intersection point.
     * If there is no intersection, returns the background color of the scene.
     *
     * @param ray the ray to be traced
     * @return the color at the intersection point, or background color if none
     */
    @Override
    public Color traceRay(Ray ray) {
        // Find all intersection points between the ray and the scene's geometries
        List<Intersection> intersections = scene.geometries.calculateIntersections(ray);

        // If there are no intersections, return the background color
        if (intersections == null) {
            return scene.background;
        }

        // Find the closest point to the ray origin among all intersections
        Intersection closestPoint = ray.findClosestIntersection(intersections);

        // Calculate the color at the closest intersection point
        return calcColor(closestPoint);
    }

    /**
     * Calculates the color at a given point in the scene.
     * In this simple implementation, only ambient light is considered.
     *
     * @param intersection the point at which to calculate the color
     * @return the color from ambient lighting at that point
     */
    private Color calcColor(Intersection intersection) {
        // Return the ambient light intensity as the color (no diffuse/specular calculations)
        return intersection.geometry.getEmission().add(scene.ambientLight.getIntensity()); // Ia * ka + Ie
    }
}
