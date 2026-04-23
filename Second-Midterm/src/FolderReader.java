import java.util.ArrayList;
import java.io.File;
public class FolderReader {

    // reads a folder recursively to find all image and video files, creating MediaFile objects for each and returning a list of them
    public ArrayList<MediaFile> Readfolder(String folderpath){
        ArrayList<MediaFile> mediafiles = new ArrayList<MediaFile>(); // list to hold the media files 
        File folder = new File(folderpath);
        readFolderRecursive(folder, mediafiles);
        return mediafiles;
    }

    // checks if the given path is a valid folder that can be read, and if so, calls the recursive method to populate the list of media files; otherwise returns an empty list
    private void readFolderRecursive(File folder, ArrayList<MediaFile> mediafiles) {
        if (folder == null || !folder.exists()) {
            return;
        }
        // if the path is not a directory, return without doing anything
        File[] files = folder.listFiles();
        if (files == null) {
            return;
        }
        //goes through each file in the folder, and if it's a directory, calls itself recursively to read that subfolder; if it's a file, checks the extension to determine if it's an image or video and adds it to the list of media files accordingly
        for (File file : files) {
            if (file.isDirectory()) {
                readFolderRecursive(file, mediafiles);
                continue;
            }
            // determine if the file is an image or video based on its extension and add it to the list of media files, which will be processed to generate the video
            String name = file.getName();
            String lowername = name.toLowerCase();
            // determine if the file is an image or video based on its extension and add it to the list of media files, which will be processed to generate the video
            if (lowername.endsWith(".jpg") || lowername.endsWith(".jpeg") || lowername.endsWith(".png")) {
                mediafiles.add(new MediaFile(file.getAbsolutePath(), name, "image"));
            } else if (lowername.endsWith(".mp4") || lowername.endsWith(".mov") || lowername.endsWith(".avi")) {
                mediafiles.add(new MediaFile(file.getAbsolutePath(), name, "video"));
            }
        }
    }
}
