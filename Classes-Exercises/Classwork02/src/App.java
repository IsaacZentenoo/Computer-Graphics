import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class App {
    public static void main(String[] args) {
        drawBarycentricTriangle("triangle", 400, 400);
    }

    private static void drawBarycentricTriangle(String fileName, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        Point pointA = new Point(50, height - 50);
        Point pointB = new Point(width - 50, height - 50);
        Point pointC = new Point(width / 2, 50);

        Color colorA = Color.RED;
        Color colorB = Color.GREEN;
        Color colorC = Color.BLUE;

        double denominator = (pointB.y - pointC.y) * (pointA.x - pointC.x)
                + (pointC.x - pointB.x) * (pointA.y - pointC.y);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                double l1 = ((pointB.y - pointC.y) * (x - pointC.x)
                        + (pointC.x - pointB.x) * (y - pointC.y)) / denominator;
                double l2 = ((pointC.y - pointA.y) * (x - pointC.x)
                        + (pointA.x - pointC.x) * (y - pointC.y)) / denominator;
                double l3 = 1.0 - l1 - l2;

                if (l1 >= 0 && l2 >= 0 && l3 >= 0) {
                    int r = (int) (l1 * colorA.getRed() + l2 * colorB.getRed() + l3 * colorC.getRed());
                    int g = (int) (l1 * colorA.getGreen() + l2 * colorB.getGreen() + l3 * colorC.getGreen());
                    int b = (int) (l1 * colorA.getBlue() + l2 * colorB.getBlue() + l3 * colorC.getBlue());

                    int rgb = new Color(r, g, b).getRGB();
                    image.setRGB(x, y, rgb);
                }
            }
        }

        saveImage(image, fileName, "png");
    }

    public static void fillImage(BufferedImage image, Color color) {
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                image.setRGB(x, y, color.getRGB());
            }
        }
    }

    public static void saveImage(BufferedImage image, String fileName, String fileType) {
        File file = new File(fileName + "." + fileType);
        try {
            ImageIO.write(image, fileType, file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

    

