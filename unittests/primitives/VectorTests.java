package primitives;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static primitives.Util.isZero;

/**
 * Unit tests for the primitives.Vector class.
 */
class VectorTests {

    /**
     * Test method for {@link primitives.Vector#Vector(double, double, double)}.
     */
    @Test
    void testConstructor() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Valid vector creation using three coordinates.
        assertDoesNotThrow(() -> new Vector(4, 5, 6), "Vector constructor failed with three valid coordinates.");

        // TC02: Valid vector creation using a Double3 instance.
        assertDoesNotThrow(() -> new Vector(new Double3(2, 4, 6)), "Vector constructor failed with a valid Double3 parameter.");

        // =============== Boundary Values Tests ==================
        // TC03: Attempting to create a zero vector.
        assertThrows(IllegalArgumentException.class, () -> new Vector(0, 0, 0), "Zero vector should not be allowed");

        // TC04: Attempting to create a zero vector using a Double3 instance.
        assertThrows(IllegalArgumentException.class, () -> new Vector(new Double3(0, 0, 0)), "Zero vector should not be allowed");
    }

    /**
     * Test method for {@link primitives.Vector#lengthSquared()}.
     */
    @Test
    void testLengthSquared() {
        //============ Equivalence Partitions Tests ==============
        // TC01: Verify correct calculation of length squared
        assertEquals(77, new Vector(4, 5, 6).lengthSquared(), "Incorrect calculation of length squared");

        // =============== Boundary Values Tests ==================
        // TC02: Verify length squared for a vector with positive and negative components
        assertEquals(50, new Vector(-3, 4, -5).lengthSquared(), "Incorrect calculation of length squared");
    }

    /**
     * Test method for {@link primitives.Vector#length()}.
     */
    @Test
    void testLength() {
        //============ Equivalence Partitions Tests ==============
        // TC01: Verify correct calculation of vector length
        assertEquals(5, new Vector(3, 4, 0).length(), "Incorrect calculation of vector length");

        // =============== Boundary Values Tests ==================
        // TC02: Verify length for a vector with positive and negative components
        assertEquals(7, new Vector(-5, -4, 0).length(), "Incorrect calculation of vector length");
    }

    /**
     * Test method for {@link primitives.Vector#add(primitives.Vector)}.
     */
    @Test
    void testAdd() {
        Vector v1 = new Vector(3, -5, 2);
        Vector v2 = new Vector(-6, 7, 1);
        Vector v3 = new Vector(3, -2, -3);

        // ============ Equivalence Partitions Tests ==============
        // TC01: Adding vectors with a mix of positive and negative values
        assertEquals(new Vector(-3, 2, 3), v1.add(v2), "Incorrect result when adding two vectors");

        // =============== Boundary Values Tests ==================
        // TC02: Adding vectors that result in a zero vector
        assertThrows(IllegalArgumentException.class, () -> v1.add(v3), "Zero vector should not be constructed");
    }

    /**
     * Test method for {@link Vector#subtract(Point)}.
     */
    @Test
    void testSubtract() {
        Vector v1 = new Vector(3, 5, 7);
        Vector v2 = new Vector(1, 2, 3);
        Vector v3 = new Vector(2, 3, 4);
        // ============ Equivalence Partitions Tests ==============
        // TC01: Simple test
        assertEquals(v3, v1.subtract(v2), "Wrong result of subtract");

        // =============== Boundary Values Tests ==================
        // TC11: Subtracting a vector from itself creates the zero vector
        assertThrows(IllegalArgumentException.class, () -> v1.subtract(v1), "Subtracting a vector with itself should throw an exception");
    }
    /**
     * Test method for {@link primitives.Vector#scale(double)}.
     */
    @Test
    void testScale() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Scaling a vector by a positive factor
        assertEquals(new Vector(6, -4, 8), new Vector(3, -2, 4).scale(2), "The scaling of the vector by the factor is incorrect");

        // =============== Boundary Values Tests ==================
        // TC02: Scaling a vector by zero
        assertThrows(IllegalArgumentException.class, () -> new Vector(1, 1, 1).scale(0), "Scaling by zero should throw an exception");
    }

    /**
     * Test method for {@link primitives.Vector#dotProduct(Vector)}.
     */
    @Test
    void testDotProduct() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Correct dot product between two general vectors
        assertEquals(20, new Vector(4, -1, 2).dotProduct(new Vector(3, 1, 5)), "Dot product result is incorrect");

        // =============== Boundary Values Tests ==================
        // TC02: Dot product with a unit vector
        assertEquals(5, new Vector(5, 2, 1).dotProduct(new Vector(1, 0, 0)), "Dot product with unit vector in x-direction");
        // TC03: Dot product with a zero vector
        assertEquals(0, new Vector(4, -2, 6).dotProduct(new Vector(0, 0, 0)), "Dot product with zero vector should be zero");
    }

    /**
     * Test method for {@link primitives.Vector#crossProduct(Vector)}.
     */
    @Test
    void testCrossProduct() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: Correct cross product between two perpendicular vectors
        assertEquals(new Vector(-1, 2, 3), new Vector(2, 0, 0).crossProduct(new Vector(0, 3, 0)), "The cross product result is incorrect");

        // =============== Boundary Values Tests ==================
        Vector v1 = new Vector(2, 3, 4);
        Vector v2 = new Vector(5, 6, 7);
        Vector vr = v1.crossProduct(v2);

        // TC02: Vectors are parallel
        assertThrows(IllegalArgumentException.class, () -> new Vector(1, 1, 1).crossProduct(new Vector(2, 2, 2)), "Failed to detect parallel vectors");

        // TC03: Vectors are identical
        assertThrows(IllegalArgumentException.class, () -> new Vector(3, 4, 5).crossProduct(new Vector(3, 4, 5)), "Failed to detect identical vectors");

        // TC04: Cross product is orthogonal to both vectors
        assertTrue(isZero(vr.dotProduct(v1)) && isZero(vr.dotProduct(v2)), "Cross product should be orthogonal to its operands");

        // TC05: Vectors of the same length but not parallel
        assertEquals(new Vector(-3, 6, -3), new Vector(1, 1, 1).crossProduct(new Vector(2, 2, 3)), "Incorrect cross product result");
    }

    /**
     * Test method for {@link primitives.Vector#normalize()}.
     */
    @Test
    void testNormalize() {
        //============ Equivalence Partitions Tests ==============
        // TC01: Verify correct vector normalization
        assertEquals(1, new Vector(5, 12, 13).normalize().length(), "Incorrect length after normalization");

        // =============== Boundary Values Tests ==================
        // TC02: Attempting to normalize a zero vector should throw an exception
        Vector v1 = new Vector(2, 6, 9);
        assertThrows(IllegalArgumentException.class, () -> v1.normalize().crossProduct(v1), "Unexpected success when normalizing a zero vector");

        // TC03: A unit vector remains unchanged after normalization
        assertEquals(new Vector(0, 1, 0), new Vector(0, 1, 0).normalize(), "Normalization altered an already unit vector");

        // TC04: Normalized vector should be parallel to the original vector
        assertTrue(v1.normalize().dotProduct(v1) > 0, "Dot product test failed: Normalized vector is not in the same direction as the original");

    }
}