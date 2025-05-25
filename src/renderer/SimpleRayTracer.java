package renderer;

import geometries.Intersectable.Intersection;
import lighting.LightSource;
import primitives.*;
import scene.Scene;

import java.util.List;

import static primitives.Util.isZero;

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
        return calcColor(closestPoint, ray);
    }

    /**
     * Calculates the color at a given point in the scene.
     * In this simple implementation, only ambient light is considered.
     *
     * @param intersection the point at which to calculate the color
     * @return the color from ambient lighting at that point
     */
    private Color calcColor(Intersection intersection, Ray ray) {
        boolean valid = preprocessIntersection(intersection, ray.getDirection());
        if (!valid) {
            return Color.BLACK;
        }
        return scene.ambientLight.getIntensity().scale(intersection.geometry.getMaterial().kA)
                .add(calcColorLocalEffects(intersection));
    }

    public boolean preprocessIntersection(Intersection intersection, Vector direction) {
        intersection.rayDirection = direction;
        intersection.normal = intersection.geometry.getNormal(intersection.point);
        intersection.nv = direction.dotProduct(intersection.normal);
        return !isZero(intersection.nv);
    }

    public boolean setLightSource(Intersection intersection, LightSource light) {
        intersection.light = light;
        intersection.lightDirection = light.getL(intersection.point);
        intersection.nl = Util.alignZero(intersection.normal.dotProduct(intersection.normal));
        return intersection.nv*intersection.nl>=0;
    }

    private Color calcColorLocalEffects(Intersection intersection) {
//        Color color = intersection.geometry.getEmission();
//        for (LightSource light : scene.lights) {
//
//            boolean valid = setLightSource(intersection, light);
//            if (!valid)
//                continue;
//        }
//        if (intersection.light == null)
//            return Color.BLACK;
//
//        Color intensity = intersection.light.getIntensity(intersection.point);
//
//        Double3 diffusive = calcDiffusive(intersection);
//        Double3 specular = calcSpecular(intersection);
//        color = color.add(intensity.scale(diffusive.add(specular)));
//
//        return color;
        Color color = intersection.geometry.getEmission();
        for (LightSource lightSource : scene.lights)
            if (setLightSource(intersection, lightSource))
                color = color.add(lightSource.getIntensity(intersection.point)
                        .scale(calcDiffusive(intersection).add(calcSpecular(intersection))));

        return color;
    }

    private static Double3 calcDiffusive(Intersection intersection) {
        double nl = Math.abs(intersection.nl);
        return intersection.material.kD.scale(nl);
    }

    private static Double3 calcSpecular(Intersection intersection) {
                Vector reflectedVector =intersection.normal.subtract(intersection.normal.scale(2 * intersection.nl));
            return intersection.material.kS.scale(Math.pow(Math.max(0, -intersection.lightDirection.dotProduct(reflectedVector)), intersection.material.nShininess));

        }

    }

