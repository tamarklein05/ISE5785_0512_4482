package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Represents a point light source in a 3D scene.
 * A point light emits light equally in all directions from a specific position in space,
 * and its intensity decreases with distance based on attenuation factors.
 */
public class PointLight extends Light implements LightSource {

    /**
     * The position of the light in the scene.
     */
    final protected Point position;

    /**
     * Constant attenuation factor.
     */
    private double kC = 1d;

    /**
     * Linear attenuation factor.
     */
    private double kL = 0d;

    /**
     * Quadratic attenuation factor.
     */
    private double kQ = 0d;

    /**
     * Constructs a {@code PointLight} with a given intensity and position.
     *
     * @param intensity the color/intensity of the light
     * @param position  the position of the light in space
     */
    public PointLight(Color intensity, Point position) {
        super(intensity);
        this.position = position;
    }

    /**
     * Sets the constant attenuation factor.
     *
     * @param kC the constant attenuation factor
     * @return the current {@code PointLight} instance (for chaining)
     */
    public PointLight setkC(double kC) {
        this.kC = kC;
        return this;
    }

    /**
     * Sets the linear attenuation factor.
     *
     * @param kL the linear attenuation factor
     * @return the current {@code PointLight} instance (for chaining)
     */
    public PointLight setkL(double kL) {
        this.kL = kL;
        return this;
    }

    /**
     * Sets the quadratic attenuation factor.
     *
     * @param kQ the quadratic attenuation factor
     * @return the current {@code PointLight} instance (for chaining)
     */
    public PointLight setkQ(double kQ) {
        this.kQ = kQ;
        return this;
    }

    /**
     * Returns the light intensity (color) at a specific point,
     * adjusted by distance-based attenuation.
     *
     * @param point the point in the scene
     * @return the color representing the light's attenuated intensity at the point
     */
    @Override
    public Color getIntensity(Point point) {
        double d = position.distance(point);
        return super.getIntensity().scale(1d / (kC + kL * d + kQ * d * d));
    }

    /**
     * Returns the direction vector from the light to a given point.
     *
     * @param point the point in the scene
     * @return a normalized vector pointing from the light source to the point
     */
    @Override
    public Vector getL(Point point) {
        return point.subtract(position).normalize();
    }

    @Override
    public double getDistance(Point point) {
        return position.distance(point);
    }
}
