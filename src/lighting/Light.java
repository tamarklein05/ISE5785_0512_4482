package lighting;

import primitives.Color;

/**
 * Represents a basic light source with a certain intensity (color).
 * This class serves as a base for different types of light sources.
 */
public class Light {

    /**
     * The intensity (color) of the light.
     */
    final protected Color intensity;

    /**
     * Constructs a light with the specified intensity.
     *
     * @param intensity the intensity (color) of the light
     */
    protected Light(Color intensity) {
        this.intensity = intensity;
    }

    /**
     * Returns the intensity (color) of the light.
     *
     * @return the color representing the light's intensity
     */
    public Color getIntensity() {
        return intensity;
    }
}