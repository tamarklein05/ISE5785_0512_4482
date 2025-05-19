package primitives;

public class Material {

    public Double3 kA = Double3.ONE;

    public Material setkA(Double3 kA) {
        this.kA = kA;
        return this;
    }
    public Material setkA(double kA) {
        this.kA = new Double3(kA);
        return this;
    }
}
