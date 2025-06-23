package renderer;

import geometries.Sphere;
import geometries.Triangle;
import lighting.AmbientLight;
import lighting.SpotLight;
import org.junit.jupiter.api.Test;
import primitives.*;
import scene.Scene;

import static java.awt.Color.BLUE;
import static java.awt.Color.RED;

/**
 * Tests for reflection and transparency functionality, test for partial
 * shadows
 * (with transparency)
 * @author Dan Zilberstein
 */
class ReflectionRefractionTests {
    /** Default constructor to satisfy JavaDoc generator */
    ReflectionRefractionTests() { /* to satisfy JavaDoc generator */ }

    /** Scene for the tests */
    private final Scene          scene         = new Scene("Test scene");
    /** Camera builder for the tests with triangles */
    private final Camera.Builder cameraBuilder = Camera.getBuilder()     //
            .setRayTracer(scene, RayTracerType.SIMPLE);

    /** Produce a picture of a sphere lighted by a spot light */
    @Test
    void twoSpheres() {
        scene.geometries.add( //
                new Sphere(new Point(0, 0, -50), 50d).setEmission(new Color(BLUE)) //
                        .setMaterial(new Material().setKd(0.4).setKs(0.3).setShininess(100).setkT(0.3)), //
                new Sphere(new Point(0, 0, -50), 25d).setEmission(new Color(RED)) //
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setShininess(100))); //
        scene.lights.add( //
                new SpotLight(new Color(1000, 600, 0), new Point(-100, -100, 500), new Vector(-1, -1, -2)) //
                        .setkL(0.0004).setkQ(0.0000006));

