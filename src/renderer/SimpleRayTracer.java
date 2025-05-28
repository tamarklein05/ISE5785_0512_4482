//package renderer;
//
//import geometries.Intersectable.Intersection;
//import lighting.LightSource;
//import primitives.Color;
//import primitives.Ray;
//import primitives.Vector;
//import scene.Scene;
//import primitives.Double3;
//
//import java.util.List;
//
//import static primitives.Util.isZero;
//
/// **
// * A simple ray tracer implementation that calculates color at the closest intersection point
// * using only ambient lighting. This serves as a basic demonstration of ray tracing
// * without full lighting or shading models.
// */
//public class SimpleRayTracer extends RayTracerBase {
//
//    /**
//     * Constructs a SimpleRayTracer with a given scene.
//     *
//     * @param scene the 3D scene to trace rays in
//     */
//    public SimpleRayTracer(Scene scene) {
//        super(scene); // Call the base class constructor to set the scene
//    }
//
//    /**
//     * Traces a ray through the scene and returns the color of the closest intersection point.
//     * If there is no intersection, returns the background color of the scene.
//     *
//     * @param ray the ray to be traced
//     * @return the color at the intersection point, or background color if none
//     */
//    @Override
//    public Color traceRay(Ray ray) {
//        // Find all intersection points between the ray and the scene's geometries
//        List<Intersection> intersections = scene.geometries.calculateIntersections(ray);
//
//        // If there are no intersections, return the background color
//        if (intersections == null) {
//            return scene.background;
//        }
//
//        // Find the closest point to the ray origin among all intersections
//        Intersection closestPoint = ray.findClosestIntersection(intersections);
//
//        // Calculate the color at the closest intersection point
//        return calcColor(closestPoint, ray);
//    }
//
//    /**
//     * Calculates the color at a given point in the scene.
//     * In this simple implementation, only ambient light is considered.
//     *
//     * @param intersection the point at which to calculate the color
//     * @return the color from ambient lighting at that point
//     */
//    private Color calcColor(Intersection intersection, Ray ray) {
//        boolean valid = preprocessIntersection(intersection, ray.getDirection());
//        if (!valid) {
//            return Color.BLACK;
//        }
//        return scene.ambientLight.getIntensity().scale(intersection.geometry.getMaterial().kA)
//                .add(calcColorLocalEffects(intersection));
//    }
//
//    public boolean preprocessIntersection(Intersection intersection, Vector direction) {
//        intersection.rayDirection = direction;
//        intersection.normal = intersection.geometry.getNormal(intersection.point);
//        intersection.nv = direction.dotProduct(intersection.normal);
//        return !isZero(intersection.nv);
//    }
//
//    public boolean setLightSource(Intersection intersection, LightSource light) {
//        intersection.light = light;
//        intersection.lightDirection = light.getL(intersection.point);
//        intersection.nl = intersection.lightDirection.dotProduct(intersection.normal);
//        return !isZero(intersection.nl);
//    }
//
//    private Color calcColorLocalEffects(Intersection intersection) {
//        Color color = intersection.geometry.getEmission();
//        for (LightSource lightSource : scene.lights)
//            if (setLightSource(intersection, lightSource))
//                color = color.add(lightSource.getIntensity(intersection.point)
//                        .scale(calcDiffusive(intersection).add(calcSpecular(intersection))));
//
//        return color;
//    }
//
//    private Double3 calcDiffusive(Intersection intersection) {
//        double nl = Math.max(0, intersection.nl);
//        return intersection.material.kD.scale(nl);
//    }
//
//    private Double3 calcSpecular(Intersection intersection) {
//        Vector v = intersection.rayDirection.normalize().scale(-1);
//        Vector r = intersection.normal.scale(2 * intersection.nl).subtract(intersection.lightDirection);
//
//        double vr = Math.max(0, v.dotProduct(r.normalize()));
//        double factor = Math.pow(vr, intersection.material.nShininess);
//
//        return intersection.material.kS.scale(factor);
//    }
//}
package renderer;

import primitives.*;
import scene.Scene;
import lighting.*;
import geometries.Intersectable. Intersection;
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
     * @param ray      the ray that hit the geometry at the given point
     * @return the color resulting from lighting effects at the intersection point,
     *         or black if the surface normal is perpendicular to the view direction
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
    public boolean preprocessIntersection(Intersection intersection,Vector vector) {
        intersection.v=vector;
        intersection.normal=intersection.geometry.getNormal(intersection.point);
        intersection.vNormal=intersection.v.dotProduct(intersection.normal);
        return  !Util.isZero(intersection.vNormal);
    }

    /**
     * Sets the light source for the intersection and calculates the light vector
     * and the scalar product of the light vector and normal vectors.
     *
     * @param intersection the intersection point
     * @param light       the light source
     * @return true if the light source is valid, false otherwise
     */
    public boolean setLightSource(Intersection intersection, LightSource light) {
        intersection.light=light;
        intersection.l=light.getL(intersection.point);
        intersection.lNormal=Util.alignZero(intersection.l.dotProduct(intersection.normal));
        return intersection.vNormal*intersection.lNormal>=0;
    }
    /**
     * Calculates the local effects of color at a point in the scene
     * @param intersection  the geometry point to calculate color for
     * @return the color at the given point, accounting for local effects
     */
    private Color calcLocalEffects(Intersection intersection) {
        Color color = intersection.geometry.getEmission();
        for (LightSource lightSource : scene.lights)
            if (setLightSource(intersection, lightSource))
                color = color.add(lightSource.getIntensity(intersection.point)
                        .scale(calcDiffusive(intersection).add(calcSpecular(intersection))));

        return color;
    }

    /**
     * Calculates the specular color at a point on a geometry
     * @param intersection the intersection
     * @return the specular color at the given point
     */
    private static Double3 calcSpecular(Intersection intersection) {
        Vector reflectedVector =intersection.l.subtract(intersection.normal.scale(2 * intersection.lNormal));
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
}
