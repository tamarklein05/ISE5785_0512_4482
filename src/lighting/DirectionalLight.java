package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Represents a directional light source in a 3D scene.
 * A directional light has a constant direction and intensity,
 * and is treated as if it comes from a point at infinity (e.g., sunlight).
 */
public class DirectionalLight extends Light implements LightSource {
    final private Vector direction;

    /**
     * Constructs a new {@code DirectionalLight} with the specified color and direction.
     * The direction vector is normalized upon construction.
     *
     * @param color     the color (intensity) of the light
     * @param direction the direction the light is shining from (will be normalized)
     */
    public DirectionalLight(Color color, Vector direction) {
        super(color);
        this.direction = direction.normalize();
    }

    @Override
    public Vector getL(Point point) {
        return direction;
    }

    @Override
    public Color getIntensity(Point point) {
        return getIntensity();
    }

    @Override
    public double getDistance(Point point) {
        return Double.POSITIVE_INFINITY;
    }
}
