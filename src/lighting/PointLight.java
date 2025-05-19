package lighting;

import primitives.Color;
import primitives.Point;

public class PointLight  extends Light implements LightSource{
    protected PointLight(Color intensity) {
        super(intensity);
    }
    protected Point position;
    private double kC = 1d;
    private double kL = 0d;
    private double kQ = 0d;

    /**
     * get intensity of the light at a specific point
     * @param kC attenuation factor
     * @return intensity of the light at a specific point
     */
    public PointLight setKc(double kC) {
        this.kC = kC;
        return this;
    }

    /**
     * get intensity of the light at a specific point
     * @param kL attenuation factor
     * @return intensity of the light at a specific point
     */
    public PointLight setKl(double kL) {
        this.kL = kL;
        return this;
    }

    /**
     * get intensity of the light at a specific point
     * @param kQ attenuation factor
     * @return intensity of the light at a specific point
     */
    public PointLight setKq(double kQ) {
        this.kQ = kQ;
        return this;
    }

    /**
     * get intensity of the light at a specific point
     * @param color color of the light
     * @param position position of the light source
     */
    public PointLight(Color color, Point position) {
        super(color);
        this.position = position;
    }




}