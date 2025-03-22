package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import primitives.Util;

import java.util.List;

import static primitives.Util.alignZero;

public class Sphere {
    private final Point center;

    public Sphere(Point center,double radius) {
        super(radius);
        this.center = center;
    }

    public Vector getNormal(Point point) {
        return null;
    }
}

