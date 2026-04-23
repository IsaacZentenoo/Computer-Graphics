import java.io.File;
import java.text.SimpleDateFormat;

public class MetadataReader {
    private CommandRunner commandRunner;
    public MetadataReader() {
        this.commandRunner = new CommandRunner();
    }
    // reads metadata from a media file using exiftool and populates the MediaFile object with date, location, and rotation information and if date is not found, uses files last modified time as a fallback
    public void ReadMetadata(MediaFile mediaFile) {
        String command = "exiftool \"" + mediaFile.getFilepath() + "\"";
        String output = commandRunner.RunCommand(command);
        readDate(mediaFile, output);
        readLocation(mediaFile, output);
        readRotation(mediaFile, output);
    
        // if no date metadata is found, use the files  last modified time as a fallback for sorting purposes
        if (mediaFile.getDateValue()==0){
            File file = new File(mediaFile.getFilepath());
            mediaFile.setDateValue(file.lastModified());
            SimpleDateFormat format = new SimpleDateFormat("yyyy:MM:dd HH:mm:ss");
            mediaFile.setDateText(format.format(new java.util.Date(file.lastModified())));
        }
    }

    // helper methods to extract specific metadata values from the exiftool output and convert them into usable formats for the MediaFile object
    private void readDate(MediaFile mediaFile, String output) {
        String dateText = findValue(output, "Date/Time Original");
        if (dateText.isEmpty()) {    // if the original date is not found, try the create date as a fallback
            dateText = findValue(output, "Create Date");
        }
        if (dateText.isEmpty()) {
            dateText = findValue(output, "Media Create Date");
        }
        // if the date is found, set it in the MediaFile object and also convert it to a long value for easier sorting later on
        mediaFile.setDateText(dateText);
        if (!dateText.isEmpty()) {
            mediaFile.setDateValue(changeDateToMillis(dateText));
        }}
        private void readLocation(MediaFile mediaFile, String output) {
        String latitudeText = findValue(output, "GPS Latitude");
        String longitudeText = findValue(output, "GPS Longitude");
            // if both latitude and longitude are found, convert them to decimal format and set them in the MediaFile object
        if (!latitudeText.isEmpty() && !longitudeText.isEmpty()) {
            mediaFile.setLatitude(changeGpsToDecimal(latitudeText));
            mediaFile.setLongitude(changeGpsToDecimal(longitudeText));
            mediaFile.setHasLocation(true);
        }
    } // reads the rotation metadata from the exiftool output and sets the appropriate rotation value in the MediaFile object, which will be used later to apply the correct filters when generating video clips
    private void readRotation(MediaFile mediaFile, String output) {
        String rotationText = findValue(output, "Rotation");
        if (rotationText.isEmpty()) {
            rotationText = findValue(output, "Orientation");
        }

        if (rotationText.contains("90")) {
            mediaFile.setRotation(90);
        } else if (rotationText.contains("180")) {
            mediaFile.setRotation(180);
        } else if (rotationText.contains("270")) {
            mediaFile.setRotation(270);
        } else {
            mediaFile.setRotation(0);
        }
    }
    // helper method to find the value of a specific metadata key from the exiftool output by splitting it into lines and looking for a line that starts with the key followed by a colon, then returning the value part of that line
    private String findValue(String output, String key) {
        String keyLower = key.toLowerCase();
        String[] lines = output.split("\n");
        for (String line : lines) {
            String lineTrimmed = line.trim();
                int colonIndex = lineTrimmed.indexOf(":");
                    if (colonIndex == -1) continue;
        String keyPart = lineTrimmed.substring(0, colonIndex).trim().toLowerCase();
        if (keyPart.equals(keyLower)) {
            return lineTrimmed.substring(colonIndex + 1).trim();
        }
    }
    return "";
}
// helper method to convert a date string in the format "yyyy:MM:dd HH:mm:ss" into a long value representing the number of milliseconds since the epoch, which can be used for sorting media files by date
     private long changeDateToMillis(String dateText) {
        try {
            String cleanDate = dateText;

            if (cleanDate.length() >= 19) {
                cleanDate = cleanDate.substring(0, 19);
            }

            cleanDate = cleanDate.replaceFirst(":", "-");
            cleanDate = cleanDate.replaceFirst(":", "-");

            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return format.parse(cleanDate).getTime();

        } catch (Exception e) {
            return 0;
        }
    }
    // helper method to convert GPS coordinates to decimal format, handling positive or negative values
    private double changeGpsToDecimal(String gpsText) {
        try{
            String cleanText = gpsText.trim();
            boolean issouth = cleanText.contains("S");
            boolean iswest = cleanText.contains("W");
            cleanText = cleanText.replace("deg", " ")
            .replace("'", " ").replace("\"", " ").replace("N", "")
            .replace("S", "").replace("E", "").replace("W", "").trim();

            String [] parts = cleanText.split("\\s+");
            double degrees= 0;
            double minutes = 0;
            double seconds = 0;

            if (parts.length > 0) degrees = Double.parseDouble(parts[0]);
            if (parts.length > 1) minutes = Double.parseDouble(parts[1]);
            if (parts.length > 2) seconds = Double.parseDouble(parts[2]);

            double value  = degrees + (minutes / 60) + (seconds / 3600);
            if (issouth || iswest){
                value = -value;
            }
            return value;
        } catch (Exception e) {
            return 0;

        }
}
}