package geometries;

import primitives.Ray;
import primitives.Point;
import primitives.Vector;

import java.util.LinkedList;
import java.util.List;

import static primitives.Util.alignZero;


public class Tube {
    protected final Ray axis;

    public Tube(Ray axis,double radius) {
        super(radius);
        this.axis = axis;
    }

    public Vector getNormal(Point point) {
        return null;
    }
}
