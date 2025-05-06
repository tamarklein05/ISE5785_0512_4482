package renderer;

import scene.Scene;
import primitives.Color;
import primitives.Ray;

public abstract class RayTracerBase {

    protected final Scene scene;

    public RayTracerBase(Scene scene) {
        this.scene = scene;
    }

    abstract public Color traceRay(Ray ray);
}
