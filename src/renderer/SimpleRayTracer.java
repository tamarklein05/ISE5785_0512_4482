package renderer;

import primitives.*;
import scene.Scene;
import lighting.*;
import geometries.Intersectable.Intersection;

import java.util.List;


/**
 * The SimpleRayTracer class is a concrete implementation of the RayTracerBase
 * abstract class. This class is responsible for tracing rays in the scene and
 * calculating their color. The class implements the traceRay method, which
 * returns the color of the closest point of intersection with an object in the
 * scene. The class also implements the calcColor method, which calculates the
 * color at a given point in the scene.
 */
public class SimpleRayTracer extends RayTracerBase {

    private static final double DELTA = 0.1;

    /**
     * Constructs a RayTracerBasic object with the given scene
     *
     * @param scene the scene to be rendered
     */
    public SimpleRayTracer(Scene scene) {
        super(scene);
    }

    @Override
    public Color traceRay(Ray ray) {
        List<Intersection> intersections = scene.geometries.calculateIntersections(ray);
        if (intersections == null) {
            return scene.background;
        }
        Intersection closestPoint = ray.findClosestIntersection(intersections);
        return calcColor(closestPoint, ray);
    }


    /**
     * Calculates the color at a given GeoPoint in the scene, including local lighting effects.
     *
     * @param intersection the point on the geometry to calculate color for
     * @param ray          the ray that hit the geometry at the given point
     * @return the color resulting from lighting effects at the intersection point,
     * or black if the surface normal is perpendicular to the view direction
     */
    private Color calcColor(Intersection intersection, Ray ray) {

        // If the normal is perpendicular to the view vector, return black (no light)
        if (!preprocessIntersection(intersection, ray.getDirection())) {
            return Color.BLACK;
        }
        // Return local lighting effects only (without emission or ambient)
        return scene.ambientLight.getIntensity().scale(intersection.geometry.getMaterial().kA)
                .add(calcLocalEffects(intersection));
    }

    /**
     * Preprocesses the intersection by calculating the normal vector and the
     * scalar product of the ray direction and normal vectors.
     *
     * @param intersection the intersection point
     * @param vector       the ray direction vector
     * @return true if the intersection is valid, false otherwise
     */
    public boolean preprocessIntersection(Intersection intersection, Vector vector) {
        intersection.v = vector;
        intersection.normal = intersection.geometry.getNormal(intersection.point);
        intersection.vNormal = intersection.v.dotProduct(intersection.normal);
        return !Util.isZero(intersection.vNormal);
    }

    /**
     * Sets the light source for the intersection and calculates the light vector
     * and the scalar product of the light vector and normal vectors.
     *
     * @param intersection the intersection point
     * @param light        the light source
     * @return true if the light source is valid, false otherwise
     */
    public boolean setLightSource(Intersection intersection, LightSource light) {
        intersection.light = light;
        intersection.l = light.getL(intersection.point);
        intersection.lNormal = Util.alignZero(intersection.l.dotProduct(intersection.normal));
        return intersection.vNormal * intersection.lNormal >= 0;
    }

    /**
     * Calculates the local effects of color at a point in the scene
     *
     * @param intersection the geometry point to calculate color for
     * @return the color at the given point, accounting for local effects
     */
    Color calcLocalEffects(Intersection intersection) {

        Color color = intersection.geometry.getEmission();
        for (LightSource lightSource : scene.lights) {
            if (setLightSource(intersection, lightSource)) {
                if (!setLightSource(intersection, lightSource) || !unshaded(intersection))
                    continue;
                Color iL = lightSource.getIntensity(intersection.point);
                color = color.add(iL.scale(calcDiffusive(intersection).add(calcSpecular(intersection))));
            }
        }
        return color;
    }

    /**
     * Calculates the specular color at a point on a geometry
     *
     * @param intersection the intersection
     * @return the specular color at the given point
     */
    private static Double3 calcSpecular(Intersection intersection) {
        Vector reflectedVector = intersection.l.subtract(intersection.normal.scale(2 * intersection.lNormal));
        return intersection.material.kS.scale(Math.pow(Math.max(0, -intersection.v.dotProduct(reflectedVector)), intersection.material.nSH));

    }

    /**
     * Calculates the diffusive color at a point on a geometry
     *
     * @param intersection the intersection
     * @return the diffusive color at the given point
     */
    private static Double3 calcDiffusive(Intersection intersection) {
        return intersection.material.kD.scale(Math.abs(intersection.lNormal));
    }

    /**
     * Determines if a given intersection point is unshaded (i.e., not in shadow).
     * It shoots a shadow ray toward the light source and checks if any geometry
     * blocks the light before it reaches the intersection point.
     *
     * @param intersection the intersection point to test for shading
     * @return true if the intersection point is not in shadow (fully lit), false if blocked
     */
    private boolean unshaded(Intersection intersection) {
        // Compute the direction of the light ray (from point to light source)
        Vector lightDirection = intersection.l.scale(-1);

        // Shift the intersection point slightly along the normal to avoid self-shadowing
        // (use DELTA to prevent intersection with the same geometry due to floating-point errors)
        Vector delta = intersection.normal.scale(intersection.lNormal < 0 ? DELTA : -DELTA);
        Point point = intersection.point.add(delta);

        // Create a shadow ray from the shifted point in the light direction
        Ray lightRay = new Ray(point, lightDirection);

        // Find all intersections of the shadow ray with the scene geometries
        List<Intersection> intersections = scene.geometries.calculateIntersections(lightRay);

        // If there are no intersections along the shadow ray, the point is fully lit
        if (intersections == null) {
            return true;
        }

        // Calculate the distance from the intersection point to the light source
        double lightDistance = intersection.light.getDistance(point);

        // Check if any intersection is closer to the point than the light source itself
        for (Intersection shadowIntersection : intersections) {
            double shadowDistance = shadowIntersection.point.distance(point);

            // If an object blocks the light before it reaches the point, it is in shadow
            if (shadowDistance < lightDistance) {
                return false;
            }
        }

        // No blocking objects found; the point is unshaded
        return true;
    }


}
