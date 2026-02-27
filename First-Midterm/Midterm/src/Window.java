import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class Window extends JFrame {   //used ai to make the interface of the application
    private final ImagePanel imagePanel = new ImagePanel();
    private final JTextField x1Field = new JTextField("0", 5);
    private final JTextField y1Field = new JTextField("0", 5);
    private final JTextField x2Field = new JTextField("0", 5);
    private final JTextField y2Field = new JTextField("0", 5);

    private final JComboBox<String> rotationBox = new JComboBox<>(new String[]{"90", "180", "270"});
    private final JLabel status = new JLabel("Open an image to start.");

    private final JButton saveBtn = new JButton("Save As");
    private final JButton cropBtn = new JButton("Crop");
    private final JButton invertBtn = new JButton("Invert");
    private final JButton rotateBtn = new JButton("Rotate");

    private ImagesOperations editor;
    private final JPanel controlsTop = new JPanel(new FlowLayout(FlowLayout.LEFT));

    public Window() { // Initialize the window and its components here
        super("Image Editor");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(imagePanel, BorderLayout.CENTER);
        add(buildControls(), BorderLayout.EAST);
        add(status, BorderLayout.SOUTH);

        JButton openBtn = new JButton("Open");
        openBtn.addActionListener(e -> openImage());
        saveBtn.addActionListener(e -> saveImage());
        cropBtn.addActionListener(e -> crop());  //here are the action listeners for the buttons, they call the corresponding methods when clicked
        invertBtn.addActionListener(e -> invert());
        rotateBtn.addActionListener(e -> rotate());

        controlsTop.add(openBtn);
        setOpsEnabled(false);
    }

    private JPanel buildControls() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        controlsTop.add(saveBtn);
        panel.add(controlsTop);

        panel.add(new JLabel(" "));
        panel.add(new JLabel("Rectangle (2 points):"));

        JPanel p1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p1.add(new JLabel("x1:")); p1.add(x1Field);
        p1.add(new JLabel("y1:")); p1.add(y1Field); //here are the text fields for the rectangle coordinates
        panel.add(p1);

        JPanel p2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p2.add(new JLabel("x2:")); p2.add(x2Field); //here are the text fields for the rectangle coordinates
        p2.add(new JLabel("y2:")); p2.add(y2Field);
        panel.add(p2);

        panel.add(new JLabel(" "));
        panel.add(new JLabel("Operations:"));

        JPanel ops1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ops1.add(cropBtn);
        panel.add(ops1);

        JPanel ops2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ops2.add(invertBtn);
        panel.add(ops2);

        JPanel ops3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ops3.add(new JLabel("deg:"));
        ops3.add(rotationBox);
        ops3.add(rotateBtn);
        panel.add(ops3);

        panel.add(Box.createVerticalGlue());
        return panel;
    }
    private void openImage() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            File file = chooser.getSelectedFile();
            BufferedImage img = ImageIO.read(file);
            if (img == null) throw new IllegalArgumentException("Unsupported file."); // Check if the file is a valid image

            editor = new ImagesOperations(img);
            imagePanel.setImage(editor.getCurrentImage());

            status.setText("Loaded: " + file.getName() + " (" + img.getWidth() + "x" + img.getHeight() + ")");
            setOpsEnabled(true);
        } catch (Exception ex) { // If there is an error  show an error message
            status.setText("Open error: " + ex.getMessage());
            setOpsEnabled(false);
        }
    }
    private void saveImage() { // save the current image to a file chosen by the user
        if (editor == null) return;

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("output.png")); // here it sets a default file name and extension for saving
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return; 

        try {
            File file = chooser.getSelectedFile();
            String name = file.getName().toLowerCase();
            String format = (name.endsWith(".jpg") || name.endsWith(".jpeg")) ? "jpg" : "png";

            ImageIO.write(editor.getCurrentImage(), format, file);
            status.setText("Saved: " + file.getName());
        } catch (Exception ex) {
            status.setText("Save error: " + ex.getMessage());
        }
    }
    private void crop() {
        if (editor == null) return;

        try {
            RectangleRegion r = readRegion(); // Read the rectangle coordinates from the text fields and create a RectangleRegion object 
            editor.applyOperation(new ImagesOperations.CropImageOperation(r));
            imagePanel.setImage(editor.getCurrentImage());
            status.setText("Crop applied.");
        } catch (Exception ex) {
            status.setText("Crop error: " + ex.getMessage());
        }
    }
    private void invert() { // Invert the colors of the selected region
        if (editor == null) return; 

        try {
            RectangleRegion r = readRegion();
            editor.applyOperation(new ImagesOperations.InvertRegionOperation(r));
            imagePanel.setImage(editor.getCurrentImage());
            status.setText("Invert applied.");   //here it applies the invert operation to the current image and updates the image panel and status message
        } catch (Exception ex) {
            status.setText("Invert error: " + ex.getMessage());
        }
    }
    private void rotate() { // Rotate the selected region by the specified degrees
        if (editor == null) return;

        try {
            RectangleRegion r = readRegion();
            int deg = Integer.parseInt(rotationBox.getSelectedItem().toString());
            editor.applyOperation(new ImagesOperations.RotateRegionOperation(r, deg));
            imagePanel.setImage(editor.getCurrentImage());
            status.setText("Rotate " + deg + "° applied."); //here it applies the rotate operation to the current image and updates the image panel and status message
        } catch (Exception ex) {
            status.setText("Rotate error: " + ex.getMessage());
        }
    }
     private RectangleRegion readRegion() { // Read the rectangle coordinates from the text fields and create a rectangle region object
        int x1 = Integer.parseInt(x1Field.getText().trim());
        int y1 = Integer.parseInt(y1Field.getText().trim());
        int x2 = Integer.parseInt(x2Field.getText().trim());
        int y2 = Integer.parseInt(y2Field.getText().trim());
        return RectangleRegion.fromTwoPoints(x1, y1, x2, y2);
    }

    private void setOpsEnabled(boolean enabled) { //here are the enabling/disabling of the buttons that need an image loaded.
        saveBtn.setEnabled(enabled);
        cropBtn.setEnabled(enabled);
        invertBtn.setEnabled(enabled);
        rotateBtn.setEnabled(enabled); 
        rotationBox.setEnabled(enabled);
    }
}
       



