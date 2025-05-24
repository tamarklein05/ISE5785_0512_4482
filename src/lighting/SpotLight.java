package lighting;

import primitives.Color;
import primitives.Vector;
import primitives.Point;


public class SpotLight extends PointLight {
    private final Vector direction;
    private Double narrowBeam = 1d;

    @Override
    public SpotLight setKc(double kC) {
        super.setKc(kC);
        return this;
    }

    @Override
    public SpotLight setKl(double kL) {
        super.setKl(kL);
        return this;
    }

    @Override
    public SpotLight setKq(double kQ) {
        super.setKq(kQ);
        return this;
    }

    public SpotLight setNarrowBeam(double narrowBeam) {
        this.narrowBeam = narrowBeam;
        return this;
    }

    public SpotLight(Color color, Point position,  Vector direction) {
        super(color, position);
        this.direction = direction.normalize().scale(-1);
    }

    @Override
    public Vector getL(Point point) {
        return direction;
    }

    @Override
    public Color getIntensity(Point point) {
        Color oldColor = super.getIntensity(point);
        if(narrowBeam != 1d)
            return oldColor.scale(Math.pow(Math.max(0d, direction.dotProduct(getL(point))),narrowBeam));
        return oldColor.scale(Math.max(0d, direction.dotProduct(getL(point))));
    }
}