import java.io.File;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class ImageService {
        // creates a fallback intro image with the given text, using a predefined background and text color, and saves it to the specified work directory
    public String makeFallbackIntroImage(String text, String workDir) {
        String path = workDir + "/intro_fallback.png";
        makeTextImage("Travel Memories", text, path, new Color(25, 35, 70), Color.WHITE);
        return path;
    }
    // creates an image with the given title and text, using the specified background and text colors, and saves it to the specified output path
    public String makeTextImage(String title, String text, String outputPath, Color background, Color textColor) {
        try {
            File outputFile = new File(outputPath);
            File parent = outputFile.getParentFile();
            // ensure the parent directory exists before trying to save the image
            if (parent != null) {
                parent.mkdirs();
            }
            //size of the generated image 
            int width = 1080;
            int height = 1920;

            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = image.createGraphics();

            graphics.setColor(background);
            graphics.fillRect(0, 0, width, height);

            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            graphics.setColor(textColor);
            graphics.setFont(new Font("Arial", Font.BOLD, 72));
            drawCentered(graphics, title, 170, width);

            graphics.setFont(new Font("Arial", Font.PLAIN, 42));
            drawParagraph(graphics, text, 120, 500, 840, 65);

            graphics.dispose();
            // saves the image 
            ImageIO.write(image, "png", outputFile);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private void drawCentered(Graphics2D graphics, String text, int y, int width) {
        FontMetrics metrics = graphics.getFontMetrics();
        int x = (width - metrics.stringWidth(text)) / 2;
        graphics.drawString(text, x, y);
    }

    private void drawParagraph(Graphics2D graphics, String text, int x, int y, int maxWidth, int lineHeight) {
        FontMetrics metrics = graphics.getFontMetrics();
        String[] words = text.split(" ");
        String line = "";

        for (String word : words) {
            String test = line + word + " ";
            if (metrics.stringWidth(test) > maxWidth) {
                graphics.drawString(line, x, y);
                y += lineHeight;
                line = word + " ";
            } else {
                line = test;
            }
        }

        if (!line.isEmpty()) {
            graphics.drawString(line, x, y);
        }
    }
}

