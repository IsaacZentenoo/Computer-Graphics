public class PolartoCartesian {
    private double radius;
    private double angle;
    public PolartoCartesian(double radius,double angle) {
        this.radius = radius;
        this.angle = angle;
    }
    private double toRadians(double angle) {
        return Math.toRadians(angle);
    }
    public double getXCoordinate() {
        return radius * Math.cos(toRadians(angle));
    }
    public double getYCoordinate() {
        return radius * Math.sin(toRadians(angle));
    }
    public void displayCoordinates() {
        System.out.printf("Cartesian Coordinates: (%.2f, %.2f)%n", getXCoordinate(), getYCoordinate());
    }
}
