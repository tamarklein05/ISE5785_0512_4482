package renderer;

import primitives.*;
import scene.Scene;

import java.util.LinkedList;
import java.util.MissingResourceException;

import static renderer.RayTracerType.SIMPLE;

import java.util.stream.*;

/**
 * The {@code Camera} class represents a pinhole camera in a 3D scene.
 * It allows configuration of camera position, orientation, view plane,
 * resolution, and rendering logic through ray casting.
 */
public class Camera implements Cloneable {
    /**
     * Amount of threads to use fore rendering image by the camera
     */
    private int threadsCount = 0;
    /**
     * Amount of threads to spare for Java VM threads:<br>
     * Spare threads if trying to use all the cores
     */
    private static final int SPARE_THREADS = 2;
    /**
     * Debug print interval in seconds (for progress percentage)<br>
     * if it is zero - there is no progress output
     */
    private double printInterval = 0;
    /**
     * Pixel manager for supporting:
     * <ul>
     * <li>multi-threading</li>
     * <li>debug print of progress percentage in Console window/tab</li>
     * </ul>
     */
    private PixelManager pixelManager;

    private Point p0;           // Camera position in 3D space
    private Vector vUp;         // "Up" vector, orthogonal to the view direction
    private Vector vTo;         // View direction vector (points to where the camera is looking)
    private Vector vRight;      // Right vector, orthogonal to both vTo and vUp

    private double width = 0d;      // View plane width
    private double height = 0d;     // View plane height
    private double distance = 0d;   // Distance from camera to view plane

    private ImageWriter imageWriter;  // Handles pixel writing and saving the image
    private RayTracerBase rayTracer;  // Logic to trace rays through the scene
    private int nX = 1;               // Number of pixels in X direction (horizontal resolution)
    private int nY = 1;               // Number of pixels in Y direction (vertical resolution)

    /**
     * Private constructor to enforce usage of the Builder pattern
     */
    private Camera() {
    }

    /**
     * Provides a new Builder instance for constructing a {@code Camera}.
     *
     * @return a new Builder
     */
    public static Builder getBuilder() {
        return new Builder();
    }

    /**
     * Constructs a ray through pixel (i,j) on the view plane.
     *
     * @param nX number of pixels in the X direction
     * @param nY number of pixels in the Y direction
     * @param j  column index of the pixel
     * @param i  row index of the pixel
     * @return ray from the camera position through the center of the pixel
     */
    public Ray constructRay(int nX, int nY, int j, int i) {
        Point pIJ = p0;


        // Compute pixel offset in view plane from center to target pixel
        double yI = -(i - (nY - 1) / 2d) * height / nY;
        double xJ = (j - (nX - 1) / 2d) * width / nX;

        // Shift in X (right) and Y (up) directions to reach pixel center
        if (!Util.isZero(xJ)) pIJ = pIJ.add(vRight.scale(xJ));
        if (!Util.isZero(yI)) pIJ = pIJ.add(vUp.scale(yI));

        // Shift forward in view direction to reach the view plane
        pIJ = pIJ.add(vTo.scale(distance));

        // Construct and return the ray from camera to pixel
        return new Ray(p0, pIJ.subtract(p0).normalize());
    }

    /**
     * This function renders image's pixel color map from the scene
     * included in the ray tracer object
     *
     * @return the camera object itself
     */
    public Camera renderImage() {
        pixelManager = new PixelManager(nY, nX, printInterval);
        return switch (threadsCount) {
            case 0 -> renderImageNoThreads();
            case -1 -> renderImageStream();
            default -> renderImageRawThreads();
        };
    }

    /**
     * Saves the rendered image to a file.
     *
     * @param name the file name
     * @return the camera instance (for chaining)
     */
    public Camera writeToImage(String name) {
        this.imageWriter.writeToImage(name);
        return this;
    }

    /**
     * Casts a ray through the pixel at (i, j), traces its color, and writes it to the image.
     * Uses the internal resolution fields (nX, nY) instead of receiving them as parameters.
     *
     * @param i the row index of the pixel
     * @param j the column index of the pixel
     */
    private void castRay(int i, int j) {
        // Construct a ray from the camera through the center of the pixel at (j, i)
        Ray ray = constructRay(nX, nY, j, i);

        // Trace the color of the ray as it interacts with the scene
        Color color = rayTracer.traceRay(ray);

        // Write the calculated color to the corresponding pixel in the image
        imageWriter.writePixel(j, i, color);

        // Notify the pixel manager that one more pixel is done (used for progress tracking)
        pixelManager.pixelDone();
    }


    /**
     * Draws a grid over the image by coloring every nth line of pixels.
     *
     * @param interval interval between grid lines
     * @param color    grid line color
     * @return the camera instance (for chaining)
     */
    public Camera printGrid(int interval, Color color) {
        for (int i = 0; i < imageWriter.nX(); i++) {
            for (int j = 0; j < imageWriter.nY(); j++) {
                if (i % interval == 0 || j % interval == 0) {
                    imageWriter.writePixel(j, i, color); // write grid pixel
                }
            }
        }
        return this;
    }

    /**
     * Render image using multi-threading by parallel streaming
     *
     * @return the camera object itself
     */
    private Camera renderImageStream() {
        IntStream.range(0, nY).parallel()
                .forEach(i -> IntStream.range(0, nX).parallel()
                        .forEach(j -> castRay(j, i)));
        return this;
    }

    /**
     * Render image without multi-threading
     *
     * @return the camera object itself
     */
    private Camera renderImageNoThreads() {
        for (int i = 0; i < nY; ++i)
            for (int j = 0; j < nX; ++j)
                castRay(j, i);
        return this;
    }

