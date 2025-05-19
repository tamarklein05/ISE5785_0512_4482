package lighting;

import primitives.Color;

/**
 * AmbientLight class represents the ambient light in the scene
 */
public class AmbientLight extends Light {
    /**
     * NONE is a constant for no ambient light
     */
    public final static AmbientLight NONE = new AmbientLight(Color.BLACK);

    /**
     * Constructor for AmbientLight
     *
     * @param ia the intensity of the ambient light
     */
    public AmbientLight(Color ia) {
        super(ia);
    }
}
