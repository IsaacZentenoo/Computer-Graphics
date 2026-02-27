import java.awt.image.BufferedImage;
import java.util.Objects;

public class ImagesOperations {
  
    private BufferedImage currentImage; // current image being edited

    public ImagesOperations(BufferedImage image) { // Initialize with the original image
        if (image == null) throw new IllegalArgumentException("image cannot be null");
        this.currentImage = ImagesUtilities.copy(image);
    }

    public BufferedImage getCurrentImage() {
        return ImagesUtilities.copy(currentImage);
    }

    public void applyOperation(ImageOperation operation) { // Apply an operation to the current image
        if (operation == null) throw new IllegalArgumentException("operation cannot be null");
        currentImage = operation.apply(currentImage); // creates an image with the result of the operation
    }
    public interface ImageOperation { // Interface for image operations
        BufferedImage apply(BufferedImage image);
        String description();
    }
    public static class CropImageOperation implements ImageOperation { //here is the crop operation, which cuts the image to the specified region

        private final RectangleRegion region; //rectangle area defined by the user 

        public CropImageOperation(RectangleRegion region) { 
            this.region = Objects.requireNonNull(region, "region"); //here it makes sure that the region is not null
        }

        @Override
        public BufferedImage apply(BufferedImage image) { // Adjust the rectangle so it fits inside the image
            RectangleRegion r = region.fitInsideImage(image.getWidth(), image.getHeight());
            if (r.isEmpty()) return ImagesUtilities.copy(image); // If the rectangle is empty, return the image unchanged
            return ImagesUtilities.crop(image, r);
        }

        @Override
        public String description() {
            return "Crop " + region;
        }
    }

    public static class InvertRegionOperation implements ImageOperation { //here is the invert color operation,area inside the rectangle 

        private final RectangleRegion region; // The rectangle where colors will be inverted

        public InvertRegionOperation(RectangleRegion region) {
            this.region = Objects.requireNonNull(region, "region");
        }

        @Override
        public BufferedImage apply(BufferedImage image) {
            BufferedImage out = ImagesUtilities.copy(image); // Create a copy so we dont change the original image
            RectangleRegion r = region.fitInsideImage(out.getWidth(), out.getHeight());
            if (r.isEmpty()) return out;
            // Go pixel by pixel inside the rectangle and invert the color
            for (int y = r.y; y < r.y + r.height; y++) {
                for (int x = r.x; x < r.x + r.width; x++) {
                    out.setRGB(x, y, ImagesUtilities.invertArgb(out.getRGB(x, y)));
                }
            }
            return out;
        }

        @Override
        public String description() {
            return "Invert " + region;
        }
    }
    public static class RotateRegionOperation implements ImageOperation { //here is the rotate operation 

        private final RectangleRegion region;
        private final int degrees;

        public RotateRegionOperation(RectangleRegion region, int degrees) {
            this.region = Objects.requireNonNull(region, "region");

            if (degrees != 90 && degrees != 180 && degrees != 270) { //it only accepts 90, 180, or 270 degrees
                throw new IllegalArgumentException("Rotation must be 90, 180, or 270");
            }
            this.degrees = degrees;
        }
        @Override
        public BufferedImage apply(BufferedImage image) { // Create a copy so we dont change the original image
            BufferedImage out = ImagesUtilities.copy(image);
            RectangleRegion r = region.fitInsideImage(out.getWidth(), out.getHeight());
            if (r.isEmpty()) return out;
            BufferedImage selection = ImagesUtilities.extractRegion(out, r); // Extract the selected region
            BufferedImage rotated = ImagesUtilities.rotateRightAngles(selection, degrees); // Rotate the selection by the specified degrees
            ImagesUtilities.fillRect(out, r, 0xFFFFFFFF); // Fill the original area with white (or any background color)
            ImagesUtilities.pasteCenteredClipped(out, rotated, r); // Paste the rotated image back

            return out;
        }

        @Override
        public String description() {
            return "Rotate " + region + " by " + degrees + "°";
        }
    }
}

