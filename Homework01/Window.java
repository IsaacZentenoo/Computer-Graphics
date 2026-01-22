import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

public class Window extends JFrame {
   public JPanel Screen;

    public Window() {
        this.setTitle("Area & Perimeter Calculator");
        this.setSize(450, 450);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setLayout(new BorderLayout());
        components();
    }
      private void components(){
       Screen = new JPanel();
       Screen.setLayout(null);
       this.add(Screen, BorderLayout.CENTER);
       label();
       buttons();
       
    }
    private void label(){
            JPanel header = new JPanel();
            JLabel label = new JLabel("Choose a shape to calculate area and perimeter");
            label.setForeground(Color.BLUE);
            label.setFont(new Font("SansSerif", Font.BOLD, 15));
            header.add(label);
            this.add(header, BorderLayout.NORTH);
    }
    private void buttons(){ 
        JButton button1 = new JButton();
        JButton button2 = new JButton();
        JButton button3 = new JButton();
        JButton button4 = new JButton();
        JButton button5 = new JButton();    
        JButton button6 = new JButton();
        JButton button7 = new JButton();
        JButton button8 = new JButton();
        button1.setBounds(50, 20, 150, 50);
        button1.setText("Square");
        button1.setBackground(Color.LIGHT_GRAY);
        button1.addActionListener(e -> SquareCalculation());
        button2.setBounds(50, 70, 150, 50);
        button2.setText("Rectangle");
        button2.setBackground(Color.LIGHT_GRAY);
        button2.addActionListener(e -> RectangleCalculation());
        button3.setBounds(50, 120, 150, 50);
        button3.setText("Triangle");
        button3.setBackground(Color.LIGHT_GRAY);
        button3.addActionListener(e -> TriangleCalculation());
        button4.setBounds(50, 170, 150, 50);
        button4.setText("Circle");
        button4.setBackground(Color.LIGHT_GRAY);
        button4.addActionListener(e -> CircleCalculation());
        button5.setBounds(50, 220, 150, 50);
        button5.setText("Regular Pentagon");
        button5.setBackground(Color.LIGHT_GRAY);
        button5.addActionListener(e -> PentagonCalculation());
        button6.setBounds(50, 270, 150, 50);
        button6.setText("Pentagram");
        button6.addActionListener(e -> PentagramCalculation());
        button7.setBounds(50, 320, 150, 50);
        button7.setText("Semi-circle");
        button7.addActionListener(e -> SemiCircleCalculation());
        button8.setBounds(220, 20, 150, 50);
        button8.setText("Exit");
        button8.setBackground(Color.RED);
        button8.addActionListener(e -> System.exit(0));
        Screen.add(button1);
        Screen.add(button2);
        Screen.add(button3);
        Screen.add(button4);    
        Screen.add(button5);
        Screen.add(button6);
        Screen.add(button7);
        Screen.add(button8);    
    }
    private void SquareCalculation() {
        String input = JOptionPane.showInputDialog(this, "Enter the square side length:");
        if (input == null || input.isBlank()) {
            return;
        }
        try {
            double side = Double.parseDouble(input.trim());
            double area = side * side;
            double perimeter = 4 * side;

            JOptionPane.showMessageDialog(
                this,
                String.format("Area: %.2f\nPerimeter: %.2f", area, perimeter),
                "Square",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid number.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    private void RectangleCalculation() {
        String length = JOptionPane.showInputDialog(this, "Enter the rectangle length:");
        String width = JOptionPane.showInputDialog(this, "Enter the rectangle width:");
        if (length == null || length.isBlank() || width == null || width.isBlank()) {
            return;
    }
    try {
        double l = Double.parseDouble(length.trim());
        double w = Double.parseDouble(width.trim());
        double area = l * w;
        double perimeter = l+w+l+w;

        JOptionPane.showMessageDialog(
            this,
            String.format("Area: %.2f\nPerimeter: %.2f", area, perimeter),
            "Rectangle",
            JOptionPane.INFORMATION_MESSAGE
        );
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Please enter valid numbers.",
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    }
    private void TriangleCalculation() {
        String side = JOptionPane.showInputDialog(this, "Enter the triangle side length:");
        String base = JOptionPane.showInputDialog(this, "Enter the triangle base:");
        String height = JOptionPane.showInputDialog(this, "Enter the triangle height:");
        if (base == null || base.isBlank() || height == null || height.isBlank()) {
            return;
    }
    try {
        double b = Double.parseDouble(base.trim());
        double s = Double.parseDouble(side.trim());
        double h = Double.parseDouble(height.trim());
        double area = b * h / 2;
        double perimeter = s + s + s;

        JOptionPane.showMessageDialog(
            this,
            String.format("Area: %.2f\nPerimeter: %.2f", area, perimeter),
            "Triangle",
            JOptionPane.INFORMATION_MESSAGE
        );
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Please enter valid numbers.",
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    }
    private void CircleCalculation() {
        String radius = JOptionPane.showInputDialog(this, "Enter the circle radius:");  
        if (radius == null || radius.isBlank()) {
            return;
    }
    try {
        double r = Double.parseDouble(radius.trim());
        
        double area = 3.1416* r * r;
        double perimeter = 2 * 3.1416 * r;

        JOptionPane.showMessageDialog(
            this,
            String.format("Area: %.2f\nPerimeter: %.2f", area, perimeter),
            "Circle",
            JOptionPane.INFORMATION_MESSAGE
        );
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Please enter valid numbers.",
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    }
    private void PentagonCalculation() {
        String side = JOptionPane.showInputDialog(this, "Enter the pentagon side length:");
        String apothem = JOptionPane.showInputDialog(this, "Enter the pentagon apothem length:");
        if (side == null || side.isBlank()) {
            return;
    }
    try{
        double s = Double.parseDouble(side.trim());
        double a = Double.parseDouble(apothem.trim());
        double area = a * (5 * s) / 2;
        double perimeter = 5 * s;

        JOptionPane.showMessageDialog(
            this,
            String.format("Area: %.2f\nPerimeter: %.2f", area, perimeter),
            "Regular Pentagon",
            JOptionPane.INFORMATION_MESSAGE
        );
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Please enter a valid number.",
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
    }
    private void PentagramCalculation() {
        String side = JOptionPane.showInputDialog(this, "Enter the pentagram side length:");
        if (side == null || side.isBlank()) {
            return;
        }
   try {
        double s = Double.parseDouble(side.trim());
    
            JOptionPane.showMessageDialog(
                this,
                "Side length must be bigger than 0",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );

        double phi = (1.0 + Math.sqrt(5.0)) / 2.0;
        double perimeter = 5.0 * s;
        double area = (5.0 * s * s) / (4.0 * phi);

        JOptionPane.showMessageDialog(
            this,
            String.format("Area: %.2f\nPerimeter: %.2f", area, perimeter),
            "Pentagram",
            JOptionPane.INFORMATION_MESSAGE
        );
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Please enter a valid number.",
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
    }
    
    private void SemiCircleCalculation() {
       String radius = JOptionPane.showInputDialog(this, "Enter the circle radius:");  
        if (radius == null || radius.isBlank()) {
            return;
    }
    try {
        double r = Double.parseDouble(radius.trim());
        
        double area = (3.1416* r * r)/2;
        double perimeter = 3.1416 * r + 2 * r;

        JOptionPane.showMessageDialog(
            this,
            String.format("Area: %.2f\nPerimeter: %.2f", area, perimeter),
            "Circle",
            JOptionPane.INFORMATION_MESSAGE
        );
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Please enter valid numbers.",
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
}
