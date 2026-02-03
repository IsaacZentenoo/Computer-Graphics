import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class RedBlueSquare {
    public static void main(String[] args) {
        final int width = 400;
        final int height = 300;
        final double slope = (double) height / width;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                boolean isAboveDiagonal = y < slope * x;
                image.setRGB(x, y, isAboveDiagonal ? Color.RED.getRGB() : Color.BLUE.getRGB());
            }
        }

        File outputImage = new File("image.jpg");
        try {
            ImageIO.write(image, "jpg", outputImage);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
