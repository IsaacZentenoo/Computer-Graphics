import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class BlockAverageCodec implements ImageCompressor {

    private final int blockSize;

        public BlockAverageCodec(int blockSize) {
                if (blockSize <= 0) { 
                        throw new IllegalArgumentException("Block size must be positive");
                }
                this.blockSize = blockSize;  //here validates block size is positive
        }

        @Override
        public void compress(File inputFile, File outputCompressFile) throws IOException {
                byte[] originalImageBytes = readFileBytes(inputFile);
                BufferedImage image = ImageIO.read(new ByteArrayInputStream(originalImageBytes));
                if (image == null) {
                        throw new IOException("Unable to decode input image: " + inputFile);
                }

                int imageWidth = image.getWidth();
                int imageHeight = image.getHeight();

                byte[] blockAverage = computeBlockAverages(image);

                byte[] compressedBytes = CompressedImageFile.buildContainer( //compressed container 
                                CompressedImageFile.MODE_BLOCK_AVERAGE,
                                imageWidth,
                                imageHeight,
                                blockSize,
                                originalImageBytes.length,
                                blockAverage
                );

                if (compressedBytes.length <= originalImageBytes.length) {
                        writeFileBytes(outputCompressFile, compressedBytes); // never bigger rule
                } else {
                        byte[] rawContainer = CompressedImageFile.buildContainer(
                                        CompressedImageFile.MODE_RAW,
                                        imageWidth,
                                        imageHeight,
                                        0,
                                        originalImageBytes.length,
                                        originalImageBytes
                        );
                        writeFileBytes(outputCompressFile, rawContainer);
                }
        }

        @Override
        public BufferedImage decompress(File inputCompressFile) throws IOException { //reads compressed container 
                CompressedImageFile.ContainerData containerData = CompressedImageFile.readContainer(inputCompressFile);

                if (containerData.compressionMode() == CompressedImageFile.MODE_RAW) {
                        BufferedImage rawImage = ImageIO.read(new ByteArrayInputStream(containerData.payloadData()));
                        if (rawImage == null) {
                                throw new IOException("Unable to decode raw image payload");
                        }
                        return rawImage;
                }

                if (containerData.blockSize() <= 0) { //validate block size
                        throw new IOException("Invalid block size in compressed data");
                }

                validatePayloadLength(
                                containerData.payloadData(),
                                containerData.imageWidth(),
                                containerData.imageHeight(),
                                containerData.blockSize());

                return rebuildImageFromBlocks( //here rebuilds image from block averages
                                containerData.payloadData(),
                                containerData.imageWidth(),
                                containerData.imageHeight(),
                                containerData.blockSize());
        }

        private byte[] computeBlockAverages(BufferedImage image) {
                int imageWidth = image.getWidth(); //number of blocks across and down, and prepares byte array for block averages
                int imageHeight = image.getHeight();
                int blocksAcross = (imageWidth + blockSize - 1) / blockSize;
                int blocksDown = (imageHeight + blockSize - 1) / blockSize;
                byte[] resultData = new byte[blocksAcross * blocksDown * 3];
                int index = 0;

                for (int blockRow = 0; blockRow < blocksDown; blockRow++) {
                        for (int blockCol = 0; blockCol < blocksAcross; blockCol++) {
                                long sumRed = 0;
                                long sumGreen = 0;
                                long sumBlue = 0;
                                int pixelCount = 0;

                                for (int y = blockRow * blockSize; y < (blockRow + 1) * blockSize && y < imageHeight; y++) {
                                        for (int x = blockCol * blockSize; x < (blockCol + 1) * blockSize && x < imageWidth; x++) {
                                                int pixelColor = image.getRGB(x, y);
                                                sumRed += (pixelColor >> 16) & 255;
                                                sumGreen += (pixelColor >> 8) & 255;
                                                sumBlue += pixelColor & 255;
                                                pixelCount++;
                                        }
                                }
                                //store average color for the block
                                resultData[index++] = (byte) (sumRed / pixelCount);
                                resultData[index++] = (byte) (sumGreen / pixelCount);
                                resultData[index++] = (byte) (sumBlue / pixelCount);
                        }
                }
                return resultData;
        }

        private BufferedImage rebuildImageFromBlocks(byte[] blockData, int imageWidth, int imageHeight, int blockSize) {
                BufferedImage outputImage = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
                int blocksAcross = (imageWidth + blockSize - 1) / blockSize;
                int index = 0;

                for (int blockRow = 0; blockRow < (imageHeight + blockSize - 1) / blockSize; blockRow++) {
                        for (int blockCol = 0; blockCol < blocksAcross; blockCol++) {
                                int red = blockData[index++] & 255;
                                int green = blockData[index++] & 255;
                                int blue = blockData[index++] & 255;
                                int pixelColor = (255 << 24) | (red << 16) | (green << 8) | blue;

                                // Fill the block area with the same average color
                                for (int y = blockRow * blockSize; y < (blockRow + 1) * blockSize && y < imageHeight; y++) {
                                        for (int x = blockCol * blockSize; x < (blockCol + 1) * blockSize && x < imageWidth; x++) {
                                                outputImage.setRGB(x, y, pixelColor);
                                        }
                                }
                        }
                }
                return outputImage;
        }

        private static byte[] readFileBytes(File file) throws IOException {
                return Files.readAllBytes(file.toPath());
        }

        private static void writeFileBytes(File file, byte[] data) throws IOException {
                Files.write(file.toPath(), data);
        }

        private static void validatePayloadLength(byte[] blockData, int imageWidth, int imageHeight, int blockSize) throws IOException {
                int blocksAcross = (imageWidth + blockSize - 1) / blockSize;
                int blocksDown = (imageHeight + blockSize - 1) / blockSize;
                int expectedLength = blocksAcross * blocksDown * 3;
                if (blockData.length != expectedLength) {
                        throw new IOException("Corrupted block payload: expected " + expectedLength + " bytes but found " + blockData.length);
                }
        }
}