public class CartesiantoPolar {
    private double x;
    private double y;
    public CartesiantoPolar(double x, double y) {
        this.x = x;
        this.y = y;
    }
    public double getRadius() {
        return Math.sqrt(x * x + y * y);
    }
    public double getAngleInDegrees() {
        return Math.toDegrees(Math.atan2(y, x));
    }
    public void displayCoordinates() {
        System.out.printf("Polar Coordinates: (Radius: %.2f, Angle: %.2f degrees)%n", getRadius(), getAngleInDegrees());
    }
}