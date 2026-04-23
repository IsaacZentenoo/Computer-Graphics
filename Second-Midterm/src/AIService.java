import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;

public class AIService {
    private String ApiKey;
    private CommandRunner CommandRunner;
    private String lastTextError;
    private String lastImageError;
    // constructor to initialize the AIService with the provided OpenAI API key and set up the CommandRunner for executing shell commands, as well as initializing variables to store the last text and image generation errors for debugging purposes
    public AIService(String ApiKey) {
        this.ApiKey = ApiKey;
        this.CommandRunner = new CommandRunner();
        this.lastTextError = "";
        this.lastImageError = "";
    }

    public AIService() {
        this.ApiKey = "";
        this.CommandRunner = new CommandRunner();
        this.lastTextError = "";
        this.lastImageError = "";
    }

    public boolean hasApiKey() {
        return ApiKey != null && !ApiKey.trim().isEmpty();
    }

    public String getLastTextError() {
        return lastTextError;
    }

    public String getLastImageError() {
        return lastImageError;
    }
    // here is the method for the intro text and its prompt, which asks the AI to write a short warm intro sentence for a vertical travel memories video based on the total number of photos and videos and the provided context, with specific rules for the output format, and includes a fallback default sentence if the AI response is empty or generic
    public String makeIntroText(int totalFiles, String context, String workDir) {
        String prompt = "Write one short warm intro sentence for a vertical travel memories video made from "
                + totalFiles
                + " photos and videos. Context: " + context + " "
                + "Rules: one sentence only, emotional, concrete, under 25 words, no hashtags, no quotes.";
        // call the helper method to send the prompt to the AI and get the generated text, and if the response is empty or a generic fallback, return a default intro sentence instead to ensure that the video always has an engaging introduction even if the AI fails to generate a specific one based on the input
        String text = askAIText(prompt, "intro_text", workDir);
        if (text.isEmpty() || text.equals("A special moment from this journey.")) {
            return "A journey of moments, places, and memories begins here.";
        }
        return text;
    }

