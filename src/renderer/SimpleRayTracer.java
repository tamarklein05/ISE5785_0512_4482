package renderer;

import primitives.*;
import scene.Scene;
import lighting.*;
import geometries.Intersectable.Intersection;

import java.util.List;

import static java.lang.Math.pow;
import static primitives.Util.alignZero;

/**
 * The SimpleRayTracer class is a concrete implementation of the RayTracerBase
 * abstract class. This class is responsible for tracing rays in the scene and
 * calculating their color. The class implements the traceRay method, which
 * returns the color of the closest point of intersection with an object in the
 * scene. The class also implements the calcColor method, which calculates the
 * color at a given point in the scene.
 */
public class SimpleRayTracer extends RayTracerBase {

    private static final int MAX_CALC_COLOR_LEVEL = 10;
    private static final double MIN_CALC_COLOR_K = 0.001;
    /**
     * The initial color calculation coefficient.
     * This is used to initialize the color calculation.
     */
    private static final Double3 INITIAL_K = Double3.ONE;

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
        var closestIntersection = findClosestIntersection(ray);
        return closestIntersection == null ? scene.background : calcColor(closestIntersection, ray);
    }

    /**
     * Recursively calculates color with global and local effects.
     *
     * @param intersection The intersection point.
     * @param level        The recursion level.
     * @param k            The accumulated attenuation factor.
     * @return The final computed color.
     */
    private Color calcColor(Intersection intersection, int level, Double3 k) {
        Color color = calcColorLocalEffects(intersection, k);
        return 1 == level
                ? color
                //  : MAX_CALC_COLOR_LEVEL - 1 > level
                //  ? color.add(calcGlobalEffects(intersection, level, k))
                : color.add(calcGlobalEffects(intersection, level, k));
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
        return preprocessIntersection(intersection, ray.getDirection())
                ? scene.ambientLight.getIntensity().scale(intersection.geometry.getMaterial().kA)
                .add(calcColor(intersection, MAX_CALC_COLOR_LEVEL, INITIAL_K))
                : Color.BLACK;
    }

    /**
     * Preprocesses the intersection by calculating the normal vector and the
     * scalar product of the ray direction and normal vectors.
     *
     * @param intersection the intersection point
     * @param v            the ray direction vector
     * @return true if the intersection is valid, false otherwise
     */
    public boolean preprocessIntersection(Intersection intersection, Vector v) {
        intersection.v = v;
        intersection.normal = intersection.geometry.getNormal(intersection.point);
        intersection.vNormal = alignZero(intersection.v.dotProduct(intersection.normal));
        return intersection.vNormal != 0;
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
        intersection.lNormal = alignZero(intersection.l.dotProduct(intersection.normal));
        return intersection.vNormal * intersection.lNormal >= 0;
    }

    /**
     * Calculates the local lighting effects (diffuse and specular) at a given intersection.
     *
     * @param intersection The intersection point.
     * @param k            The attenuation factor for transparency.
     * @return The color at the intersection due to local effects.
     */
    private Color calcColorLocalEffects(Intersection intersection, Double3 k) {
        Color color = intersection.geometry.getEmission();
        for (LightSource lightSource : scene.lights)
            if (setLightSource(intersection, lightSource)) {
                Double3 ktr = transparency(intersection, lightSource);
                if (!ktr.product(k).lowerThan(MIN_CALC_COLOR_K)) {
                    Color iL = lightSource.getIntensity(intersection.point).scale(ktr);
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
    private Double3 calcSpecular(Intersection intersection) {
        Vector r = intersection.l.subtract(intersection.normal.scale(2 * intersection.lNormal));
        double vr = alignZero(intersection.v.dotProduct(r));
        return vr >= 0 ? Double3.ZERO
                : intersection.material.kS.scale(pow(-vr, intersection.material.nSH));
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
     * Determines whether the intersection point is unshaded from its light source.
     *
     * @param intersection The intersection point.
     * @return {@code true} if the point is unshaded (fully visible); {@code false} otherwise.
     */
    private boolean unshaded(Intersection intersection) {
        Vector lightDirection = intersection.l.scale(-1);
        Ray shadowRay = new Ray(intersection.point, lightDirection, intersection.normal);

        var intersections = scene.geometries.calculateIntersections(shadowRay);
        if (intersections == null) return true;

        double lightDistance = intersection.light.getDistance(intersection.point);
        for (Intersection shadowIntersection : intersections) {
            double distanceToObstacle = shadowIntersection.point.distance(intersection.point);
            if (alignZero(distanceToObstacle - lightDistance) <= 0) {
                Double3 kT = shadowIntersection.geometry.getMaterial().kT;
                if (kT.lowerThan(MIN_CALC_COLOR_K)) return false;
            }
        }
        return true;
    }

    /**
     * Calculates the global effect of the ray at the intersection point.
     * This method handles both reflection and refraction effects based on the material properties.
     *
     * @param ray                  The ray that intersects the geometry.
     * @param level                The current recursion level.
     * @param k                    The color calculation coefficient.
     * @param kx                   The specific color calculation coefficient for the ray.
     * @param originalIntersection The original intersection point before any global effects.
     * @return The color at the intersection point considering global effects.
     */
    private Color calcGlobalEffect(Ray ray, int level, Double3 k, Double3 kx, Intersection originalIntersection) {
        Double3 kkx = k.product(kx);
        if (kkx.lowerThan(MIN_CALC_COLOR_K)) return Color.BLACK;

        double vn = ray.getDirection().dotProduct(originalIntersection.normal);
        var beam = ray.generateJitteredBeam(
                        originalIntersection.material.numOfRays,
                        originalIntersection.material.beamRadius).stream()
                .filter(r ->
                        alignZero(vn * r.getDirection().dotProduct(originalIntersection.normal)) > 0
                ).toList();
        if (beam.isEmpty()) return Color.BLACK;

        Color totalColor = Color.BLACK;
        for (Ray r : beam) {
            var intersection = findClosestIntersection(r);
            totalColor = totalColor.add(
                    intersection == null || !preprocessIntersection(intersection, ray.getDirection())
                            ? scene.background
                            : calcColor(intersection, level - 1, kkx));
        }
        return totalColor.reduce(beam.size()).scale(kx); // Average of the colors from the jittered rays
    }

    /**
     * Calculates the global effects at the intersection point.
     *
     * @param intersection The intersection point.
     * @param level        The current recursion level.
     * @param k            The color calculation coefficient.
     * @return The color at the intersection point considering global effects.
     */
    private Color calcGlobalEffects(Intersection intersection, int level, Double3 k) {
        return calcGlobalEffect(constructRefractedRay(intersection), level, k, intersection.material.kT, intersection)
                .add(calcGlobalEffect(constructReflectedRay(intersection), level, k, intersection.material.kR, intersection));
    }

    /**
     * Finds the closest intersection between the ray and scene geometries.
     *
     * @param ray The ray to test.
     * @return The closest intersection or {@code null} if none found.
     */
    private Intersection findClosestIntersection(Ray ray) {
        List<Intersection> intersections = scene.geometries.calculateIntersections(ray);
        return ray.findClosestIntersection(intersections);
    }

    /**
     * Constructs a reflected ray based on the intersection point.
     * r = v - 2 • (v • n) • n
     *
     * @param intersection The intersection point.
     * @return The reflected ray.
     */
    private Ray constructReflectedRay(Intersection intersection) {
        Vector r = intersection.v.subtract(intersection.normal.scale(2 * intersection.vNormal));
        return new Ray(intersection.point, r, intersection.normal);
    }

    /**
     * Constructs a refracted ray based on the intersection point.
     * assuming the refraction index is 1,
     * the refracted ray is simply the direction of the intersection's normal.
     *
     * @param intersection The intersection point.
     * @return The refracted ray.
     */
    private Ray constructRefractedRay(Intersection intersection) {
        return new Ray(intersection.point, intersection.v, intersection.normal);
    }


    /**
     * Calculates the transparency factor (ktr) by casting a shadow ray and accumulating kT values.
     *
     * @param intersection The intersection point.
     * @return The total transparency factor (ktr).
     */
    private Double3 transparency(Intersection intersection, LightSource light) {
        Vector pointToLight = light.getL(intersection.point).scale(-1);
        Ray shadowRay = new Ray(intersection.point, pointToLight, intersection.normal);
        var intersections = scene.geometries.calculateIntersections(shadowRay);
        Double3 ktr = Double3.ONE;
        if (intersections == null) return ktr; // No intersections found, the point is unshaded
        for (var i : intersections)
            if (alignZero(i.point.distance(intersection.point) - light.getDistance(intersection.point)) <= 0) {
                ktr = ktr.product(i.material.kT);
                if (ktr.lowerThan(MIN_CALC_COLOR_K)) return Double3.ZERO; // If the transparency is too low, return zero
            }
        return ktr; // Return the accumulated transparency coefficient

    }
}