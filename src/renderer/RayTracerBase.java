package renderer;

import scene.Scene;
import primitives.Color;
import primitives.Ray;

/**
 * Abstract base class for ray tracing implementations.
 * This class defines the interface and shared structure for all ray tracers
 * that compute the color of rays in a 3D scene. Specific ray tracing logic
 * (e.g., simple ray tracing, global illumination, etc.) should be implemented
 * in subclasses.
 */
public abstract class RayTracerBase {

    /**
     * The scene to be rendered by the ray tracer.
     */
    protected final Scene scene;

    /**
     * Constructor that initializes the ray tracer with a specific scene.
     *
     * @param scene the 3D scene in which rays will be traced
     */
    public RayTracerBase(Scene scene) {
        this.scene = scene; // Store the scene for use in ray tracing calculations
    }

    /**
     * Abstract method for tracing a single ray and returning its resulting color.
     * Subclasses must provide a concrete implementation for how rays interact with the scene.
     *
     * @param ray the ray to be traced through the scene
     * @return the calculated {@link Color} resulting from tracing the ray
     */
    public abstract Color traceRay(Ray ray,double maxDistance);
}

