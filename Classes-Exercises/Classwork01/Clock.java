import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Clock {
    public static void main(String[] args) {
        final int width = 400;
        final int height = 300;

        final int cx = width / 2;
        final int cy = height / 2;
        final int radius = (int) (Math.min(width, height) / 3.0);

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, width, height);

        g.setColor(Color.WHITE);

        int diameter = radius * 2;
        g.drawOval(cx - radius, cy - radius, diameter, diameter);

        for (int i = 0; i < 12; i++) {
            double angle = Math.toRadians(i * 30 - 90);
            int x = (int) (cx + Math.cos(angle) * (radius - 12));
            int y = (int) (cy + Math.sin(angle) * (radius - 12));
            g.fillOval(x - 2, y - 2, 4, 4);
        }
        int hour = 10;
        int minute = 5;
        double hourAngle = (hour % 12) * 30 + (minute ) * 0.5;
        double minuteAngle = minute * 6;
        
        drawHand(g, cx, cy, radius - 35, minuteAngle);
        drawHand(g, cx, cy, radius - 70, hourAngle);

        File outputImage = new File("image.jpg");
        try {
            ImageIO.write(image, "jpg", outputImage);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void drawHand(Graphics2D g, int cx, int cy, int length, double degrees) {
        double angle = Math.toRadians(degrees - 90);
        int x2 = (int) (cx + Math.cos(angle) * length);
        int y2 = (int) (cy + Math.sin(angle) * length);
        g.drawLine(cx, cy, x2, y2);
    }
}
