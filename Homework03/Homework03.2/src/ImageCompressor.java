import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public interface ImageCompressor {
    void compress(File inputFile, File outputCompressFile) throws IOException;
    BufferedImage decompress(File inputCompressFile) throws IOException;
}