package lighting;
import primitives.Color;

    /**
     * AmbientLight class represents the ambient light in the scene
     */
    public class AmbientLight {
        /**
         * NONE is a constant for no ambient light
         */
        public final static AmbientLight NONE = new AmbientLight(Color.BLACK);
        private final Color intensity;

        /**
         * Constructor for AmbientLight
         * @param ia the intensity of the ambient light
         */
        public AmbientLight(Color ia) {
            intensity = ia;
        }



        /**
         * Getter for the intensity of the ambient light
         * @return the intensity of the ambient light
         */
        public Color getIntensity() {
            return intensity;
        }



    }
