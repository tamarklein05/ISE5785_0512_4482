//package renderer;
//
//import primitives.*;
//import scene.Scene;
//import lighting.*;
//import geometries.Intersectable.Intersection;
//
//import java.util.List;
//
//
/// **
// * The SimpleRayTracer class is a concrete implementation of the RayTracerBase
// * abstract class. This class is responsible for tracing rays in the scene and
// * calculating their color. The class implements the traceRay method, which
// * returns the color of the closest point of intersection with an object in the
// * scene. The class also implements the calcColor method, which calculates the
// * color at a given point in the scene.
// */
//public class SimpleRayTracer extends RayTracerBase {
//
//    private static final double DELTA = 0.1;
//    private static final int MAX_CALC_COLOR_LEVEL = 10;
//    private static final double MIN_CALC_COLOR_K = 0.001;
//    private static final Double3 INITIAL_K = Double3.ONE;
//
//    /**
//     * Constructs a RayTracerBasic object with the given scene
//     *
//     * @param scene the scene to be rendered
//     */
//    public SimpleRayTracer(Scene scene) {
//        super(scene);
//    }
//
//    @Override
//    public Color traceRay(Ray ray) {
//        Intersection closestPoint = findClosestIntersection(ray);
//        if (closestPoint == null) {
//            return scene.background;
//        }
//        return calcColor(closestPoint, ray);
//    }
//
//
//    private Ray constructReflectionRay(Intersection intersection) {
//        Vector v = intersection.v.normalize();             // Incoming ray direction
//        Vector n = intersection.normal.normalize();        // Surface normal at intersection
//
//        // Flip normal if needed to oppose the incoming direction
//        if (v.dotProduct(n) > 0) {
//            n = n.scale(-1);
//        }
//
//        // Compute reflection direction: R = V - 2*(V·N)*N
//        Vector r = v.subtract(n.scale(2 * v.dotProduct(n))).normalize();
//
//        // Offset origin to prevent self-intersection
//        Point origin = intersection.point.add(n.scale(DELTA));
//
//        return new Ray(origin, r);
//    }
//
//    private Ray constructRefractionRay(Intersection intersection) {
//        Vector v = intersection.v.normalize();             // Ray direction (through the surface)
//        Vector n = intersection.normal.normalize();        // Surface normal at intersection
//
//        // Flip normal if needed to oppose the ray direction
//        if (v.dotProduct(n) > 0) {
//            n = n.scale(-1);
//        }
//
//        // Offset origin in the *opposite* normal direction
//        Point origin = intersection.point.add(n.scale(-DELTA));
//
//        return new Ray(origin, v); // Continue in same direction (no Snell's law yet)
//    }
//
//    /**
//     * Calculate the global effect (reflection/refraction) of a ray.
//     *
//     * @param ray   The secondary ray (reflected or refracted)
//     * @param level The recursion depth
//     * @param k     The accumulated attenuation factor
//     * @param kx    The attenuation coefficient for this effect (reflection/refraction)
//     * @return The color contribution of the global effect
//     */
//    private Color calcGlobalEffect(Ray ray, int level, Double3 k, Double3 kx) {
//        // Multiply attenuation coefficients
//        Double3 kkx = k.product(kx);
//
//        // Termination condition: if the contribution is too low, stop
//        if (kkx.lowerThan(MIN_CALC_COLOR_K)) {
//            return Color.BLACK;
//        }
//
//        // Find the closest intersection along the ray using the shared method
//        Intersection closestIntersection = findClosestIntersection(ray);
//        if (closestIntersection == null) {
//            return Color.BLACK; // No intersection, no contribution
//        }
//
//        // Compute the color at the intersection point recursively
//        return calcColor(closestIntersection, level - 1, kkx).scale(kx);
//    }
//
//    /**
//     * Calculates the combined global lighting effects (reflection and refraction)
//     * for the given intersection point.
//     * <p>
//     * This method recursively computes the color contribution from reflected and
//     * refracted rays, considering the current recursion level and attenuation factor k.
//     *
//     * @param intersection The intersection point on the geometry for which to calculate the effect.
//     * @param level        The current recursion depth for global illumination calculations.
//     *                     When level reaches 0, recursion stops.
//     * @param k            The attenuation factor (usually a product of previous attenuation coefficients),
//     *                     controlling the contribution of subsequent bounces.
//     * @return The combined color from reflection and refraction at the given intersection.
//     */
//    private Color calcGlobalEffects(Intersection intersection, int level, Double3 k) {
//        if (level == 0 || k.lowerThan(MIN_CALC_COLOR_K)) {
//            return Color.BLACK; // Terminate recursion or negligible contribution
//        }
//
//        Material material = intersection.geometry.getMaterial();
//
//        // Construct reflection and refraction rays from the intersection point
//        Ray reflectedRay = constructReflectionRay(intersection);
//        Ray refractedRay = constructRefractionRay(intersection);
//
//        // Prepare intersection for reflection calculation by updating necessary state with reflection ray direction
//        preprocessIntersection(intersection, reflectedRay.getDirection());
//
//        // Calculate reflection color contribution recursively
//        Color reflectedColor = calcGlobalEffect(reflectedRay, level, k, material.kR);
//
//        // Prepare intersection for refraction calculation by updating necessary state with refraction ray direction
//        preprocessIntersection(intersection, refractedRay.getDirection());
//
//        // Calculate refraction (transparency) color contribution recursively
//        Color refractedColor = calcGlobalEffect(refractedRay, level, k, material.kT);
//
//        // Combine and return the total color contribution from reflection and refraction
//        return reflectedColor.add(refractedColor);
//    }
//
//
//    /**
//     * Finds the closest intersection point of a ray with the scene geometries.
//     *
//     * @param ray the ray to test intersections with
//     * @return the closest intersection, or null if no intersections found
//     */
//    private Intersection findClosestIntersection(Ray ray) {
//        List<Intersection> intersections = scene.geometries.calculateIntersections(ray);
//        if (intersections == null || intersections.isEmpty()) {
//            return null; // No intersections found
//        }
//
//        Intersection closest = null;
//        double minDistance = Double.POSITIVE_INFINITY;
//
//        Point rayOrigin = ray.getHead();
//
//        for (Intersection intersection : intersections) {
//            double distance = intersection.point.distance(rayOrigin);
//            if (distance < minDistance) {
//                minDistance = distance;
//                closest = intersection;
//            }
//        }
//
//        return closest;
//    }
//
//
//    /**
//     * Calculates the color at a given GeoPoint in the scene, including local lighting effects.
//     *
//     * @param intersection the point on the geometry to calculate color for
//     * @param ray          the ray that hit the geometry at the given point
//     * @return the color resulting from lighting effects at the intersection point,
//     * or black if the surface normal is perpendicular to the view direction
//     */
//    private Color calcColor(Intersection intersection, Ray ray) {
//
//        // If the normal is perpendicular to the view vector, return black (no light)
//        if (!preprocessIntersection(intersection, ray.getDirection())) {
//            return Color.BLACK;
//        }
//        // Return local lighting effects only (without emission or ambient)
//        return scene.ambientLight.getIntensity().scale(intersection.geometry.getMaterial().kA)
//                .add(calcColor(intersection, MAX_CALC_COLOR_LEVEL, INITIAL_K));
//    }
//
//    private Color calcColor(Intersection intersection, int level, Double3 k) {
//        Color color = intersection.geometry.getEmission();
//
//        for (LightSource lightSource : scene.lights) {
//            if (setLightSource(intersection, lightSource) && unshaded(intersection)) {
//                Color iL = lightSource.getIntensity(intersection.point);
//                color = color.add(iL.scale(calcDiffusive(intersection).add(calcSpecular(intersection))));
//            }
//        }
//
//        Color globalEffects = calcGlobalEffects(intersection, level, k);
//        return color.add(globalEffects);
//    }
//
//    /**
//     * Preprocesses the intersection by calculating the normal vector and the
//     * scalar product of the ray direction and normal vectors.
//     *
//     * @param intersection the intersection point
//     * @param vector       the ray direction vector
//     * @return true if the intersection is valid, false otherwise
//     */
//    public boolean preprocessIntersection(Intersection intersection, Vector vector) {
//        if (vector == null) return false;  // Prevent null vector
//        intersection.v = vector;
//        intersection.normal = intersection.geometry.getNormal(intersection.point);
//        if (intersection.normal == null) return false;
//        intersection.vNormal = intersection.v.dotProduct(intersection.normal);
//        return !Util.isZero(intersection.vNormal);
//    }
//
//    /**
//     * Sets the light source for the intersection and calculates the light vector
//     * and the scalar product of the light vector and normal vectors.
//     *
//     * @param intersection the intersection point
//     * @param light        the light source
//     * @return true if the light source is valid, false otherwise
//     */
//    public boolean setLightSource(Intersection intersection, LightSource light) {
//        intersection.light = light;
//        intersection.l = light.getL(intersection.point);
//        if (intersection.l == null) return false;
//        if (intersection.normal == null) {
//            intersection.normal = intersection.geometry.getNormal(intersection.point);
//            if (intersection.normal == null) return false;
//        }
//        intersection.lNormal = Util.alignZero(intersection.l.dotProduct(intersection.normal));
//        return intersection.vNormal * intersection.lNormal >= 0;
//    }
//
//
//    /**
//     * Calculates the local effects of color at a point in the scene
//     *
//     * @param intersection the geometry point to calculate color for
//     * @return the color at the given point, accounting for local effects
//     */
//    Color calcLocalEffects(Intersection intersection) {
//
//        Color color = intersection.geometry.getEmission();
//        for (LightSource lightSource : scene.lights) {
//            if (setLightSource(intersection, lightSource)) {
//                if (!setLightSource(intersection, lightSource) || !unshaded(intersection))
//                    continue;
//                Color iL = lightSource.getIntensity(intersection.point);
//                color = color.add(iL.scale(calcDiffusive(intersection).add(calcSpecular(intersection))));
//            }
//        }
//        return color;
//    }
//
//    /**
//     * Calculates the specular color at a point on a geometry
//     *
//     * @param intersection the intersection
//     * @return the specular color at the given point
//     */
//    private static Double3 calcSpecular(Intersection intersection) {
//        Vector reflectedVector = intersection.l.subtract(intersection.normal.scale(2 * intersection.lNormal));
//        return intersection.material.kS.scale(Math.pow(Math.max(0, -intersection.v.dotProduct(reflectedVector)), intersection.material.nSH));
//
//    }
//
//    /**
//     * Calculates the diffusive color at a point on a geometry
//     *
//     * @param intersection the intersection
//     * @return the diffusive color at the given point
//     */
//    private static Double3 calcDiffusive(Intersection intersection) {
//        return intersection.material.kD.scale(Math.abs(intersection.lNormal));
//    }
//
//    /**
//     * Determines if a given intersection point is unshaded (i.e., not in shadow).
//     * It shoots a shadow ray toward the light source and checks if any geometry
//     * blocks the light before it reaches the intersection point.
//     *
//     * @param intersection the intersection point to test for shading
//     * @return true if the intersection point is not in shadow (fully lit), false if blocked
//     */
//    private boolean unshaded(Intersection intersection) {
//        // Compute the direction from the point to the light source (opposite of light direction)
//        Vector lightDirection = intersection.l.scale(-1);
//
//        // Shift the point slightly along the normal to avoid self-shadowing
//        Vector delta = intersection.normal.scale(intersection.lNormal < 0 ? DELTA : -DELTA);
//        Point point = intersection.point.add(delta);
//
//        // Create a shadow ray from the shifted point in the direction of the light
//        Ray lightRay = new Ray(point, lightDirection);
//
//        // Find the closest intersection along the shadow ray
//        Intersection shadowIntersection = findClosestIntersection(lightRay);
//
//        // If there is no intersection, the point is fully lit
//        if (shadowIntersection == null) {
//            return true;
//        }
//
//        // Compute distance from the point to the light source
//        double lightDistance = intersection.light.getDistance(point);
//
//        // Compute distance from the point to the blocking geometry
//        double shadowDistance = shadowIntersection.point.distance(point);
//
//        // If the object is farther than the light or transparent enough, it does not cast a shadow
//        return shadowDistance >= lightDistance ||
//                !shadowIntersection.geometry.getMaterial().kT.lowerThan(MIN_CALC_COLOR_K);
//    }
//}

