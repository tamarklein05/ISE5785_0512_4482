package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

public class DirectionalLight extends Light implements LightSource {
    private Vector direction;

    protected DirectionalLight(Color intensity) {
        super(intensity);
    }

    /**
     * get intensity of the light at a specific point
     *
     * @param color     color of the light
     * @param direction direction of the light
     */
    public DirectionalLight(Color color, Vector direction) {
        super(color);
        this.direction = direction.normalize();
    }


}
