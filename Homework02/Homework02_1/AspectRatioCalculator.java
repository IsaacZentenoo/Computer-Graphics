public class AspectRatioCalculator  {
    private int width;
    private int height;

    public AspectRatioCalculator(int width, int height) {
        this.width = width;
        this.height = height;
    }
    private int gcd(int a, int b) {
        if (b == 0) {
            return a;
        }
        return gcd(b, a % b);
    }
    public String getAspectRatio() {
        int divisor = gcd(width, height);
        int ratioWidth = width / divisor;
        int ratioHeight = height / divisor;
        return ratioWidth + ":" + ratioHeight;
    }
    public void displayAspectRatio() {
        System.out.println("Aspect Ratio: " + getAspectRatio());
    }
}
