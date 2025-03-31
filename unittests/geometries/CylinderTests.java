package geometries;

import org.junit.jupiter.api.Test;
import primitives.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for geometries.Cylinder class
 */
class CylinderTests {

    /**
     * Test method for {@link geometries.Cylinder#Cylinder(primitives.Ray, double, double)}.
     */
    @Test
    void testConstructor() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Verify successful Cylinder construction
        assertDoesNotThrow(() -> new Cylinder(new Ray(new Point(1, 1, 1), new Vector(0, 1, 0)), 2, 3), "Cylinder constructor threw an exception unexpectedly");
    }

    /**
     * Test method for {@link geometries.Cylinder#getNormal(primitives.Point)}.
     */
    @Test
    void testGetNormal() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Verify normal at the top outer surface of the cylinder
        Cylinder cylinder = new Cylinder(new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)), 1, 1);

        assertEquals(new Vector(0, 1, 0),
                cylinder.getNormal(new Point(0, 1, 0.5)),
                "Incorrect normal at the top outer surface");

        // TC02: Verify normal at the bottom outer surface of the cylinder
        assertEquals(new Vector(0, 0, -1),
                cylinder.getNormal(new Point(0, 0.5, 0)),
                "Incorrect normal at the bottom outer surface");

        // TC03: Verify normal at the side outer surface of the cylinder
        assertEquals(new Vector(0, 0, 1),
                cylinder.getNormal(new Point(0, 0.5, 1)),
                "Incorrect normal at the side outer surface");

        // =============== Boundary Values Tests ==================
        // TC04: Verify normal at the top edge of the cylinder
        assertEquals(new Vector(0, 0, 1),
                cylinder.getNormal(new Point(0, 1, 1)),
                "Incorrect normal at the top edge");

        // TC05: Verify normal at the bottom edge of the cylinder
        assertEquals(new Vector(0, 0, -1),
                cylinder.getNormal(new Point(0, 1, 0)),
                "Incorrect normal at the bottom edge");

        // TC06: Verify normal at the middle bottom outer surface of the cylinder
        assertEquals(new Vector(0, 0, -1),
                cylinder.getNormal(new Point(0, 0, 0)),
                "Incorrect normal at the middle bottom outer surface");

        // TC07: Verify normal at the middle top edge of the cylinder
        assertEquals(new Vector(0, 0, 1),
                cylinder.getNormal(new Point(0, 0, 1)),
                "Incorrect normal at the middle top edge");
    }
}