package renderer;

import primitives.*;
import scene.Scene;
import lighting.*;
import geometries.Intersectable.Intersection;

import java.util.List;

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

    // Constant for ray origin offset for shadows
    private static final int MAX_CALC_COLOR_LEVEL = 10;
    private static final double MIN_CALC_COLOR_K = 0.001;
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
        Intersection closestIntersection = findClosestIntersection(ray);
        return closestIntersection == null ? scene.background : calcColor(closestIntersection, ray);
    }

    /**
     * Recursively calculates color with global and local effects.
     *
     * @param intersection The intersection point.
     * @param level The recursion level.
     * @param k The accumulated attenuation factor.
     * @return The final computed color.
     */
    private Color calcColor(Intersection intersection, int level, Double3 k) {
        Color localColor = calcLocalEffects(intersection, k);
        Color globalColor = (level == 1) ? Color.BLACK : calcGlobalEffects(intersection, level, k);
        return scene.ambientLight.getIntensity().scale(intersection.geometry.getMaterial().kA).add(localColor).add(globalColor);
    }

    /**
     * Calculates the color at a given GeoPoint in the scene, including local lighting effects.
     * @param intersection the point on the geometry to calculate color for
     * @param ray the ray that hit the geometry at the given point
     * @return the color resulting from lighting effects at the intersection point,
     *         or black if the surface normal is perpendicular to the view direction
     */
    private Color calcColor(Intersection intersection, Ray ray) {
        if (!preprocessIntersection(intersection, ray.getDirection())) return Color.BLACK;
        return calcColor(intersection, MAX_CALC_COLOR_LEVEL, INITIAL_K);
    }

    /**
     * Preprocesses the intersection by calculating the normal vector and the
     * scalar product of the ray direction and normal vectors.
     *
     * @param intersection the intersection point
     * @param vector the ray direction vector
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
     * @param light the light source
     * @return true if the light source is valid, false otherwise
     */
    public boolean setLightSource(Intersection intersection, LightSource light) {
        intersection.light = light;
        intersection.l = light.getL(intersection.point);
        intersection.lNormal = Util.alignZero(intersection.l.dotProduct(intersection.normal));
        return intersection.vNormal * intersection.lNormal >= 0;
    }

    /**
     * Calculates the local lighting effects (diffuse and specular) at a given intersection.
     *
     * @param intersection The intersection point.
     * @param k The attenuation factor for transparency.
     * @return The color at the intersection due to local effects.
     */
    Color calcLocalEffects(Intersection intersection, Double3 k) {
        Color color = intersection.geometry.getEmission();

        for (LightSource lightSource : scene.lights) {
            if (!setLightSource(intersection, lightSource)) continue;

            Double3 ktr = transparency(intersection);
            if (!ktr.product(k).lowerThan(MIN_CALC_COLOR_K)) {
                Color iL = lightSource.getIntensity(intersection.point).scale(ktr);
                color = color
                        .add(iL.scale(calcDiffusive(intersection)
                                .add(calcSpecular(intersection))));
            }
        }
        return color;
    }

    /**
     * Calculates the specular color at a point on a geometry
     * @param intersection the intersection
     * @return the specular color at the given point
     */
    private static Double3 calcSpecular(Intersection intersection) {
        Vector reflectedVector = intersection.l.subtract(intersection.normal.scale(2 * intersection.lNormal));
        return intersection.material.kS.scale(Math.pow(Math.max(0, -intersection.v.dotProduct(reflectedVector)), intersection.material.nSH));

    }

    /**
     * Calculates the diffusive color at a point on a geometry
     * @param intersection the intersection
     * @return the diffusive color at the given point
     */
    private static Double3 calcDiffusive(Intersection intersection) {
        return intersection.material.kD.scale(Math.abs(intersection.lNormal));
    }

    /**
     * Determines whether the intersection point is unshaded from its light source.
     * @param intersection The intersection point.
     * @return {@code true} if the point is unshaded (fully visible); {@code false} otherwise.
     */
    @SuppressWarnings("unused")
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
     * Calculates global effect of a ray recursively.
     * @param ray The ray to follow.
     * @param kx The attenuation factor for this effect.
     * @param level The recursion level.
     * @param k The accumulated attenuation factor.
     * @return The color contribution from the global effect.
     */
    private Color calcGlobalEffect(Ray ray, Double3 kx, int level, Double3 k) {
        Double3 kkx = kx.product(k);
        if (kkx.lowerThan(MIN_CALC_COLOR_K)) return Color.BLACK;

        Intersection closestIntersection = findClosestIntersection(ray);
        if (closestIntersection == null) return scene.background.scale(kx);

        return preprocessIntersection(closestIntersection, ray.getDirection())
                ? calcColor(closestIntersection, level - 1, kkx).scale(kx)
                : Color.BLACK;
    }

    /**
     * Calculates the combined global effects (reflection and refraction).
     *
     * @param intersection The intersection point.
     * @param level The recursion level.
     * @param k The attenuation factor.
     * @return The color contribution from global effects.
     */
    private Color calcGlobalEffects(Intersection intersection, int level, Double3 k) {
        Material material = intersection.geometry.getMaterial();
        return calcGlobalEffect(constructReflectedRay(intersection), material.kR, level, k)
                .add(calcGlobalEffect(constructTransparentRay(intersection), material.kT, level, k));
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
     * Constructs the reflected ray at the intersection.
     *
     * @param intersection The intersection point.
     * @return The reflected ray.
     */
    private Ray constructReflectedRay(Intersection intersection) {
        Vector r = intersection.v.subtract(intersection.normal.scale(2 * intersection.vNormal));
        return new Ray(intersection.point, r, intersection.normal);
    }

    /**
     * Constructs the refracted (transparency) ray at the intersection.
     *
     * @param intersection The intersection point.
     * @return The refracted ray.
     */
    private Ray constructTransparentRay(Intersection intersection) {
        return new Ray(intersection.point, intersection.v, intersection.normal);
    }


    /**
     * Calculates the transparency factor (ktr) by casting a shadow ray and accumulating kT values.
     *
     * @param intersection The intersection point.
     * @return The total transparency factor (ktr).
     */
    private Double3 transparency(Intersection intersection) {
        Vector lightDirection = intersection.l.scale(-1);
        Ray shadowRay = new Ray(intersection.point, lightDirection, intersection.normal);

        var intersections = scene.geometries.calculateIntersections(shadowRay);
        if (intersections == null) return Double3.ONE;

        Double3 ktr = Double3.ONE;
        double lightDistance = intersection.light.getDistance(intersection.point);
        for (Intersection shadowIntersection : intersections) {
            double distanceToObstacle = shadowIntersection.point.distance(intersection.point);
            if (alignZero(distanceToObstacle - lightDistance) <= 0) {
                Double3 kT = shadowIntersection.geometry.getMaterial().kT;
                ktr = ktr.product(kT);
                if (ktr.lowerThan(MIN_CALC_COLOR_K)) return Double3.ZERO;
            }
        }
        return ktr;
    }
}