    // method to generate a description for a media file by first checking if the OpenAI API key is available, and if so, trying to use the vision capabilities of the API to analyze the media file and generate a description based on its content and metadata, with specific prompts for images and videos, and if any step fails or returns an empty response, falling back to generating a description based solely on the metadata of the media file, and if that also fails, returning a generic fallback description to ensure that every media file has some form of narration in the video
public String makeDescription(MediaFile mediaFile, String workDir) {
    try {
        if (!hasApiKey()) {
            lastTextError = "OPENAI_API_KEY is missing.";
            return fallbackDescription(mediaFile);
        }

        new File(workDir).mkdirs();
        String fileName = "desc_" + cleanName(mediaFile.getFilename());

        if ("image".equals(mediaFile.getFiletype())) {
            return describeImageWithVision(mediaFile, fileName, workDir);
        }

        if ("video".equals(mediaFile.getFiletype())) {
            return describeVideoWithVision(mediaFile, fileName, workDir);
        }

        return describeWithMetadata(mediaFile, fileName, workDir);

    } catch (Exception e) {
        lastTextError = e.getMessage() == null ? "Unexpected error." : e.getMessage();
        return fallbackDescription(mediaFile);
    }
}   
    // helper method to return a generic fallback description for a media file, which will be used if both the vision-based and metadata-based description generation methods fail to produce a specific description, ensuring that every media file has at least some narration in the video even if the AI is unable to analyze it effectively
    private String describeImageWithVision(MediaFile mediaFile, String fileName, String workDir) {
        try {
            byte[] imageBytes = Files.readAllBytes(new File(mediaFile.getFilepath()).toPath());
            String b64 = Base64.getEncoder().encodeToString(imageBytes);
            String filepath = mediaFile.getFilepath().toLowerCase();
            String mediaType = "image/jpeg";
            if (filepath.endsWith(".png")) mediaType = "image/png";

            String location = mediaFile.hasLocation()
                    ? "GPS coordinates: " + mediaFile.getLatitude() + ", " + mediaFile.getLongitude() + ". "
                    : "";
            // construct a prompt for the AI that includes the date and location metadata of the image, and asks it to write one short warm sentence describing what is seen in the photo for use as voice narration in the travel memories video, with specific rules for the output format, and then send this prompt along with the image data to the OpenAI API to get the generated description, while also handling any errors that may occur during this process and falling back to metadata-based description if vision analysis fails

            String promptText = "You are narrating a travel memories video. " // prompt for the AI to analyze the image and generate a description based on its content and metadata, with specific instructions for the output format, and including a fallback to metadata-based description if the vision analysis fails or returns an error, ensuring that every image has some form of narration in the video even if the AI is unable to analyze it effectively
                    + "Look at this photo and write ONE short sentence describing what you see. "
                    + "Date: " + mediaFile.getDatetext() + ". " + location
                    + "Rules: one sentence only, warm and emotional tone, under 20 words, "
                    + "no file names, no quotes, no emojis, no lists.";
            String contentJson = "["
                    + "{\"type\":\"image_url\",\"image_url\":{\"url\":\"data:" + mediaType + ";base64," + b64 + "\"}},"
                    + "{\"type\":\"text\",\"text\":\"" + escapeJson(promptText) + "\"}"
                    + "]"; // construct the content array for the OpenAI chat completion API request, which includes both the image data as a base64-encoded string and the text prompt for the AI to analyze the image and generate a description, and then send this content to the API and handle the response to extract the generated text description, while also implementing error handling to fall back to metadata-based description if the vision analysis fails or returns an error, ensuring that every image has some form of narration in the video even if the AI is unable to analyze it effectively
            String json = "{\n"
                    + "  \"model\": \"gpt-4o\",\n"
                    + "  \"messages\": [{\"role\":\"user\",\"content\":" + contentJson + "}],\n"
                    + "  \"max_tokens\": 100\n"
                    + "}";
            String requestPath  = workDir + "/" + fileName + "_request.json";
            String responsePath = workDir + "/" + fileName + "_response.json";
            Files.writeString(new File(requestPath).toPath(), json);

            // execute the API request using curl and save the response to a file, then read the response and check for errors, if an error is found, summarize it and store it in lastTextError for debugging purposes, and fall back to metadata-based description; if no error is found, extract the generated text description from the response and return it, while also handling any exceptions that may occur during this process and falling back to metadata-based description if an unexpected error occurs, ensuring that every image has some form of narration in the video even if the AI is unable to analyze it effectively
            String command = "curl -s -X POST "
                    + "\"https://api.openai.com/v1/chat/completions\" "
                    + "-H \"Authorization: Bearer " + ApiKey + "\" "
                    + "-H \"Content-Type: application/json\" "
                    + "-d @\"" + requestPath + "\" > \"" + responsePath + "\"";
            CommandRunner.RunCommand(command);

            String response = Files.readString(new File(responsePath).toPath());

            if (response.contains("\"error\"")) {
                lastTextError = summarizeApiError(response);
                System.out.println("[GeminiService] Vision error, fallback to metadata: "
                        + mediaFile.getFilename());
                return describeWithMetadata(mediaFile, fileName + "_meta", workDir);
            }
            String text = readText(response);
            if (text.isEmpty()) {
                return fallbackDescription(mediaFile);
            }
            lastTextError = "";
            return text;
        } catch (Exception e) {
            lastTextError = e.getMessage() == null ? "Vision error." : e.getMessage();
            return fallbackDescription(mediaFile);
        }
    }
    // here is the method to generate a description and its prompt for a video file, which first tries to extract a representative frame from the video and analyze it with the vision capabilities 
    private String describeWithMetadata(MediaFile mediaFile, String fileName, String workDir) {
        String location = mediaFile.hasLocation()
                ? ("GPS: " + mediaFile.getLatitude() + ", " + mediaFile.getLongitude() + ". ")
                : "No GPS metadata. ";
        String prompt = "Write one short natural sentence for voice narration in a travel memories video. "
                + "Describe the media simply using this metadata: "
                + "File name: " + mediaFile.getFilename() + ". "
                + "Type: " + mediaFile.getFiletype() + ". "
                + "Date: " + mediaFile.getDatetext() + ". "
                + location
                + "Rules: one sentence only, under 18 words, no file name in output, no quotes, no emojis.";
        String text = askAIText(prompt, fileName, workDir);
        if (text.isEmpty() || text.equals("A special moment from this journey.")) {
            return fallbackDescription(mediaFile);
        }
        return text;
    }

