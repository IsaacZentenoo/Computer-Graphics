import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public final class App {
    private App() {}

    public static void main(String[] args) {
        try {
            ImageCompressor compressor = new BlockAverageCodec(8); //divided into 8x8 blocks for compression

            File inputImageFile = new File("images/input.jpg"); //input image file
            File compressedFile = new File("images/output.icmp"); //file to store compressed data
            File decompressedFile = new File("images/result.png"); //file to store decompressed image

            compressor.compress(inputImageFile, compressedFile);
            BufferedImage decompressedImage = compressor.decompress(compressedFile);
            ImageIO.write(decompressedImage, "png", decompressedFile);

            System.out.println("Compression completed.");
        } catch (IOException e) {
            System.err.println("Error during compression/decompression: " + e.getMessage());
        }
    }
}
