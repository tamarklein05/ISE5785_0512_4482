# 3D Ray Tracing Engine

A Java-based 3D rendering project that implements the core components of a ray-tracing engine. The project models geometric objects, materials, lighting, cameras, and scenes, then traces rays through a scene to calculate pixel colors and generate rendered images.

The repository contains the implementation of the rendering engine together with unit and integration tests for its mathematical primitives, geometric intersections, camera, lighting, and rendering behavior.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Technologies](#technologies)
- [Getting Started](#getting-started)
- [Running the Project](#running-the-project)
- [Creating and Rendering a Scene](#creating-and-rendering-a-scene)
- [Testing](#testing)
- [Implementation Notes](#implementation-notes)

## Overview

Ray tracing is a rendering technique that simulates the way light travels through a virtual 3D environment. In this project, a camera emits a ray through each pixel of an image plane. The ray tracer finds the closest object intersected by the ray and calculates the resulting color using the object's material and the scene's lighting.

The engine is organized into independent packages:

- **primitives** – mathematical building blocks such as points, vectors, rays, colors, and materials.
- **geometries** – 3D shapes and ray-intersection calculations.
- **lighting** – light sources and their intensity calculations.
- **scene** – the collection of objects, lights, and background settings.
- **renderer** – camera configuration, ray tracing, pixel management, and image output.

## Features

### 3D primitives

The `primitives` package provides the basic mathematical types used throughout the renderer:

- **Point** – represents a location in 3D space and supports vector-based operations and distance calculations.
- **Vector** – supports vector addition and subtraction, scaling, normalization, dot products, and cross products.
- **Ray** – represents a ray with an origin and direction, supports finding the closest intersection, and provides functionality for generating a jittered beam of rays.
- **Color** – represents RGB color values and provides color arithmetic used during rendering.
- **Double3** – stores three numeric components and supports component-wise calculations.
- **Material** – defines how a surface interacts with light.
- **Util** – provides numerical utility methods for handling floating-point precision.

### Geometric objects and intersections

The `geometries` package contains the objects that can be placed in a scene:

| Geometry | Description |
| --- | --- |
| `Sphere` | A sphere defined by a center point and radius. |
| `Plane` | An infinite plane defined by points and/or a normal. |
| `Polygon` | A polygonal surface. |
| `Triangle` | A triangular surface. |
| `Tube` | An infinite tube around an axis ray. |
| `Cylinder` | A finite cylinder built on an axis ray and radius. |
| `Geometries` | A collection of geometries that can be queried together. |

The `Intersectable` abstraction defines the intersection API. It can return intersection points or richer intersection records containing the geometry, point, and material information needed by the ray tracer.

### Lighting

The `lighting` package includes:

- **AmbientLight** – contributes general illumination to the scene.
- **DirectionalLight** – represents light arriving from a fixed direction.
- **PointLight** – emits light from a position and supports constant, linear, and quadratic distance attenuation.
- **SpotLight** – represents a focused light source with a direction.
- **Light / LightSource** – shared abstractions for light intensity and direction calculations.

### Rendering

The `renderer` package is responsible for converting a scene into an image:

- **Camera** – defines the camera position, orientation, view-plane dimensions, distance, and image resolution.
- **RayTracerBase** – provides the base abstraction for ray-tracing implementations.
- **SimpleRayTracer** – calculates colors by tracing rays and evaluating intersections, lighting, and material effects.
- **ImageWriter** – writes calculated pixel colors to an image.
- **PixelManager** – coordinates pixel allocation and rendering progress.
- **RayTracerType** – identifies the ray-tracing implementation selected by the camera.

The camera supports sequential rendering as well as parallel rendering options, including parallel streams and a configurable number of worker threads.

### Material and light interactions

A material exposes coefficients used by the renderer:

| Property | Meaning |
| --- | --- |
| `kA` | Ambient reflection coefficient. |
| `kD` | Diffuse reflection coefficient. |
| `kS` | Specular reflection coefficient. |
| `nSH` | Shininess factor for specular highlights. |
| `kT` | Transparency coefficient. |
| `kR` | Reflection coefficient. |
| `numOfRays` | Number of rays used when generating a jittered beam. |
| `beamRadius` | Radius used for the jittered beam. |

The ray tracer includes local lighting calculations and global reflection/refraction contributions. It also evaluates visibility toward light sources using shadow rays; transparent objects can contribute partial transparency along the light path. Jittered ray beams are used for glossy and blurry effects.

## Architecture

The rendering pipeline follows these steps:

1. **Scene setup** – create a scene and add geometries, materials, and light sources.
2. **Camera setup** – configure the camera's location, direction, view plane, and resolution.
3. **Ray construction** – construct a ray from the camera through each pixel.
4. **Intersection calculation** – find the closest geometry intersected by the ray.
5. **Color calculation** – calculate the pixel color using the surface material, light sources, shadows, and applicable global effects.
6. **Image output** – write the final pixel colors to an image file.

The main classes are designed to work together while keeping mathematical operations, scene modeling, lighting, and rendering responsibilities separated.

## Project Structure

```text
ISE5785_0512_4482/
├── src/
│   ├── geometries/
│   │   ├── Cylinder.java
│   │   ├── Geometries.java
│   │   ├── Geometry.java
│   │   ├── Intersectable.java
│   │   ├── Plane.java
│   │   ├── Polygon.java
│   │   ├── RadialGeometry.java
│   │   ├── Sphere.java
│   │   ├── Triangle.java
│   │   └── Tube.java
│   ├── lighting/
│   │   ├── AmbientLight.java
│   │   ├── DirectionalLight.java
│   │   ├── Light.java
│   │   ├── LightSource.java
│   │   ├── PointLight.java
│   │   └── SpotLight.java
│   ├── primitives/
│   │   ├── Color.java
│   │   ├── Double3.java
│   │   ├── Material.java
│   │   ├── Point.java
│   │   ├── Ray.java
│   │   ├── Util.java
│   │   └── Vector.java
│   ├── renderer/
│   │   ├── Camera.java
│   │   ├── ImageWriter.java
│   │   ├── PixelManager.java
│   │   ├── RayTracerBase.java
│   │   ├── RayTracerType.java
│   │   └── SimpleRayTracer.java
│   ├── scene/
│   │   └── Scene.java
│   └── test/
│       └── Main.java
├── unittests/
│   ├── geometries/
│   ├── primitives/
│   └── renderer/
├── .idea/
└── ISE5785_0512_4482.iml
```

### Test organization

The `unittests` directory is organized by the package being tested:

- `unittests/primitives` – point, vector, and ray tests.
- `unittests/geometries` – geometry collection and shape-intersection tests.
- `unittests/renderer` – camera, image writing, lighting, shadows, reflections/refractions, and integration tests.

The separate `src/test/Main.java` class is a small standalone test program for the initial point and vector functionality.

## Technologies

- **Java** – implementation language.
- **JUnit Jupiter 5.9.2** – unit-testing framework referenced by the IntelliJ project configuration.
- **IntelliJ IDEA project configuration** – the repository includes an `.iml` module file and `.idea` project settings.

> This repository currently does not include a Maven `pom.xml` or Gradle build file. Dependency and test-runner configuration may therefore need to be set up in the IDE.

## Getting Started

### Prerequisites

- A Java Development Kit (JDK) compatible with the language features used by the source code. **JDK 17 or later is recommended.**
- IntelliJ IDEA or another Java IDE.
- JUnit Jupiter 5.9.2 to compile and run the unit tests.

### Clone the repository

```bash
git clone https://github.com/tamarklein05/ISE5785_0512_4482.git
cd ISE5785_0512_4482
```

### Open in IntelliJ IDEA

1. Open IntelliJ IDEA.
2. Select **Open** and choose the cloned repository directory.
3. If prompted, configure the project SDK with JDK 17 or later.
4. Verify that the source directories are recognized as source roots:
   - `src` for application/source code.
   - `unittests` for JUnit tests.
5. Ensure that JUnit Jupiter 5.9.2 is available as a test dependency. The repository contains an IntelliJ library definition under `.idea/libraries`, but your local IDE may still need to resolve or configure the library.

## Running the Project

There is no single application entry point that automatically creates and renders a complete scene. The `src/test/Main.java` class is a standalone check of the point and vector operations.

To run it from IntelliJ IDEA:

1. Open `src/test/Main.java`.
2. Run the `main` method.
3. If all checks pass, the program prints:

```text
If there were no any other outputs - all tests succeeded!
```

The rendering engine is intended to be used by creating a scene and configuring a camera in a test or application class. See the next section for a minimal example.

## Creating and Rendering a Scene

The following example demonstrates the general API used by the project to define a scene, add an object and a light, configure a camera, render the scene, and write the resulting image.

```java
import geometries.Sphere;
import lighting.PointLight;
import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;
import renderer.Camera;
import renderer.RayTracerType;
import scene.Scene;

public class RenderExample {
    public static void main(String[] args) {
        // Create a scene
        Scene scene = new Scene("Example Scene")
                .setBackground(new Color(20, 20, 30));

        // Add a sphere with a diffuse and specular material
        Sphere sphere = new Sphere(50, new Point(0, 0, -100));
        sphere.setEmission(new Color(30, 80, 160));
        sphere.setMaterial(new Material()
                .setKd(0.5)
                .setKs(0.5)
                .setShininess(100));

        scene.geometries.add(sphere);

        // Add a point light
        scene.lights.add(new PointLight(
                new Color(700, 400, 400),
                new Point(-50, 50, 0)
        ).setkL(0.001).setkQ(0.0002));

        // Configure the camera and render the image
        Camera camera = Camera.getBuilder()
                .setLocation(new Point(0, 0, 100))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpSize(200, 200)
                .setVpDistance(100)
                .setResolution(500, 500)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build();

        camera.renderImage();
        camera.writeToImage("example-render");
    }
}
```

This is an illustrative usage example based on the APIs in the repository. Add it to a class with a `main` method (or an appropriate test class) and run it from your IDE. The image writer determines the output location and format.

## Testing

The repository includes tests covering several levels of the engine:

| Test area | Examples |
| --- | --- |
| Primitives | Point operations, vector operations, and ray behavior. |
| Geometries | Intersections involving spheres, planes, polygons, triangles, tubes, and cylinders. |
| Camera | Camera configuration and ray construction/intersection integration. |
| Rendering | Image writing, light calculations, shadows, reflection, refraction, and diffuse/glossy effects. |

### Running JUnit tests in IntelliJ IDEA

1. Make sure the JUnit Jupiter dependency is configured.
2. Mark `unittests` as a **Test Sources Root** if IntelliJ does not recognize it automatically.
3. Right-click the `unittests` directory or an individual test class.
4. Select **Run 'All Tests'** or run the selected test class.

The test sources use JUnit 5 annotations and assertions. Because the repository does not currently contain a Maven or Gradle build configuration, test execution is expected to be configured through the IDE unless a build system is added.

## Implementation Notes

- **Camera builder pattern:** cameras are configured through `Camera.getBuilder()`, allowing location, orientation, view-plane size, distance, resolution, ray tracer, and rendering options to be set before building.
- **Numerical stability:** the `Util` class provides tolerance-aware floating-point comparisons for geometric calculations.
- **Intersection abstraction:** geometries share a common intersection API, allowing the ray tracer to query a collection of different shapes uniformly.
- **Configurable materials:** material coefficients control diffuse/specular response, transparency, reflection, and jittered ray-beam effects.
- **Parallel rendering:** the camera supports sequential rendering, parallel stream rendering, and explicit worker threads.
- **Progress reporting:** the camera builder exposes a debug-print interval for rendering progress.

---

## Authors

- Tamar Klein
- Chaya Azmon

---

This project was developed as part of the **ISE5785** coursework.