    /**
     * Render image using multi-threading by creating and running raw threads
     *
     * @return the camera object itself
     */
    private Camera renderImageRawThreads() {
        var threads = new LinkedList<Thread>();
        while (threadsCount-- > 0)
            threads.add(new Thread(() -> {
                PixelManager.Pixel pixel;
                while ((pixel = pixelManager.nextPixel()) != null)
                    castRay(pixel.col(), pixel.row());
            }));
        for (var thread : threads) thread.start();
        try {
            for (var thread : threads) thread.join();
        } catch (InterruptedException ignored) {
        }
        return this;
    }

    /**
     * Builder class for configuring and constructing a {@code Camera}.
     */
    public static class Builder {
        private final Camera camera = new Camera();

        public Builder setLocation(Point p0) {
            camera.p0 = p0;
            return this;
        }

        public Builder setVpSize(double width, double height) {
            if (width <= 0 || height <= 0) {
                throw new IllegalArgumentException("width and height must be positive");
            }
            camera.width = width;
            camera.height = height;
            return this;
        }

        public Builder setVpDistance(double distance) {
            if (distance <= 0) {
                throw new IllegalArgumentException("distance from camera to view must be positive");
            }
            camera.distance = distance;
            return this;
        }

        public Builder setResolution(int nX, int nY) {
            camera.nX = nX;
            camera.nY = nY;
            return this;
        }

        public Builder setRayTracer(Scene scene, RayTracerType type) {
            if (type == SIMPLE) {
                camera.rayTracer = new SimpleRayTracer(scene);
            } else {
                camera.rayTracer = null;
            }
            return this;
        }

        public Builder setDirection(Vector vTo, Vector vUp) {
            if (!Util.isZero(vTo.dotProduct(vUp))) {
                throw new IllegalArgumentException("vTo and vUp must be orthogonal");
            }
            camera.vTo = vTo.normalize();
            camera.vUp = vUp.normalize();
            return this;
        }

        public Builder setDirection(Point target, Vector approxUp) {
            if (target == null || approxUp == null) {
                throw new IllegalArgumentException("Target point and up vector must not be null");
            }
            if (camera.p0 == null) {
                throw new IllegalArgumentException("Camera location (p0) must be set before calling setDirection with a target point");
            }

            Vector vTo = target.subtract(camera.p0).normalize();              // calculate view direction
            Vector vRight = vTo.crossProduct(approxUp).normalize();           // compute right direction
            Vector vUp = vRight.crossProduct(vTo).normalize();                // recalculate up

            return setDirection(vTo, vUp);
        }

        public Builder setDirection(Point target) {
            return setDirection(target, new Vector(0, 1, 0)); // default "up" vector
        }

        /**
         * Set multi-threading <br>
         * Parameter value meaning:
         * <ul>
         * <li>-2 - number of threads is number of logical processors less 2</li>
         * <li>-1 - stream processing parallelization (implicit multi-threading) is used</li>
         * <li>0 - multi-threading is not activated</li>
         * <li>1 and more - literally number of threads</li>
         * </ul>
         *
         * @param threads number of threads
         * @return builder object itself
         */
        public Builder setMultithreading(int threads) {
            if (threads < -3)
                throw new IllegalArgumentException("Multithreading parameter must be -2 or higher");
            if (threads == -2) {
                int cores = Runtime.getRuntime().availableProcessors() - SPARE_THREADS;
                camera.threadsCount = cores <= 2 ? 1 : cores;
            } else
                camera.threadsCount = threads;
            return this;
        }

        /**
         * Set debug printing interval. If it's zero - there won't be printing at all
         *
         * @param interval printing interval in %
         * @return builder object itself
         */
        public Builder setDebugPrint(double interval) {
            if (interval < 0) throw new IllegalArgumentException("interval parameter must be non-negative");
            camera.printInterval = interval;
            return this;
        }

        /**
         * Validates and constructs a new {@code Camera} instance.
         *
         * @return constructed camera
         * @throws MissingResourceException if required parameters are missing
         */
        public Camera build() {
            final String className = "Camera";
            final String description = "values not set: ";

            // Validate all required fields
            if (camera.p0 == null) throw new MissingResourceException(description, className, "p0");
            if (camera.vUp == null) throw new MissingResourceException(description, className, "vUp");
            if (camera.vTo == null) throw new MissingResourceException(description, className, "vTo");
            if (camera.width == 0d) throw new MissingResourceException(description, className, "width");
            if (camera.height == 0d) throw new MissingResourceException(description, className, "height");
            if (camera.distance == 0d) throw new MissingResourceException(description, className, "distance");
            if (camera.nX <= 0) throw new MissingResourceException(description, className, "nX");
            if (camera.nY <= 0) throw new MissingResourceException(description, className, "nY");

            // Create image writer
            camera.imageWriter = new ImageWriter(camera.nX, camera.nY);

            // Compute the right direction vector
            camera.vRight = camera.vTo.crossProduct(camera.vUp).normalize();

            if (camera.rayTracer == null)
                setRayTracer(null, SIMPLE); // use default simple ray tracer

            // Ensure orthogonality and normalization
            if (!Util.isZero(camera.vTo.dotProduct(camera.vRight)) ||
                    !Util.isZero(camera.vTo.dotProduct(camera.vUp)) ||
                    !Util.isZero(camera.vRight.dotProduct(camera.vUp)))
                throw new IllegalArgumentException("vTo, vUp and vRight must be orthogonal");

            if (camera.vTo.length() != 1 || camera.vUp.length() != 1 || camera.vRight.length() != 1)
                throw new IllegalArgumentException("vTo, vUp and vRight must be normalized");

            try {
                return (Camera) camera.clone(); // return deep copy
            } catch (CloneNotSupportedException e) {
                return null;
            }
        }
    }
}