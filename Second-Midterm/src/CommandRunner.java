import java.io.BufferedReader;
import java.io.InputStreamReader;
public class CommandRunner {
    // method to run a command in the terminal and capture its output as a string, which can be used to read metadata from media files or check for the presence of ffmpeg and exiftool
    public String RunCommand(String command){
        StringBuilder output = new StringBuilder();
        try { // build the appropriate process builder based on the operating system and execute the command, capturing its output and returning it as a string
            ProcessBuilder processBuilder = buildProcess(command);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            // read the output of the command line by line and append it to the output string builder, which will be returned at the end of the method
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            reader.close();
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return output.toString();
}
// helper method to build a processBuilder object with the appropriate shell command based on the operating system, allowing the RunCommand method to execute commands in a cross-platform way
    private ProcessBuilder buildProcess(String command){
        String os = System.getProperty("os.name").toLowerCase();
        // if the operating system is Windows, use cmd.exe to run the command
        if (os.contains("win")) {
            return new ProcessBuilder("cmd.exe", "/c", command);
        } else {
            return new ProcessBuilder("/bin/bash", "-c", command);
        }
    }
}
