import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    System.out.println("Choose an option:");
    System.out.println("1. Convert Polar to Cartesian Coordinates");
    System.out.println("2. Convert Cartesian to Polar Coordinates");
    System.out.println("3. Exit");
    int option = scanner.nextInt();
    switch (option) {
    case 1:
        option = 1;
        System.out.print("Enter radius: ");
        double radius = scanner.nextDouble();
        System.out.println("Enter the angle in degrees: ");
        double angle = scanner.nextDouble();
        PolartoCartesian polarConverter = new PolartoCartesian(radius, angle);
        polarConverter.displayCoordinates();
    break;
    case 2:
        option = 2;
        System.out.print("Enter x coordinate: ");
        double x = scanner.nextDouble();
        System.out.print("Enter y coordinate: ");
        double y = scanner.nextDouble();
        CartesiantoPolar cartesianConverter = new CartesiantoPolar(x, y);
        cartesianConverter.displayCoordinates();
    break;
    case 3:
        System.out.println("Thank you for using the program");
        scanner.close();
        return;
    default:
        System.out.println("Invalid option selected.");
        scanner.close();
        return;
    }
    scanner.close();
}
}