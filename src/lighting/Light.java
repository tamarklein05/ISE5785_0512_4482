package lighting;

import primitives.Color;

public class Light {

    final protected Color intensity;

    protected Light (Color intensity) {
        this.intensity = intensity;
    }

    public Color getIntensity() {
        return intensity;
    }
}