    // helper method to return a generic fallback description for a media file, which will be used if both the vision-based and metadata-based description generation methods fail to produce a specific description, ensuring that every media file has some form of narration in the video even if the AI is unable to analyze it effectively
    private String describeVideoWithVision(MediaFile mediaFile, String fileName, String workDir) {
        String framePath = extractVideoFrame(mediaFile, fileName, workDir);
        if (framePath != null && !framePath.isEmpty()) {
            MediaFile frameFile = new MediaFile(framePath, mediaFile.getFilename(), "image");
            frameFile.setDateText(mediaFile.getDatetext());
                if (mediaFile.hasLocation()) {
                frameFile.setLatitude(mediaFile.getLatitude());
                frameFile.setLongitude(mediaFile.getLongitude());
                frameFile.setHasLocation(true);
        }
        return describeImageWithVision(frameFile, fileName, workDir);
    }
    return describeWithMetadata(mediaFile, fileName, workDir);
}
    // helper method to return a generic fallback description for a media file, which will be used if both the vision-based and metadata-based description generation methods fail to produce a specific description, ensuring that every media file has some form of narration in the video even if the AI is unable to analyze it effectively
    private String extractVideoFrame(MediaFile mediaFile, String baseName, String workDir) {
    try {
        String framePath = workDir + "/" + baseName + "_frame.jpg";
        String command = "ffmpeg -y -ss 00:00:01 -i \""
                + mediaFile.getFilepath() + "\" "
                + "-vframes 1 -q:v 2 \""
                + framePath + "\"";
        CommandRunner.RunCommand(command);

        if (new File(framePath).exists() && new File(framePath).length() > 100) {
            return framePath;
        }
    
    String command2 = "ffmpeg -y -i \""
                + mediaFile.getFilepath() + "\" "
                + "-vframes 1 -q:v 2 \""
                + framePath + "\"";
        CommandRunner.RunCommand(command2);

        if (new File(framePath).exists() && new File(framePath).length() > 100) {
            return framePath;
        }
        return null;
    } catch (Exception e) {
        return null;
    }
}

    // helper method to return a generic fallback description for a media file, which will be used if both the vision-based and metadata-based description generation methods fail to produce a specific description, ensuring that every media file has some form of narration in the video even if the AI is unable to analyze it effectively
    public String makeFinalText(MediaFile firstFile, MediaFile lastFile, String context, String workDir) {
        String placeInfo = "";
        if (firstFile != null && firstFile.hasLocation()) {
            placeInfo += "Start coordinates: " + firstFile.getLatitude() + ", " + firstFile.getLongitude() + ". ";
        }
        if (lastFile != null && lastFile.hasLocation()) {
            placeInfo += "End coordinates: " + lastFile.getLatitude() + ", " + lastFile.getLongitude() + ". ";
        }
        String prompt = "Write one short inspirational closing sentence for a travel memories video. "
                + placeInfo
                + "Trip context: " + context + " "
                + "Rules: relate the message to the visited places, one sentence, under 20 words, no quotes.";

        String text = askAIText(prompt, "final_text", workDir);
        if (text.isEmpty() || text.equals("A special moment from this journey.")) {
            return "Every place visited became part of this story.";
        }
        return text;
    }

