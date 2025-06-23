package primitives;

/**
 * The Material class represents the material properties of a geometry in the scene.
 * These properties determine how the geometry interacts with light, including
 * ambient, diffuse, and specular reflection components, as well as the shininess factor
 * that controls the sharpness of specular highlights.
 */
public class Material {

    /**
     * Ambient reflection coefficient (default is 1 for full ambient effect).
     */
    public Double3 kA = Double3.ONE;

    /**
     * Diffuse reflection coefficient (default is 0).
     */
    public Double3 kD = Double3.ZERO;

    /**
     * Specular reflection coefficient (default is 0).
     */
    public Double3 kS = Double3.ZERO;

    /**
     * Shininess factor for specular highlights (default is 0).
     */
    public int nSH = 0;
    public Double3 kT = Double3.ZERO;
    public Double3 kR = Double3.ZERO;

    /**
     * The number of rays to be generated for glossy or blurry effects.
     * This is used to determine how many rays will be traced around the base ray.
     */
    public int numOfRays = 1;

    /**
     * The radius of the glossy or blurry effect.
     * This is used to determine how far the jittered rays will be from the base ray.
     */
    public double beamRadius = 0;


    /**
     * Sets the ambient reflection coefficient using a Double3 value.
     *
     * @param kA the ambient reflection coefficient
     * @return the updated Material object (for method chaining)
     */
    public Material setkA(Double3 kA) {
        this.kA = kA;
        return this;
    }

    /**
     * Sets the ambient reflection coefficient using a scalar value.
     *
     * @param kA the ambient reflection coefficient (same value for all RGB channels)
     * @return the updated Material object (for method chaining)
     */
    public Material setkA(double kA) {
        this.kA = new Double3(kA);
        return this;
    }

    /**
     * Sets the diffuse reflection coefficient using a Double3 value.
     *
     * @param kD the diffuse reflection coefficient
     * @return the updated Material object (for method chaining)
     */
    public Material setKd(Double3 kD) {
        this.kD = kD;
        return this;
    }

    /**
     * Sets the diffuse reflection coefficient using a scalar value.
     *
     * @param kD the diffuse reflection coefficient (same value for all RGB channels)
     * @return the updated Material object (for method chaining)
     */
    public Material setKd(double kD) {
        this.kD = new Double3(kD);
        return this;
    }

    /**
     * Sets the specular reflection coefficient using a Double3 value.
     *
     * @param kS the specular reflection coefficient
     * @return the updated Material object (for method chaining)
     */
    public Material setKs(Double3 kS) {
        this.kS = kS;
        return this;
    }

    /**
     * Sets the specular reflection coefficient using a scalar value.
     *
     * @param kS the specular reflection coefficient (same value for all RGB channels)
     * @return the updated Material object (for method chaining)
     */
    public Material setKs(double kS) {
        this.kS = new Double3(kS);
        return this;
    }

    /**
     * Sets the shininess factor for the specular reflection.
     *
     * @param nShininess the shininess factor
     * @return the updated Material object (for method chaining)
     */
    public Material setShininess(int nShininess) {
        this.nSH = nShininess;
        return this;
    }

    public Material setkT(Double3 kT) {
        this.kT = kT;
        return this;
    }

    public Material setkT(double kT) {
        this.kT = new Double3(kT);
        return this;
    }

    public Material setkR(Double3 kR) {
        this.kR = kR;
        return this;
    }

    public Material setkR(double kR) {
        this.kR = new Double3(kR);
        return this;
    }

    /**
     * Set the number of rays to be generated for glossy or blurry effects.
     *
     * @param numOfRays the number of rays to be generated
     * @return the Material object itself for method chaining
     */
    public Material setNumOfRays(int numOfRays) {
        this.numOfRays = numOfRays;
        return this;
    }

    /**
     * Set the radius of the beam for glossy or blurry effect.
     *
     * @param beamRadius the radius of the beam
     * @return the Material object itself for method chaining
     */
    public Material setBeamRadius(double beamRadius) {
        this.beamRadius = beamRadius;
        return this;
    }
}
