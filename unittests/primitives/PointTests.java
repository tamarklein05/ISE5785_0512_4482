package primitives;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the primitives.Point class.
 */
class PointTests {

    /**
     * Test method for {@link Point#add(primitives.Vector)}.
     */
    @Test
    void testAdd() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: A point is added to a vector.
        assertEquals(new Point(3, 6, 9), new Point(2, 4, 6).add(new Vector(1, 2, 3)), "The addition of a vector to a point does not function correctly.");
        // =============== Boundary Values Tests ==================
        // TC02: The zero vector is added to a point.
        assertEquals(Point.ZERO, new Point(2, 4, 6).add(new Vector(-2, -4, -6)), "The addition of a vector to a point does not function correctly.");
    }

    /**
     * Test method for {@link Point#subtract(primitives.Point)}.
     */
    @Test
    void testSubtract() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: A point is subtracted from a point.
        assertEquals(new Vector(1, 2, 3), new Point(3, 6, 9).subtract(new Point(2, 4, 6)), "The subtraction of a point from a point does not function correctly.");
        // =============== Boundary Values Tests ==================
        // TC02: The origin point is subtracted from a point.
        assertEquals(new Vector(-2, -4, -6), Point.ZERO.subtract(new Point(2, 4, 6)), "The subtraction of a point from the origin does not function correctly.");
    }

    /**
     * Test method for {@link Point#distance(primitives.Point)}.
     */
    @Test
    void testDistance() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Calculating the distance between two distinct points.
        assertEquals(5, new Point(0, 0, 0).distance(new Point(3, 4, 0)), "The distance calculation between two points does not function correctly.");
        // ============ Boundary Values Tests ==================
        // TC02: Calculating the distance between two other distinct points.
        assertEquals(0, new Point(1, 2, 3).distance(new Point(1, 2, 3)), "The distance calculation between two points does not function correctly.");
    }

    /**
     * Test method for {@link Point#distanceSquared(primitives.Point)}.
     */
    @Test
    void testDistanceSquared() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Calculating the squared distance between two distinct points.
        assertEquals(25, new Point(2, 3, 4).distanceSquared(new Point(6, 3, 1)),
                "The squared distance calculation between two points does not function correctly.");
        // ============ Boundary Values Tests ==================
        // TC02: Calculating the squared distance between two other distinct points.
        assertEquals(0, new Point(3, 4, 5).distanceSquared(new Point(3, 4, 5)),
                "The squared distance calculation between two points does not function correctly.");

    }
}