import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class CompressedImageFile {
    private CompressedImageFile() {}
    private static final byte[] FILE_SIGNATURE = "ICMP2".getBytes(StandardCharsets.US_ASCII); //helps to avoid confusion with other file types and validates the file format when reading compressed data

    private static final byte VERSION = 1;
    public static final byte MODE_RAW= 0; //stores original file bytes
    public static final byte MODE_BLOCK_AVERAGE = 1; //stores block average

    public static void write(
            File outputFile,
            byte compressionMode,
            int imageWidth,
            int imageHeight,
            int blockSize,
            int originalSizeBytes,
            byte[] payloadData
    ) throws IOException {
        try (DataOutputStream output = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(outputFile)))) {
            writeContainer(output, compressionMode, imageWidth, imageHeight, blockSize, originalSizeBytes, payloadData);
        }
    }

    public static byte[] buildContainer(
            byte compressionMode,
            int imageWidth,
            int imageHeight,
            int blockSize,
            int originalSizeBytes,
            byte[] payloadData
    ) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (DataOutputStream output = new DataOutputStream(new BufferedOutputStream(buffer))) {
            writeContainer(output, compressionMode, imageWidth, imageHeight, blockSize, originalSizeBytes, payloadData);
        }
        return buffer.toByteArray();
    }

    private static void writeContainer(
            DataOutput output,
            byte compressionMode,
            int imageWidth,
            int imageHeight,
            int blockSize,
            int originalSizeBytes,
            byte[] payloadData
    ) throws IOException {
        output.write(FILE_SIGNATURE);
        output.writeByte(VERSION);
        output.writeByte(compressionMode);
        output.writeInt(imageWidth);
        output.writeInt(imageHeight);
        output.writeInt(blockSize);
        output.writeInt(originalSizeBytes);
        output.writeInt(payloadData.length);
        output.write(payloadData);
    }

    public static ContainerData readContainer(File inputFile) throws IOException {
        try (DataInputStream input = new DataInputStream(new BufferedInputStream(new FileInputStream(inputFile)))) {
            byte[] signature = input.readNBytes(FILE_SIGNATURE.length);
            if (!Arrays.equals(signature, FILE_SIGNATURE)) {
                throw new IOException("Invalid compressed image signature");
            }

            byte version = input.readByte();
            if (version != VERSION) {
                throw new IOException("Unsupported compressed image version: " + version);
            }

            byte compressionMode = input.readByte();
            int imageWidth = input.readInt();
            int imageHeight = input.readInt();
            int blockSize = input.readInt();
            int originalFileSize = input.readInt();
            int payloadSize = input.readInt();
            byte[] payloadData = input.readNBytes(payloadSize);

            if (payloadData.length != payloadSize) {
                throw new IOException("Unexpected end of compressed image payload");
            }

            return new ContainerData(
                    compressionMode,
                    imageWidth,
                    imageHeight,
                    blockSize,
                    originalFileSize,
                    payloadData);
        }
    }    
    public record ContainerData(
        byte compressionMode,
        int imageWidth,
        int imageHeight,
        int blockSize,
        int originalFileSize,
        byte[] payloadData
    ) {}
}
