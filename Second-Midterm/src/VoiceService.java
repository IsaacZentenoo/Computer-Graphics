import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;

public class VoiceService { // Handles text-to-speech generation using OpenAI API with a local fallback
    private CommandRunner commandRunner;
    private String apiKey;

    public VoiceService(String apiKey) { // Initialize CommandRunner and store API key for OpenAI TTS
        this.commandRunner = new CommandRunner(); 
        this.apiKey = apiKey;
    }
     
    //method to generate audio from text 
    public String makeAudio(String text, String baseName, String workDir) {
        try {
            new File(workDir).mkdirs();

            String mp3Path = workDir + "/" + baseName + ".mp3";
            String wavPath = workDir + "/" + baseName + ".wav";

            // try openai tts first
            boolean openAiSuccess = generateOpenAiSpeechMp3(text, baseName, workDir, mp3Path);
            if (openAiSuccess) {
                normalizeToWav(mp3Path, wavPath);
                if (new File(wavPath).exists() && new File(wavPath).length() > 100) {
                    System.out.println("[VoiceService] OpenAI voice generated for: " + baseName);
                    return wavPath;
                }
                System.out.println("[VoiceService] OpenAI MP3 generated for: " + baseName);
                return mp3Path;
            }
            // fallback to local tts if openai fails
            System.out.println("[VoiceService] OpenAI TTS unavailable, using local voice fallback for: " + baseName);
            boolean localSuccess = generateLocalSpeechWav(text, baseName, workDir, wavPath);
            if (localSuccess) {
                return wavPath;
            }
            // if both fail, return silence
            return makeSilence(wavPath, workDir);

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
 // generates speech using OpenAI TTS API and saves as MP3
    private boolean generateOpenAiSpeechMp3(String text, String baseName, String workDir, String mp3Path) {
        try {
            if (apiKey == null || apiKey.trim().isEmpty()) {
                return false;
            }

            String safeText = text.replace("\\", "\\\\").replace("\"", "\\\"");
            String json = "{\n"
                    + "  \"model\": \"tts-1\",\n"
                    + "  \"input\": \"" + safeText + "\",\n"
                    + "  \"voice\": \"nova\"\n"
                    + "}";

            String requestPath = workDir + "/" + baseName + "_tts_request.json";
            FileWriter writer = new FileWriter(requestPath);
            writer.write(json);
            writer.close();
 // make the API call using curl and save the output MP3, then check if it looks valid
            String curlCommand = "curl -s -X POST "
                    + "\"https://api.openai.com/v1/audio/speech\" "
                    + "-H \"Authorization: Bearer " + apiKey + "\" "
                    + "-H \"Content-Type: application/json\" "
                    + "-d @\"" + requestPath + "\" "
                    + "-o \"" + mp3Path + "\"";

            commandRunner.RunCommand(curlCommand);
            File mp3File = new File(mp3Path);
            if (!mp3File.exists() || mp3File.length() < 100) {
                return false;
            }

            if (looksLikeJson(mp3File)) {
                return false;
            }

            return true;
        } catch (Exception e) {
            return false;
        }
    }
 // checks if the generated MP3 file is actually an error message in JSON format instead of valid audio
    private boolean looksLikeJson(File file) {
        try (FileInputStream inputStream = new FileInputStream(file)) {
            int first;
            do {
                first = inputStream.read();
            } while (first != -1 && Character.isWhitespace((char) first));

            return first == '{' || first == '[';
        } catch (Exception e) {
            return true;
        }
    }
     // generates speech using the local 'say' command on macOS and normalizes it to WAV format
    private boolean generateLocalSpeechWav(String text, String baseName, String workDir, String wavPath) {
        try {
            String aiffPath = workDir + "/" + baseName + "_local.aiff";
            String safeText = text.replace("\"", "\\\"");
            String sayCommand = "say -o \"" + aiffPath + "\" \"" + safeText + "\"";
            commandRunner.RunCommand(sayCommand);

            File aiffFile = new File(aiffPath);
            if (!aiffFile.exists() || aiffFile.length() < 100) {
                return false;
            }

            normalizeToWav(aiffPath, wavPath);
            return new File(wavPath).exists() && new File(wavPath).length() > 100;
        } catch (Exception e) {
            return false;
        }
    }
    //converts the generated MP3 or AIFF audio to WAV format with normalization using ffmpeg
    private void normalizeToWav(String inputPath, String wavPath) {
        String ffmpegCommand = "ffmpeg -y -i \"" + inputPath + "\" "
                + "-af \"loudnorm=I=-15:TP=-1.5:LRA=7\" \""
                + wavPath + "\"";
        commandRunner.RunCommand(ffmpegCommand);
    }

    private String makeSilence(String wavPath, String workDir) {
        try {
            String cmd = "ffmpeg -y -f lavfi -i anullsrc=r=44100:cl=mono -t 3 \"" + wavPath + "\"";
            commandRunner.RunCommand(cmd);
            return wavPath;
        } catch (Exception e) {
            return "";
        }
    }
}