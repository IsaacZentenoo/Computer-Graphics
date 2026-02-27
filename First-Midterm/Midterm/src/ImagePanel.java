import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class ImagePanel extends JPanel {
    private BufferedImage image; //the image to be displayed on the panel

    public ImagePanel() {
        setBackground(Color.GRAY); // default background color when no image is loaded
    }
    public void setImage(BufferedImage img) {
        this.image = img; // set the new image and repaint the panel to show the updated image
        repaint();
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (image == null) return; // if there is no image, just paint the background and return
        //gets panel size 
        int panelW = getWidth();
        int panelH = getHeight();
        //get img size 
        int imgW = image.getWidth();
        int imgH = image.getHeight();
        
        //here it calculates the scale factor to fit the image inside the panel while maintaining the aspect ratio, then it calculates the size of the image to be drawn and its position to be centered in the panel
        double scale = Math.min(panelW / (double) imgW, panelH / (double) imgH);
        int drawW = (int) Math.round(imgW * scale);
        int drawH = (int) Math.round(imgH * scale);
        //center the image in the panel
        int x = (panelW - drawW) / 2;
        int y = (panelH - drawH) / 2;

        g.drawImage(image, x, y, drawW, drawH, null); //draw the image scaled to fit the panel
        g.setColor(Color.WHITE);
    }
}
    
