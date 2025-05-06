package renderer;

import primitives.*;
import scene.Scene;

import java.util.MissingResourceException;

import static renderer.RayTracerType.SIMPLE;

/**
 * The {@code Camera} class represents a pinhole camera in 3D space.
 * It defines the camera's position and orientation, and provides
 * the ability to construct rays through pixels on a view plane.
 */
public class Camera implements Cloneable {

    private Point p0;           // Camera position
    private Vector vUp;         // "Up" direction vector
    private Vector vTo;         // "To" (view direction) vector
    private Vector vRight;      // "Right" direction vector, computed from vTo and vUp

    private double width = 0d;      // View plane width
    private double height = 0d;     // View plane height
    private double distance = 0d;   // Distance from camera to view plane

    private ImageWriter imageWriter;
    private RayTracerBase rayTracer;
    private int nX = 1;
    private int nY = 1;

    /**
     * Private constructor to enforce object creation through the builder.
     */
    private Camera() {
    }

    /**
     * Provides a builder instance to construct a {@code Camera} object.
     *
     * @return a new {@code Builder} for {@code Camera}
     */
    public static Builder getBuilder() {
        return new Builder();
    }

    /**
     * Constructs a ray from the camera through a specific pixel (i,j) on the view plane.
     *
     * @param nX total number of pixels in the X direction
     * @param nY total number of pixels in the Y direction
     * @param j  the pixel index in the X direction (column)
     * @param i  the pixel index in the Y direction (row)
     * @return a {@code Ray} from the camera to the pixel
     */
    public Ray constructRay(int nX, int nY, int j, int i) {
        Point pIJ = p0;

        // Calculate the offsets from the center of the view plane
        double yI = -(i - (nY - 1) / 2d) * height / nY;
        double xJ = (j - (nX - 1) / 2d) * width / nX;

        // Move in the right and up directions to reach the pixel's center
        if (!Util.isZero(xJ)) pIJ = pIJ.add(vRight.scale(xJ));
        if (!Util.isZero(yI)) pIJ = pIJ.add(vUp.scale(yI));

        // Move forward to the view plane
        pIJ = pIJ.add(vTo.scale(distance));

        // Create a ray from the camera location to the pixel
        return new Ray(p0, pIJ.subtract(p0).normalize());
    }

    public Camera renderImage() {
        int ny = imageWriter.nX();
        int nx = imageWriter.nY();
        for (int i = 0; i < ny; i++) {
            for (int j = 0; j < nx; j++) {
                castRay(nx, ny, i, j);
            }
        }
        return this;
    }

    public Camera printGrid(int interval, Color color) {
        for(int i = 0; i < imageWriter.nX(); i++) {
            for(int j = 0; j < imageWriter.nY(); j++) {
                if(i % interval == 0 || j % interval == 0) {
                    imageWriter.writePixel(j, i, color);
                }
            }
        }
        return this;
    }

    public Camera writeToImage(String name) {
        this.imageWriter.writeToImage(name);
        return this;
    }
    private void castRay(int nx, int ny, int i, int j) {
        Ray ray = constructRay(nx, ny, j, i);
        Color color = rayTracer.traceRay(ray);
        imageWriter.writePixel(j, i, color);

    }


    /**
     * Builder class for constructing {@code Camera} instances.
     */
    public static class Builder {
        private final Camera camera = new Camera();


        /**
         * Sets the camera position.
         *
         * @param p0 the position of the camera
         * @return this builder
         */
        public Builder setLocation(Point p0) {
            camera.p0 = p0;
            return this;
        }

        /**
         * Sets the view plane size.
         *
         * @param width  the width of the view plane
         * @param height the height of the view plane
         * @return this builder
         * @throws IllegalArgumentException if dimensions are non-positive
         */
        public Builder setVpSize(double width, double height) {
            if (width <= 0 || height <= 0) {
                throw new IllegalArgumentException("width and height must be positive");
            }
            camera.width = width;
            camera.height = height;
            return this;
        }

