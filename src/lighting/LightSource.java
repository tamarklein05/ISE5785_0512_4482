package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Represents a light source that can provide intensity and direction
 * at a given point in the 3D scene.
 */
public interface LightSource {

    /**
     * Returns the intensity (color) of the light at the specified point.
     *
     * @param p the point in the scene for which the light intensity is requested
     * @return the color representing the light's intensity at the point
     */
    Color getIntensity(Point p);

    /**
     * Returns the direction vector from the light source to the specified point.
     *
     * @param p the point in the scene
     * @return a normalized vector pointing from the light source to the point
     */
    Vector getL(Point p);

    double getDistance(Point point);

}