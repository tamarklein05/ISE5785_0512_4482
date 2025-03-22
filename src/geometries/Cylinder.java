package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Util;
import primitives.Vector;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import static primitives.Util.alignZero;

public class Cylinder extends Tube {
    private final double height;

    public Cylinder(Ray axis, double height,double radius) {
        super(axis,radius);
        this.height = height;
    }

    @Override
    public Vector getNormal(Point point) {
        return null;
    }
}
