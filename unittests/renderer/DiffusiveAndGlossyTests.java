package renderer;

import geometries.*;
import lighting.*;
import org.junit.jupiter.api.Test;
import primitives.*;
import scene.Scene;

/**
 * Tests for rendering scenes with diffusive and glossy materials.
 * <p>
 * This class contains tests that create scenes with reflective and diffusive
 * materials, demonstrating the effects of different material properties on
 * rendered images.
 * </p>
 */
public class DiffusiveAndGlossyTests {
    /**
     * Scene for the tests
     */
    private final Scene scene = new Scene("Test scene");
    /**
     * Camera builder for the tests with triangles
     */
    private final Camera.Builder cameraBuilder = Camera.getBuilder()     //
            .setRayTracer(scene, RayTracerType.SIMPLE);

    /**
     * Produce a picture of a reflective glossy sphere on a reflective surface
     */
    @Test
    //    @Disabled
    public void reflectiveSphereTest() {
        // Create gradient-like effect using background and lighting
        scene.setBackground(new Color(20, 40, 80)); // Deep blue background
        scene.setAmbientLight(new AmbientLight(new Color(30, 60, 120))); // Blue ambient light

        // Add directional light from above to create the gradient lighting effect
        scene.lights.add(new DirectionalLight(new Color(100, 150, 200), new Vector(0, -1, -0.3)));

        // Add subtle point light for additional illumination
        scene.lights.add(new PointLight(new Color(80, 120, 160), new Point(0, 200, 100))
                .setkL(0.0001).setkQ(0.000001));

        // Reflective surface (large plane below the sphere)
        scene.geometries.add(
                new Polygon(
                        new Point(-200, 0, -300),
                        new Point(200, 0, -300),
                        new Point(200, 0, 100),
                        new Point(-200, 0, 100)
                ).setEmission(new Color(10, 20, 40)) // Very dark blue surface
                        .setMaterial(new Material().setKd(0.1).setKs(0.3).setShininess(100)
                                .setkR(0.8).setNumOfRays(300).setBeamRadius(0.15))
        );

        // Main reflective sphere
        scene.geometries.add(
                new Sphere(new Point(0, 40, -50), 30)
                        .setEmission(new Color(200, 100, 100)) // Reddish-brown tint
                        .setMaterial(new Material().setKd(0.2).setKs(0.4).setShininess(150)
                                //       .setKR(0.6)
                                //.setNumOfRays(10).setBeamRadius(0.03)
                        ));

        cameraBuilder
                .setLocation(new Point(0, 100, 250))
                .setDirection(new Point(0, 50, -50), new Vector(0, 1, 0))
                .setVpDistance(300)
                .setVpSize(200, 200)
                .setResolution(800, 800)
                .setMultithreading(-1)
                .setDebugPrint(0.1)
                .build()
                .renderImage()
                .writeToImage("ReflectiveSphereScene");
    }

    /**
     * Produce a picture of glass panels with cylinders behind them, each with different levels of diffusion
     */
    @Test
    //    @Disabled
    public void glassPanelsWithDiffusionTest() {
        // Background and lighting for a clean, modern look
        scene.setBackground(new Color(200, 200, 210)); // Very light blue-white background
        scene.setAmbientLight(new AmbientLight(new Color(20, 30, 40))); // Increased ambient light

        // Add a second light for better illumination of diffusion effects
        scene.lights.add(new PointLight(new Color(200, 210, 220), new Point(0, 80, 20))
                .setkL(0.0001).setkQ(0.000001));

        // Floor plane with more noticeable reflection
        scene.geometries.add(
                new Polygon(
                        new Point(-200, -50, -100),
                        new Point(200, -50, -100),
                        new Point(200, -50, 50),
                        new Point(-200, -50, 50)
                ).setEmission(new Color(20, 20, 20)) // Slightly darker for contrast
                        .setMaterial(new Material().setKd(0.6).setKs(0.3).setShininess(50))
        );

//        // Cylinder behind panel 1 (left) - brighter colors
//        scene.geometries.add(
//                new Cylinder(8, new Ray(new Point(-40, -60, -50), new Vector(0, 1, 0)), 60)
//                        .setEmission(new Color(220, 80, 60)) // Brighter warm red-orange
//                        .setMaterial(new Material().setKd(0.7).setKs(0.4).setShininess(20))
//        );
//
//        // Cylinder behind panel 2 (center) - brighter colors
//        scene.geometries.add(
//                new Cylinder(8, new Ray(new Point(0, -60, -50), new Vector(0, 1, 0)), 50)
//                        .setEmission(new Color(80, 150, 220)) // Brighter cool blue
//                        .setMaterial(new Material().setKd(0.7).setKs(0.4).setShininess(20))
//        );
//
//        // Cylinder behind panel 3 (right) - brighter colors
//        scene.geometries.add(
//                new Cylinder(8, new Ray(new Point(40, -60, -50), new Vector(0, 1, 0)), 40)
//                        .setEmission(new Color(150, 220, 80)) // Brighter fresh green
//                        .setMaterial(new Material().setKd(0.7).setKs(0.4).setShininess(20))
//        );

        // Glass Panel 1 - least diffusive (clearest glass)
        scene.geometries.add(
                new Polygon(
                        new Point(-55, -60, -20),
                        new Point(-25, -60, -20),
                        new Point(-25, 40, -20),
                        new Point(-55, 40, -20)
                ).setEmission(new Color(10, 20, 40))
                        .setMaterial(new Material()
                                .setKd(0.02).setKs(0.05)
                                .setkT(0.7) // Higher transparency
                                .setShininess(30)
                                .setNumOfRays(20).setBeamRadius(1))
        );

        // Glass Panel 2 - medium diffusion
        scene.geometries.add(
                new Polygon(
                        new Point(-15, -60, -20),
                        new Point(15, -60, -20),
                        new Point(15, 40, -20),
                        new Point(-15, 40, -20)
                ).setEmission(new Color(10, 20, 40)) // No emission for true transparency
                        .setMaterial(new Material()
                                .setKd(0.02).setKs(0.05)
                                .setkT(0.7) // High transparency with slight reduction
                                .setShininess(30)
                                .setNumOfRays(20).setBeamRadius(0.1)) // Medium diffusion
        );

        // Glass Panel 3 - most diffusive (frosted glass effect)
        scene.geometries.add(
                new Polygon(
                        new Point(25, -60, -20),
                        new Point(55, -60, -20),
                        new Point(55, 40, -20),
                        new Point(25, 40, -20)
                ).setEmission(new Color(10, 20, 40)) // No emission for true transparency
                        .setMaterial(new Material()
                                .setKd(0.02).setKs(0.05)
                                .setkT(0.7) // Still very transparent but more diffusive
                                .setShininess(30)
                                .setNumOfRays(20).setBeamRadius(0.01)) // Maximum diffusion
        );

        cameraBuilder
                .setLocation(new Point(0, 0, 100))
                .setDirection(new Point(0, 0, -40), new Vector(0, 1, 0))
                .setVpDistance(150)
                .setVpSize(200, 200)
                .setResolution(800, 800)
                .setMultithreading(-1) // 10.7
                .setDebugPrint(0.1)
                .build()
                .renderImage()
                .writeToImage("GlassPanelsWithDiffusion");
    }
}
