import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;

public class VideoService {

    private CommandRunner commandRunner;

    public VideoService() {
        commandRunner = new CommandRunner();
    }
     // creates a video clip from a single image and an audio file, applying portrait filters based on rotation metadata
    public void makeImageClipWithAudio(String imagePath, String audioPath, String outputPath) {
        String command = // use ffmpeg to create a video from the image and audio, applying filters to make it portrait oriented
                "ffmpeg -y -loop 1 -i \"" + imagePath + "\" -i \"" + audioPath + "\" " +
                "-vf \"" + makePortraitFilter(0) + "\" " +
                "-c:v libx264 -c:a aac -pix_fmt yuv420p -shortest \"" + outputPath + "\"";

        commandRunner.RunCommand(command);
    }
    // creates a video clip from a video file and an audio file, applying portrait filters based on rotation metadata
    public void makeVideoClipWithAudio(String videoPath, String audioPath, int rotation, String outputPath) {
        String command = "ffmpeg -y " + "-i \"" + videoPath + "\" " + "-i \"" + audioPath + "\" " + "-vf \"" + makePortraitFilter(rotation) + "\" "
            + "-map 0:v:0 "    
            + "-map 1:a:0 "
            + "-c:v libx264 "
            + "-c:a aac "
            + "-b:a 192k "
            + "-pix_fmt yuv420p "
            + "-shortest \""
            + outputPath + "\"";

        commandRunner.RunCommand(command);
    }
    // joins multiple video clips into a single output video using ffmpeg 
    public void joinClips(ArrayList<String> clipPaths, String outputPath, String workDir) {
        try {
            new File(workDir).mkdirs();

            File outputFile = new File(outputPath);
            File outputParent = outputFile.getParentFile();
            if (outputParent != null) {
                outputParent.mkdirs();
            }

            String listPath = workDir + "/list.txt";
            PrintWriter writer = new PrintWriter(new FileWriter(listPath));
            for (String clipPath : clipPaths) {
                File clipFile = new File(clipPath);
                writer.println("file '" + clipFile.getAbsolutePath() + "'");
            }
            writer.close();
            String command = "ffmpeg -y -f concat -safe 0 " + "-i \"" + listPath + "\" " + "-c:v libx264 " + "-c:a aac " + "-b:a 192k "+ "-pix_fmt yuv420p \"" + outputPath + "\"";
            commandRunner.RunCommand(command);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }    // generates the appropriate ffmpeg filter string to make a video portrait oriented based on its rotation metadata
    private String makePortraitFilter(int rotation) {
        String rotate = "";
        if (rotation == 90) {
        rotate = "transpose=1,";
            } else if (rotation == 180) {
                rotate = "transpose=1,transpose=1,";
                    } else if (rotation == 270) {
                        rotate = "transpose=2,";
                    }
            return rotate + "scale=1080:1920:force_original_aspect_ratio=increase," + "crop=1080:1920";
    }
}