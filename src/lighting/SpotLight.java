package lighting;

import primitives.Color;
import primitives.Vector;
import primitives.Point;

/**
 * Represents a spotlight in a 3D scene.
 * A spotlight is a type of point light that is focused in a specific direction,
 * forming a cone of light similar to a flashlight or stage spotlight.
 */
public class SpotLight extends PointLight {

    /**
     * The direction vector in which the spotlight is shining.
     */
    private final Vector direction;

    /**
     * Constructs a {@code SpotLight} with the specified intensity, position, and direction.
     * The direction vector is normalized upon construction.
     *
     * @param intensity the color/intensity of the light
     * @param position  the position of the light in space
     * @param direction the direction the spotlight is aimed at (will be normalized)
     */
    public SpotLight(Color intensity, Point position, Vector direction) {
        super(intensity, position);
        this.direction = direction.normalize();
    }

    /**
     * Sets the constant attenuation factor.
     *
     * @param kC the constant attenuation factor
     * @return the current {@code SpotLight} instance (for chaining)
     */
    @Override
    public SpotLight setkC(double kC) {
        super.setkC(kC);
        return this;
    }

    /**
     * Sets the linear attenuation factor.
     *
     * @param kL the linear attenuation factor
     * @return the current {@code SpotLight} instance (for chaining)
     */
    @Override
    public SpotLight setkL(double kL) {
        super.setkL(kL);
        return this;
    }

    /**
     * Sets the quadratic attenuation factor.
     *
     * @param kQ the quadratic attenuation factor
     * @return the current {@code SpotLight} instance (for chaining)
     */
    @Override
    public SpotLight setkQ(double kQ) {
        super.setkQ(kQ);
        return this;
    }
}