        /**
         * Sets the distance from the camera to the view plane.
         *
         * @param distance the distance to the view plane
         * @return this builder
         * @throws IllegalArgumentException if the distance is not positive
         */
        public Builder setVpDistance(double distance) {
            if (distance <= 0) {
                throw new IllegalArgumentException("distance from camera to view must be positive");
            }
            camera.distance = distance;
            return this;
        }

        public Builder setResolution(double nX, double nY) {
            return this;
        }

        /**
         * Sets the orientation vectors of the camera.
         *
         * @param vTo the view direction vector
         * @param vUp the up direction vector
         * @return this builder
         * @throws IllegalArgumentException if the vectors are not orthogonal
         */
        public Builder setDirection(Vector vTo, Vector vUp) {
            if (!Util.isZero(vTo.dotProduct(vUp))) {
                throw new IllegalArgumentException("vTo and vUp must be orthogonal");
            }
            camera.vTo = vTo.normalize();
            camera.vUp = vUp.normalize();
            return this;
        }

        /**
         * Sets the direction using a point the camera looks at, and an approximate "up" vector.
         *
         * @param target   the point to look at
         * @param approxUp approximate up vector
         * @return this builder
         * @throws IllegalArgumentException if target or approxUp is null
         */
        public Builder setDirection(Point target, Vector approxUp) {
            if (target == null || approxUp == null) {
                throw new IllegalArgumentException("Target point and up vector must not be null");
            }

            if (camera.p0 == null) {
                throw new IllegalArgumentException("Camera location (p0) must be set before calling setDirection with a target point");
            }

            // compute vTo = target - p0
            Vector vTo = target.subtract(camera.p0).normalize();

            // compute vRight = vTo x approxUp
            Vector vRight = vTo.crossProduct(approxUp).normalize();

            // compute correct vUp = vRight x vTo
            Vector vUp = vRight.crossProduct(vTo).normalize();

            // use existing method
            return setDirection(vTo, vUp);
        }

        /**
         * Sets the direction using only a point the camera looks at.
         * Assumes default up direction as (0, 1, 0).
         *
         * @param target the point to look at
         * @return this builder
         */
        public Builder setDirection(Point target) {
            return setDirection(target, new Vector(0, 1, 0));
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

        /**
         * Builds and returns a {@code Camera} object after validation.
         *
         * @return the constructed {@code Camera}
         * @throws MissingResourceException if any required field is not set
         * @throws IllegalArgumentException if vectors are not orthogonal or normalized
         */
        public Camera build() {
            final String className = "Camera";
            final String description = "values not set: ";

            // Validate required parameters
            if (camera.p0 == null)
                throw new MissingResourceException(description, className, "p0");
            if (camera.vUp == null)
                throw new MissingResourceException(description, className, "vUp");
            if (camera.vTo == null)
                throw new MissingResourceException(description, className, "vTo");
            if (camera.width == 0d)
                throw new MissingResourceException(description, className, "width");
            if (camera.height == 0d)
                throw new MissingResourceException(description, className, "height");
            if (camera.distance == 0d)
                throw new MissingResourceException(description, className, "distance");
            if (camera.nX <= 0)
                throw new MissingResourceException(description, className, "nX");
            if (camera.nY <= 0)
                throw new MissingResourceException(description, className, "nY");
            camera.imageWriter = new ImageWriter(camera.nX, camera.nY);
            // Compute the right vector using cross product
            camera.vRight = camera.vTo.crossProduct(camera.vUp).normalize();

            if (camera.rayTracer == null)
                setRayTracer(null, SIMPLE);


            // Ensure all vectors are orthogonal and normalized
            if (!Util.isZero(camera.vTo.dotProduct(camera.vRight)) ||
                    !Util.isZero(camera.vTo.dotProduct(camera.vUp)) ||
                    !Util.isZero(camera.vRight.dotProduct(camera.vUp)))
                throw new IllegalArgumentException("vTo, vUp and vRight must be orthogonal");

            if (camera.vTo.length() != 1 || camera.vUp.length() != 1 || camera.vRight.length() != 1)
                throw new IllegalArgumentException("vTo, vUp and vRight must be normalized");

            try {
                // Return a defensive copy
                return (Camera) camera.clone();
            } catch (CloneNotSupportedException e) {
                //throw new RuntimeException(e);
                return null;
            }

        }



    }
}