        cameraBuilder
                .setLocation(new Point(0, 0, 1000)) //
                .setDirection(Point.ZERO, Vector.AXIS_Y) //
                .setVpDistance(1000).setVpSize(150, 150) //
                .setResolution(500, 500) //
                .build() //
                .renderImage() //
                .writeToImage("refractionTwoSpheres");
    }

    /** Produce a picture of a sphere lighted by a spot light */
    @Test
    void twoSpheresOnMirrors() {
        scene.geometries.add( //
                new Sphere(new Point(-950, -900, -1000), 400d).setEmission(new Color(0, 50, 100)) //
                        .setMaterial(new Material().setKd(0.25).setKs(0.25).setShininess(20) //
                                .setkT(new Double3(0.5, 0, 0))), //
                new Sphere(new Point(-950, -900, -1000), 200d).setEmission(new Color(100, 50, 20)) //
                        .setMaterial(new Material().setKd(0.25).setKs(0.25).setShininess(20)), //
                new Triangle(new Point(1500, -1500, -1500), new Point(-1500, 1500, -1500), //
                        new Point(670, 670, 3000)) //
                        .setEmission(new Color(20, 20, 20)) //
                        .setMaterial(new Material().setkR(1)), //
                new Triangle(new Point(1500, -1500, -1500), new Point(-1500, 1500, -1500), //
                        new Point(-1500, -1500, -2000)) //
                        .setEmission(new Color(20, 20, 20)) //
                        .setMaterial(new Material().setkR(new Double3(0.5, 0, 0.4))));
        scene.setAmbientLight(new AmbientLight(new Color(26, 26, 26)));
        scene.lights.add(new SpotLight(new Color(1020, 400, 400), new Point(-750, -750, -150), new Vector(-1, -1, -4)) //
                .setkL(0.00001).setkQ(0.000005));

        cameraBuilder
                .setLocation(new Point(0, 0, 10000)) //
                .setDirection(Point.ZERO, Vector.AXIS_Y) //
                .setVpDistance(10000).setVpSize(2500, 2500) //
                .setResolution(500, 500) //
                .build() //
                .renderImage() //
                .writeToImage("reflectionTwoSpheresMirrored");
    }

    /**
     * Produce a picture of a two triangles lighted by a spot light with a
     * partially
     * transparent Sphere producing partial shadow
     */
    @Test
    void trianglesTransparentSphere() {
        scene.geometries.add(
                new Triangle(new Point(-150, -150, -115), new Point(150, -150, -135),
                        new Point(75, 75, -150))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setShininess(60)),
                new Triangle(new Point(-150, -150, -115), new Point(-70, 70, -140), new Point(75, 75, -150))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setShininess(60)),
                new Sphere(new Point(60, 50, -50), 30d).setEmission(new Color(BLUE))
                        .setMaterial(new Material().setKd(0.2).setKs(0.2).setShininess(30).setkT(0.6)));
        scene.setAmbientLight(new AmbientLight(new Color(38, 38, 38)));
        scene.lights.add(
                new SpotLight(new Color(700, 400, 400), new Point(60, 50, 0), new Vector(0, 0, -1))
                        .setkL(4E-5).setkQ(2E-7));

        cameraBuilder
                .setLocation(new Point(0, 0, 1000)) //
                .setDirection(Point.ZERO, Vector.AXIS_Y) //
                .setVpDistance(1000).setVpSize(200, 200) //
                .setResolution(600, 600) //
                .build() //
                .renderImage() //
                .writeToImage("refractionShadow");
    }
    @Test
    void complexTransparentReflectiveScene_withTransparentBigSphere() {
        // Set ambient light for general soft illumination
        scene.setAmbientLight(new AmbientLight(new Color(30, 30, 30)));

        // Floor with slight reflection
        scene.geometries.add(
                new Triangle(new Point(-300, -300, -300), new Point(300, -300, -300), new Point(300, 300, -300))
                        .setEmission(new Color(20, 20, 20))
                        .setMaterial(new Material().setKd(0.6).setKs(0.4).setShininess(100).setkR(0.3)),
                new Triangle(new Point(-300, -300, -300), new Point(300, 300, -300), new Point(-300, 300, -300))
                        .setEmission(new Color(20, 20, 20))
                        .setMaterial(new Material().setKd(0.6).setKs(0.4).setShininess(100).setkR(0.3))
        );

        // Back wall with low emission for subtle background tone
        scene.geometries.add(
                new Triangle(new Point(-300, -300, -600), new Point(300, -300, -600), new Point(300, 300, -600))
                        .setEmission(new Color(20, 10, 30))
                        .setMaterial(new Material().setKd(0.3).setKs(0.2).setShininess(50)),
                new Triangle(new Point(-300, -300, -600), new Point(300, 300, -600), new Point(-300, 300, -600))
                        .setEmission(new Color(20, 10, 30))
                        .setMaterial(new Material().setKd(0.3).setKs(0.2).setShininess(50))
        );

        // 🔵 Large transparent blue sphere (like thick glass)
        scene.geometries.add(
                new Sphere(new Point(-50, 0, -200), 50)
                        .setEmission(new Color(0, 0, 255))
                        .setMaterial(new Material()
                                .setKd(0.2).setKs(0.8).setShininess(300)
                                .setkT(0.95).setkR(0.1)) // Almost fully transparent + slight reflection
        );

        // 🔴 Small opaque sphere behind
        scene.geometries.add(
                new Sphere(new Point(70, -30, -150), 30)
                        .setEmission(new Color(80, 10, 10))
                        .setMaterial(new Material().setKd(0.4).setKs(0.6).setShininess(150))
        );

        // Transparent glass-like surface above
        scene.geometries.add(
                new Triangle(new Point(-100, 100, -100), new Point(100, 100, -100), new Point(100, -100, -100))
                        .setEmission(Color.BLACK)
                        .setMaterial(new Material().setKd(0.1).setKs(0.9).setShininess(200).setkT(0.95)),
                new Triangle(new Point(-100, 100, -100), new Point(100, -100, -100), new Point(-100, -100, -100))
                        .setEmission(Color.BLACK)
                        .setMaterial(new Material().setKd(0.1).setKs(0.9).setShininess(200).setkT(0.95))
        );

        // Warm spot light from above
//        scene.lights.add(
//                new SpotLight(new Color(1000, 700, 500), new Point(0, 100, 200), new Vector(0, -1, -2))
//                        .setkL(0.0001).setkQ(0.00001)
//        );

        // Camera configuration
        cameraBuilder
                .setLocation(new Point(0, 0, 1000))
                .setDirection(new Point(0, 0, -100), new Vector(0, 1, 0)) // Looking slightly downward
                .setVpDistance(1000)
                .setVpSize(300, 300)
                .setResolution(800, 800)
                .build()
                .renderImage()
                .writeToImage("complexScene_withTransparentSphere");
    }


}
