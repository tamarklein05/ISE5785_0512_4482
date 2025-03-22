package geometries;

import primitives.Point;
//import primitives.Ray;
//import primitives.Util;
import primitives.Vector;

//import java.util.List;
//import static primitives.Util.alignZero;

public class Plane extends Geometry
{
    private final Point q;
    private final Vector normal;

    public Plane(Point p1, Point p2, Point p3)
    {
        this.q = p1;
        this.normal = p2.subtract(p1)
                .crossProduct(p3.subtract(p1))
                .normalize();
    }

    public Plane(Point point, Vector normal)
    {
        this.q = point;
        this.normal = normal.normalize();
    }

    public Vector getNormal()
    {
        return normal;
    }

    @Override
    public Vector getNormal(Point point)
    {
        return normal;
    }
}
