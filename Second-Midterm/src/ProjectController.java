import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class ProjectController {

    public interface ProgressListener {
        void onProgress(int value, String message);
    }

    private FolderReader folderReader;
    private MetadataReader metadataReader;
    private AIService geminiService;
    private VoiceService voiceService;
    private ImageService imageService;
    private MapService mapService;
    private VideoService videoService;

    private boolean isFallbackDescription(String description) {  // checks if the generated description is one of the known fallback texts instead of a real AI-generated description
        if (description == null) {
            return true;
        }
        return description.equals("A special moment from this journey.")
                || description.equals("A meaningful travel moment captured during the journey.")
                || description.startsWith("A meaningful travel moment captured near ");
    }

    private boolean isFallbackFinalText(String text) {  // checks if the generated final text is one of the known fallback texts instead of a real AI-generated text
        if (text == null) {
            return true;
        }
        return text.equals("A special moment from this journey.")
                || text.equals("Every place visited became part of this story.");
    }
    // builds a summary of the media files to provide context for the AI, including counts, date range, and location info
    private String buildContextSummary(ArrayList<MediaFile> mediaFiles) {
        int imageCount = 0;
        int videoCount = 0;
        for (MediaFile mediaFile : mediaFiles) { // count how many images and videos are in the list of media files
            if ("image".equals(mediaFile.getFiletype())) {
                imageCount++;
            } else if ("video".equals(mediaFile.getFiletype())) {
                videoCount++;
            }
        }
        // assume mediaFiles is sorted by date at this point, so the first and last items represent the date range of the media
        MediaFile first = mediaFiles.get(0);
        MediaFile last = mediaFiles.get(mediaFiles.size() - 1);

        String firstLocation = first.hasLocation()
                ? (first.getLatitude() + ", " + first.getLongitude())
                : "no GPS";
        String lastLocation = last.hasLocation()
                ? (last.getLatitude() + ", " + last.getLongitude())
                : "no GPS";

        return "Images: " + imageCount // provide a summary of the media files to give context for the AI, including counts, date range, and location info
                + ", Videos: " + videoCount
                + ", From: " + first.getDatetext()
                + ", To: " + last.getDatetext()
                + ", Start location: " + firstLocation
                + ", End location: " + lastLocation + ".";
    }
    // creates a temporary working directory for intermediate files during video creation
    private String createWorkDir() {
        String path = System.getProperty("java.io.tmpdir") + File.separator + "video_creator_work_" + System.currentTimeMillis();
        File dir = new File(path);
        dir.mkdirs();
        return dir.getAbsolutePath();
    }

    public ProjectController(String apiKey) { // initialize all the service classes that will be used to read media, generate AI content, create audio, and produce video clips
        folderReader = new FolderReader();
        metadataReader = new MetadataReader();
        geminiService = new AIService(apiKey);
        voiceService = new VoiceService(apiKey);
        imageService = new ImageService();
        mapService = new MapService();
        videoService = new VideoService();
    }
    // main method to run the video creation process
    public String run(String mediaFolder, String outputVideoPath, ProgressListener listener) {
        try {
            listener.onProgress(5, "Reading files from folder: " + mediaFolder);

            ArrayList<MediaFile> mediaFiles = folderReader.Readfolder(mediaFolder);

            if (mediaFiles.isEmpty()) {
                listener.onProgress(100, "No media files found in: " + mediaFolder);
                return "No media files found in: " + mediaFolder;
            }

            return runWithMediaFiles(mediaFiles, outputVideoPath, listener);

        } catch (Exception e) {
            e.printStackTrace();
            return "Error while creating the video.";
        }
    }
     // alternative method to run the video creation process starting from a list of selected media file paths instead of a folder
    public String runFromFiles(ArrayList<String> mediaPaths, String outputVideoPath, ProgressListener listener) {
        try {
            listener.onProgress(5, "Reading selected files...");

            ArrayList<MediaFile> mediaFiles = new ArrayList<>();
            for (String path : mediaPaths) {
                File file = new File(path);
                if (!file.isFile()) {
                    continue;
                }
                String name = file.getName();
                String lowername = name.toLowerCase();
                // determine if the file is an image or video based on its extension and add it to the list of media files, which will be processed to generate the video
                if (lowername.endsWith(".jpg") || lowername.endsWith(".jpeg") || lowername.endsWith(".png")) {
                    mediaFiles.add(new MediaFile(file.getAbsolutePath(), name, "image"));
                } else if (lowername.endsWith(".mp4") || lowername.endsWith(".mov") || lowername.endsWith(".avi")) {
                    mediaFiles.add(new MediaFile(file.getAbsolutePath(), name, "video"));
                }
            }

            if (mediaFiles.isEmpty()) { 
                listener.onProgress(100, "No valid media files in selection.");
                return "No valid media files in selection.";
            }

            return runWithMediaFiles(mediaFiles, outputVideoPath, listener);

        } catch (Exception e) {
            e.printStackTrace();
            return "Error while creating the video.";
        }
    }
    // core method that processes the list of media files to generate AI descriptions
    private String runWithMediaFiles(ArrayList<MediaFile> mediaFiles, String outputVideoPath, ProgressListener listener) {
        try {
            String workDir = createWorkDir();

            listener.onProgress(15, "Reading metadata for " + mediaFiles.size() + " files...");

            for (MediaFile mediaFile : mediaFiles) {
                metadataReader.ReadMetadata(mediaFile);
            }

            Collections.sort(mediaFiles, new Comparator<MediaFile>() {
                @Override
                public int compare(MediaFile a, MediaFile b) {
                    return Long.compare(a.getDateValue(), b.getDateValue());
                }
            });

            new File("output").mkdirs();

            String contextSummary = buildContextSummary(mediaFiles);

            if (!geminiService.hasApiKey()) {
                listener.onProgress(20, "OpenAI API key missing: using fallback text/image (no real AI). Set OPENAI_API_KEY in your terminal before launching app.");
            }
            // 
            listener.onProgress(25, "Generating intro...");
            String introText = geminiService.makeIntroText(mediaFiles.size(), contextSummary, workDir);
            if (geminiService.hasApiKey()) {
                if (!geminiService.getLastTextError().isEmpty()) {
                    listener.onProgress(25, "AI intro text unavailable, using fallback text.");
                }
                if (geminiService.getLastTextError().isEmpty()) {
                    listener.onProgress(25, "AI intro text generated.");
                }
            }

            // generate an intro image using the AI, and if that fails, create a fallback image with the intro text, which will be used in the intro clip at the beginning of the video
           String introImagePath = geminiService.makeIntroImage(mediaFiles.size(), contextSummary, workDir, mediaFiles);
            if (introImagePath.isEmpty()) {
                listener.onProgress(26, "AI intro image unavailable, using generated fallback image.");
                introImagePath = imageService.makeFallbackIntroImage(introText, workDir);
            } else {
                listener.onProgress(26, "AI intro image generated successfully.");
            }

            String introAudioPath = voiceService.makeAudio(introText, "intro_audio", workDir);
            
            // generate a video clip for the intro using the generated intro text, intro image, and intro audio, which will be the first clip in the final video
            ArrayList<String> clipPaths = new ArrayList<>();

            String introClipPath = workDir + "/clip_000_intro.mp4";
            videoService.makeImageClipWithAudio(introImagePath, introAudioPath, introClipPath);
            clipPaths.add(introClipPath);

            int total = mediaFiles.size(); // process each media file to generate descriptions, audio, and video clips, while updating progress
            int count = 0;
             
            // for each media file, generate a description using the AI, create an audio narration from that description, and produce a video clip that combines the original media with the narration, applying portrait filters if it's a video, while updating progress messages to reflect the current status of each step
            for (MediaFile mediaFile : mediaFiles) {
                count++;
                int progress = 25 + (int) ((count / (double) total) * 50.0);
                listener.onProgress(progress, "Processing: " + mediaFile.getFilename());

                String description = geminiService.makeDescription(mediaFile, workDir);
                mediaFile.setDescriptionText(description);
                if (geminiService.hasApiKey() && !isFallbackDescription(description)) {
                    listener.onProgress(progress, "AI description generated: " + mediaFile.getFilename());
                } else {
                    listener.onProgress(progress, "Fallback description used: " + mediaFile.getFilename());
                }

                String audioPath = voiceService.makeAudio(description, "audio_" + count, workDir);
                mediaFile.setAudioPath(audioPath);

                String clipPath = workDir + "/clip_" + count + ".mp4";
                // generate a video clip for this media file using the generated audio and either the original image or video, applying portrait filters based on rotation metadata if it's a video
                if (mediaFile.getFiletype().equals("image")) {
                    videoService.makeImageClipWithAudio(mediaFile.getFilepath(), audioPath, clipPath);
                } else {
                    videoService.makeVideoClipWithAudio(mediaFile.getFilepath(), audioPath, mediaFile.getRotation(), clipPath);
                }

                mediaFile.setClipPath(clipPath);
                clipPaths.add(clipPath);
            }
            // after processing all media files, generate the final map clip with a concluding text that summarizes the journey, using the first and last media files with location data for context
            listener.onProgress(82, "Generating final map...");
            MediaFile firstFile = findFirstWithLocation(mediaFiles);
            MediaFile lastFile = findLastWithLocation(mediaFiles);

            String finalText = geminiService.makeFinalText(firstFile, lastFile, contextSummary, workDir);
            if (geminiService.hasApiKey() && !isFallbackFinalText(finalText)) { // check if the final text looks like a real AI-generated text or just a fallback, and update progress message accordingly
                listener.onProgress(83, "AI final inspirational phrase generated.");
            } else {
                listener.onProgress(83, "Fallback final phrase used.");
            }
            // generate the final map image using the first and last media files with location data, and the final text, to create a concluding clip for the video
            String mapImagePath = mapService.makeMapImage(firstFile, lastFile, finalText, workDir);
            String finalAudioPath = voiceService.makeAudio(finalText, "final_audio", workDir);

            String finalClipPath = workDir + "/clip_999_final.mp4";
            videoService.makeImageClipWithAudio(mapImagePath, finalAudioPath, finalClipPath);
            clipPaths.add(finalClipPath);

            listener.onProgress(92, "Joining clips...");
            videoService.joinClips(clipPaths, outputVideoPath, workDir);

            File finalVideo = new File(outputVideoPath); // check if the final video was created successfully
            if (!finalVideo.exists()) {
                listener.onProgress(100, "Failed to create final video. Check that ffmpeg is installed and in PATH.");
                return "Error: final video was not created. Make sure ffmpeg is installed and accessible.";
            }
            deleteDirectory(new File(workDir));

            listener.onProgress(100, "Done!");
            return "Final video created: " + outputVideoPath;

        } catch (Exception e) {
            e.printStackTrace();
            return "Error while creating the video.";
        }
    }
     // finds the first media file in the list that has GPS location data, which is used to provide context for the AI and generate the final map image
    private MediaFile findFirstWithLocation(ArrayList<MediaFile> mediaFiles) {
        for (MediaFile mediaFile : mediaFiles) {
            if (mediaFile.hasLocation()) {
                return mediaFile;
            }
        }
        return null;
    }
    // finds the last media file in the list that has GPS location data, which is used to provide context for the AI and generate the final map image
    private MediaFile findLastWithLocation(ArrayList<MediaFile> mediaFiles) {
        for (int i = mediaFiles.size() - 1; i >= 0; i--) {
            if (mediaFiles.get(i).hasLocation()) {
                return mediaFiles.get(i);
            }
        }
        return null;
    }
     
    private void deleteDirectory(File dir) {
        if (dir == null || !dir.exists()) {
            return;
        }
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    deleteDirectory(file);
                } else {
                    file.delete();
                }
            }
        }
        dir.delete();
    }
}