    //method to create the intro image using the ai and if the API key is missing or an error occurs during the image generation process, it sets the lastImageError variable with the appropriate error message and returns an empty string, which can be used by the calling code to determine whether the image generation was successful or if a fallback image should be used instead, ensuring that the video always has a visual introduction even if the AI-generated image cannot be created due to missing API key or other issues
    public String makeIntroImage(int totalFiles, String context, String workDir, ArrayList<MediaFile> mediaFiles) {
    try {
        if (!hasApiKey()) {
            lastImageError = "OPENAI_API_KEY is missing.";
            return "";
        }
        new File(workDir).mkdirs();

        ArrayList<String> base64Samples = new ArrayList<>();
        for (MediaFile mf : mediaFiles) {
            if (!"image".equals(mf.getFiletype())) continue;
            try {
                byte[] bytes = Files.readAllBytes(new File(mf.getFilepath()).toPath());
                String b64 = Base64.getEncoder().encodeToString(bytes);
                base64Samples.add(b64);
            } catch (Exception ignored) {}
        }
        StringBuilder contentArray = new StringBuilder();
        for (String b64 : base64Samples) {
            contentArray.append("{\"type\":\"image_url\",\"image_url\":{\"url\":\"data:image/jpeg;base64,")
                    .append(b64).append("\"}},");
        }
        //prompt to create the image using the ai 
        String visionPrompt = "You are analyzing " + base64Samples.size() + " travel photos. "
                + "For each photo, identify ONE specific visual element (object, color, landscape, person, texture, architecture). "
                + "Then describe a single cinematic scene that incorporates ALL of those elements together naturally. "
                + "The scene must feel like one coherent moment, not a collage. "
                + "Respond with only the scene description, under 80 words, no lists, no numbering.";

        contentArray.append("{\"type\":\"text\",\"text\":\"")
                .append(escapeJson(visionPrompt))
                .append("\"}");

        String messagesJson = "[{\"role\":\"user\",\"content\":[" + contentArray + "]}]";

        String descJson = "{\n"
                + "  \"model\": \"gpt-4o\",\n"
                + "  \"messages\": " + messagesJson + ",\n"
                + "  \"max_tokens\": 300\n"
                + "}";

        String descRequestPath  = workDir + "/intro_desc_request.json";
        String descResponsePath = workDir + "/intro_desc_response.json";
        new FileWriter(descRequestPath).close();
        Files.writeString(new File(descRequestPath).toPath(), descJson);

        String descCommand = "curl -s -X POST "
                + "\"https://api.openai.com/v1/chat/completions\" "
                + "-H \"Authorization: Bearer " + ApiKey + "\" "
                + "-H \"Content-Type: application/json\" "
                + "-d @\"" + descRequestPath + "\" > \"" + descResponsePath + "\"";
        CommandRunner.RunCommand(descCommand);

        String descResponse = Files.readString(new File(descResponsePath).toPath());
        String visualDescription = readText(descResponse);

        if (visualDescription.isEmpty()) {
            visualDescription = "A cinematic travel scene capturing the essence of the journey. " + context;
        }

        System.out.println("[GeminiService] Visual description from " + base64Samples.size()
                + " photos: " + visualDescription);
        
        String imagePrompt = "Create ONE single cinematic portrait travel photograph (vertical composition). "
                + "The image must include ALL of these specific visual elements combined into one natural scene: "
                + visualDescription + " "
                + "Rules: exactly one coherent scene, warm golden hour light, emotional, "
                + "modern photography style, vertical portrait orientation, "
                + "absolutely no collages, no split screens, no text overlays, no borders.";

        String imageJson = "{\n"
                + "  \"model\": \"gpt-image-1\",\n"
                + "  \"prompt\": \"" + escapeJson(imagePrompt) + "\",\n"
                + "  \"size\": \"1024x1536\"\n"
                + "}";

        String requestPath  = workDir + "/intro_image_request.json";
        String responsePath = workDir + "/intro_image_response.json";
        Files.writeString(new File(requestPath).toPath(), imageJson);

        //here is the method to create the intro image using the ai and if the API key is missing or an error occurs during the image generation process, it sets the lastImageError variable with the appropriate error message and returns an empty string, which can be used by the calling code to determine whether the image generation was successful or if a fallback image should be used instead, ensuring that the video always has a visual introduction even if the AI-generated image cannot be created due to missing API key or other issues
        String command = "curl -s -X POST "
                + "\"https://api.openai.com/v1/images/generations\" "
                + "-H \"Authorization: Bearer " + ApiKey + "\" "
                + "-H \"Content-Type: application/json\" "
                + "-d @\"" + requestPath + "\" > \"" + responsePath + "\"";
        CommandRunner.RunCommand(command);

        String response = Files.readString(new File(responsePath).toPath());
        if (response.contains("\"error\"")) {
            lastImageError = summarizeApiError(response);
            return "";
        }
        String image64 = readImage64(response);
        if (image64.isEmpty()) {
            lastImageError = "No image bytes returned.";
            return "";
        }

        byte[] imageBytes = Base64.getDecoder().decode(image64);
        String outputPath = workDir + "/intro_ai.png";
        FileOutputStream fos = new FileOutputStream(outputPath);
        fos.write(imageBytes);
        fos.close();

        lastImageError = "";
        return outputPath;

    } catch (Exception e) {
        lastImageError = e.getMessage() == null ? "Unexpected error." : e.getMessage();
        e.printStackTrace();
        return "";
    }
}
    // helper method to send a text prompt to the OpenAI API and get the generated text response, which is used for generating descriptions for media files and the intro/final text for the video, and includes error handling to set the lastTextError variable with appropriate messages if the API key is missing, if the API returns an error, or if any exceptions occur during the process, while also providing a generic fallback response to ensure that the video always has some form of narration even if the AI fails to generate specific text based on the input
    private String askAIText(String prompt, String fileName, String workDir) {
        try {
            if (!hasApiKey()) {
                lastTextError = "OPENAI_API_KEY is missing.";
                return "A special moment from this journey.";
            }

            new File(workDir).mkdirs();
            String json = "{\n" // construct the JSON payload for the OpenAI chat completion API request, including the model, the user prompt, and temperature setting, and save it to a file in the working directory for debugging purposes
                    + "  \"model\": \"gpt-4o-mini\",\n"
                    + "  \"messages\": [\n"
                    + "    {\"role\": \"user\", \"content\": \"" + escapeJson(prompt) + "\"}\n"
                    + "  ],\n"
                    + "  \"temperature\": 0.8\n"
                    + "}";

            String requestPath  = workDir + "/" + fileName + "_request.json";
            String responsePath = workDir + "/" + fileName + "_response.json";
            FileWriter writer = new FileWriter(requestPath);
            writer.write(json);
            writer.close();

            String command = "curl -s -X POST "
                    + "\"https://api.openai.com/v1/chat/completions\" "
                    + "-H \"Authorization: Bearer " + ApiKey + "\" "
                    + "-H \"Content-Type: application/json\" "
                    + "-d @\"" + requestPath + "\" > \"" + responsePath + "\"";

            CommandRunner.RunCommand(command);
            String response = Files.readString(new File(responsePath).toPath());

            if (response.contains("\"error\"")) {
                lastTextError = summarizeApiError(response);
                System.out.println("[AIService] Text API error: " + response);
                return "A special moment from this journey.";
            }
            String text = readText(response);
            if (text.isEmpty()) {
                lastTextError = "OpenAI returned empty text.";
                return "A special moment from this journey.";
            }
            lastTextError = "";
            return text;
        } catch (Exception e) {
            lastTextError = e.getMessage() == null ? "Unexpected text generation error." : e.getMessage();
            e.printStackTrace();
            return "A special moment from this journey.";
        }
    }
    private String summarizeApiError(String response) {
        int keyIndex = response.indexOf("\"message\":");
        if (keyIndex == -1) return "AI API returned an error.";
        // find the start and end of the error message string in the JSON response, handling escaped quotes properly, and extract a cleaned summary of the error message to be used for logging or displaying in the UI for debugging purposes
        int start = response.indexOf("\"", keyIndex + 10);
        if (start == -1) return "AI API returned an error.";

        int end = response.indexOf("\"", start + 1);
        while (end != -1 && response.charAt(end - 1) == '\\') { // handle escaped quotes in the error message
            end = response.indexOf("\"", end + 1);
        }
        if (end == -1) return "AI API returned an error.";
        // extract the error message, unescape newlines and quotes, and return a cleaned summary of the error message to be displayed in the UI or logs for debugging purposes
        String message = response.substring(start + 1, end)
                .replace("\\n", " ")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .trim();

        return message.length() > 220 ? message.substring(0, 220) + "..." : message;
    }
    // helper method to read the "content" field from the OpenAI chat completion response JSON, which contains the generated text for the narration, and perform some basic unescaping of newline characters and quotes, returning the final text string to be used as narration for a media file in the video
    private String readText(String response) {
        int start = response.indexOf("\"content\":");
        if (start == -1) return "";

        start = response.indexOf("\"", start + 10);
        if (start == -1) return "";

        int end = response.indexOf("\"", start + 1);
        while (end != -1 && response.charAt(end - 1) == '\\') {
            end = response.indexOf("\"", end + 1);
        }
        if (end == -1) return "";
        // extract the text content, unescape newlines and quotes, and return the cleaned text
        String text = response.substring(start + 1, end);
        text = text.replace("\\n", "");
        text = text.replace("\\\"", "\"");
        text = text.replace("\\\\", "\\");
        return text.trim();
    }
    // helper method to read the base64-encoded image data from the OpenAI image generation response, which is expected to be in the "b64_json" field of the response JSON, and return it as a string for decoding and saving as an image file
    private String readImage64(String response) {
        int start = response.indexOf("\"b64_json\":");
        if (start == -1) return "";
        start = response.indexOf("\"", start + 11);
        if (start == -1) return "";
        int end = response.indexOf("\"", start + 1);
        while (end != -1 && response.charAt(end - 1) == '\\') {
            end = response.indexOf("\"", end + 1);
        }
        if (end == -1) return "";
        return response.substring(start + 1, end).trim();
    }
    private String escapeJson(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
    private String cleanName(String text) {
        return text.replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }
    private String fallbackDescription(MediaFile mediaFile) {
        if (mediaFile.hasLocation()) {
            return "A meaningful travel moment captured near "
                    + String.format("%.4f", mediaFile.getLatitude())
                    + ", "
                    + String.format("%.4f", mediaFile.getLongitude())
                    + ".";
        }
        return "A meaningful travel moment captured during the journey.";
    }
}