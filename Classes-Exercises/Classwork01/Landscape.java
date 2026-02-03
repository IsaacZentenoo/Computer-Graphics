import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Landscape {
    public static void main(String[] args) {

        final int width = 400;
        final int height = 300;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height); //Background

        g.setColor(Color.GREEN); //Grass 
        int groundY = height - 80;

        for (int x = 0; x < width; x++) {
            double wave = 20 * Math.sin(2 * Math.PI * 6 * x / width);
            int y = (int) (groundY + wave);
            g.drawLine(x, y, x, height);
        }
        g.setColor(Color.YELLOW); //Sun
        int sunX = 100;
        int sunY = 80;
        int sunRadius = 40;

        g.fillOval(sunX - sunRadius, sunY - sunRadius, sunRadius * 2, sunRadius * 2);
        g.setColor(Color.RED);
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45);

            int x1 = (int) (sunX + Math.cos(angle) * sunRadius);
            int y1 = (int) (sunY + Math.sin(angle) * sunRadius);

            int x2 = (int) (sunX + Math.cos(angle) * (sunRadius + 25));
            int y2 = (int) (sunY + Math.sin(angle) * (sunRadius + 25));

            g.drawLine(x1, y1, x2, y2);
        }
        g.dispose();

        try {
            ImageIO.write(image, "jpg", new File("image.jpg"));
            System.out.println("Saved image.jpg");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
