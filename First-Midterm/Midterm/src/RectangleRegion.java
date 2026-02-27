public final class RectangleRegion{
    //here are the values that describe a rectangle region
    public final int x;
    public final int y;
    public final int width;
    public final int height;

    public RectangleRegion(int x, int y, int width, int height) { //creates a rectangle with position and size 
        if (width < 0 || height < 0) throw new IllegalArgumentException("width/height must be >= 0"); //rectangle cannot have negative width or height
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }
    public static RectangleRegion fromTwoPoints(int x1, int y1, int x2, int y2) { //method that creates a rectangle from two points
        int left = Math.min(x1, x2);
        int top = Math.min(y1, y2); 
        int right = Math.max(x1, x2);
        int bottom = Math.max(y1, y2);

        return new RectangleRegion(left, top, (right - left) + 1, (bottom - top) + 1); //the +1 is because the rectangle includes both points, so we need to add 1 to the width and height
    }
    public RectangleRegion fitInsideImage(int imageWidth, int imageHeight) { //method that makes sure the rectangle fits inside the image, 
        int safeX = limit(x, 0, Math.max(0, imageWidth - 1));
        int safeY = limit(y, 0, Math.max(0, imageHeight - 1));
        int safeW = limit(width, 0, imageWidth - safeX);  
        int safeH = limit(height, 0, imageHeight - safeY);

        return new RectangleRegion(safeX, safeY, safeW, safeH);
    }

    public boolean isEmpty() { // a rectangle is empty if its width or height is zero or negative
        return width <= 0 || height <= 0;
    }
    private static int limit(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ") " + width + "x" + height;
    }
}

