public class MediaFile {
    private String Filepath;
    private String Filename;
    private String Filetype;
    private String Datetext;
    private long DateValue;
    private double Latitude;
    private double Longitude;
    private boolean Haslocation;
    private int Rotation;
    private String DescriptionText;
    private String AudioPath;
    private String ClipPath;

    // constructor to initialize a MediaFile object with the given file path, name, and type, and default values for the other properties that will be populated later when reading metadata and generating audio and video clips
    public MediaFile(String Filepath,String Filename,String Filetype){
        this.Filepath = Filepath;
        this.Filename = Filename;
        this.Filetype = Filetype;
        this.Datetext = "";
        this.DateValue = 0;
        this.Latitude = 0;
        this.Longitude = 0;
        this.Haslocation = false;
        this.Rotation = 0;
        this.DescriptionText = "";
        this.AudioPath = "";
        this.ClipPath = "";
       
        // getters and setters for the properties of the MediaFile object
    }
    public String getFilepath() {
        return Filepath;
    }
    public String getFilename() {
        return Filename;
    }
    public String getFiletype() {
        return Filetype;
    }
    public String getDatetext() {
        return Datetext;
    }
    public void setDateText(String dateText) {
        this.Datetext = dateText;
    }
    public long getDateValue() {    
        return DateValue;
    }
    public void setDateValue(long dateValue) {
        this.DateValue = dateValue;
    }
    public double getLongitude() {
        return Longitude;
    }
    public void setLongitude(double longitude) {
        this.Longitude = longitude;
    }
    public double getLatitude() {  
        return Latitude;
    }
    public void setLatitude(double latitude) {
        this.Latitude = latitude;
    }
    public boolean hasLocation() {
        return Haslocation;
    }
    public void setHasLocation(boolean hasLocation) {
        this.Haslocation = hasLocation;
    }
    public int getRotation() {
        return Rotation;
    }
    public void setRotation(int rotation) {
        this.Rotation = rotation;
    }
    public String getDescriptionText() {
        return DescriptionText;
    }
    public void setDescriptionText(String descriptionText) {
        this.DescriptionText = descriptionText;
    }
    public String getAudioPath() {
        return AudioPath;
    }
    public void setAudioPath(String audioPath) {
        this.AudioPath = audioPath;
    }
    public String getClipPath() {
        return ClipPath;
    }
    public void setClipPath(String clipPath) {
        this.ClipPath = clipPath;
    }
}
