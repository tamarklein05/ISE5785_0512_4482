package renderer;

import scene.Scene;
import primitives.Color;
import primitives.Ray;


public class SimpleRayTracer extends RayTracerBase {

    public SimpleRayTracer(Scene scene) {
        super(scene);
    }

    @Override
    public Color traceRay(Ray ray) {
        throw new UnsupportedOperationException();
    }
}
