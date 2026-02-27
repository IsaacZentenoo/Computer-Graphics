import java.awt.image.BufferedImage;
public final class ImagesUtilities {

    private ImagesUtilities() {}
    public static BufferedImage copy(BufferedImage src) { //makes a copy of the image pixel by pixel 
        if (src == null) throw new IllegalArgumentException("src cannot be null");
        int type = (src.getType() == BufferedImage.TYPE_CUSTOM) ? BufferedImage.TYPE_INT_ARGB : src.getType(); //
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), type);
        
        //copy every pixel (x,y) from the original to the new image
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                out.setRGB(x, y, src.getRGB(x, y));
            }
        }
        return out;
    }
    public static int invertArgb(int argb) { //takes one pixel color and and invertes its rgb colors 
        //extract the color channels from the integers 
        int a = (argb >>> 24) & 0xFF;
        int r = 255 - ((argb >>> 16) & 0xFF);
        int g = 255 - ((argb >>> 8) & 0xFF);
        int b = 255 - (argb & 0xFF);
        return (a << 24) | (r << 16) | (g << 8) | b; //buils the new color integer with the inverted colors
    }
    public static BufferedImage crop(BufferedImage image, RectangleRegion r) { //crops the image to the rectangle region r
        int type = (image.getType() == BufferedImage.TYPE_CUSTOM) ? BufferedImage.TYPE_INT_ARGB : image.getType();
        BufferedImage out = new BufferedImage(r.width, r.height, type); //the new image size is exactly the rectangle size
        for (int y = 0; y < r.height; y++) {
            for (int x = 0; x < r.width; x++) { //copy the pixels from the original image to the new image
                out.setRGB(x, y, image.getRGB(r.x + x, r.y + y));
            }
        }
        return out;
    }
    public static BufferedImage extractRegion(BufferedImage image, RectangleRegion r) {
        return crop(image, r); //this method is the same as crop, but it is used to extract a region from the image without changing the original image size, it just returns the cropped region as a new image
    }
    public static void fillRect(BufferedImage image, RectangleRegion r, int argb) {
        //go pixel by pixel inside the rectangle and set the color to the specified color
        for (int y = r.y; y < r.y + r.height; y++) {
            for (int x = r.x; x < r.x + r.width; x++) {
                image.setRGB(x, y, argb);
            }
        }
    }
    //this method pastes the patch image centered inside the destination rectangle on the target image, if the patch is larger than the destination rectangle, it will be clipped to fit inside the rectangle
    public static void pasteCenteredClipped(BufferedImage target, BufferedImage patch, RectangleRegion destRect) {
        int startX = destRect.x + (destRect.width - patch.getWidth()) / 2;
        int startY = destRect.y + (destRect.height - patch.getHeight()) / 2;
        //go pixel by pixel in the patch image and copy it to the target image at the correct position, if the position is outside the destination rectangle or the target image, skip it
        for (int y = 0; y < patch.getHeight(); y++) {
            for (int x = 0; x < patch.getWidth(); x++) {
                int tx = startX + x;
                int ty = startY + y;
                if (tx < destRect.x || tx >= destRect.x + destRect.width) continue;
                if (ty < destRect.y || ty >= destRect.y + destRect.height) continue;
                if (tx < 0 || tx >= target.getWidth()) continue;
                if (ty < 0 || ty >= target.getHeight()) continue;

                target.setRGB(tx, ty, patch.getRGB(x, y));
            }
        }
    }
    public static BufferedImage rotateRightAngles(BufferedImage src, int degrees) { //rotates the image by the specified degrees 90, 180, or 270
        int d = ((degrees % 360) + 360) % 360;

        int type = (src.getType() == BufferedImage.TYPE_CUSTOM) ? BufferedImage.TYPE_INT_ARGB : src.getType();
        int w = src.getWidth();
        int h = src.getHeight();
        //here is the 180 degrees rotation
        if (d == 180) {
            BufferedImage out = new BufferedImage(w, h, type);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    out.setRGB(w - 1 - x, h - 1 - y, src.getRGB(x, y));
                }
            }
            return out;
        }
        BufferedImage out = new BufferedImage(h, w, type);
        //here is the 90 degrees rotation
        if (d == 90) {
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    out.setRGB(h - 1 - y, x, src.getRGB(x, y));
                }
            }
            return out;
        }
        //here is the 270 degrees rotation
        if (d == 270) {
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    out.setRGB(y, w - 1 - x, src.getRGB(x, y));
                }
            }
            return out;
        } //if the degrees is not 90, 180, or 270, throw an exception
        throw new IllegalArgumentException("degrees must be 90, 180, or 270");
    }
}