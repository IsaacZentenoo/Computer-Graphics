import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class App {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        try{
            String apikey= System.getenv("OpenAIToken"); //read the API key from environment variable
            if(apikey==null || apikey.isEmpty()){
                System.out.println("Error: OpenAIToken environment variable is not set.");
                return; //if the API key is not set, exit the program
            }
            System.out.println("Enter the txt file name to translate:"); // ask the user for the file name to translate
            String filePath = scanner.nextLine();

            System.out.println("Enter the language to translate to:"); // ask the user for the target language
            String language = scanner.nextLine();

            Path file = Path.of(filePath);
          if (!Files.exists(file)) {
                System.out.println("File not found in this folder."); //if the file does not exist, print an error message and exit the program
                return;
            }
            String text= Files.readString(file); //reads the content of the file into a string variable
            
            text = text.replace("\\", "\\\\")
                       .replace("\"", "\\\"") //escape backslashes and double quotes for JSON formatting
                       .replace("\n", "\\n");
                       String json ="{" //create the json body for the API request
                                    + "\"model\":\"gpt-4o-mini\","
                                    + "\"input\":\"Translate this text to " + language+ ". Only return the translation: " + text + "\""
                                    + "}";

            ProcessBuilder processBuilder = new ProcessBuilder( "curl","-s","https://api.openai.com/v1/responses",
                "-H", "Content-Type: application/json", //builds the curl command using ProcessBuilder to send a POST request to the OpenAI API with the necessary headers and JSON body
                "-H", "Authorization: Bearer " + apikey,
                "-d", json);
            //here it starts the process 
            Process process = processBuilder.start();
            //reads the api response 
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

            String line;
            String response = "";
            while ((line = reader.readLine()) != null) {
                response += line;
            }
            process.waitFor();
            
            //regex pattern to extract the translated text from the api response, which is expected to be in a json format containing a "text" field with the translation
            Pattern pattern = Pattern.compile("\"text\"\\s*:\\s*\"(.*?)\"");
            Matcher matcher = pattern.matcher(response);

            if (matcher.find()){
                String translatedText= matcher.group(1); //extracts the translated text 
                //fix escaped characters 
                translatedText = translatedText.replace("\\n", "\n")
                                              .replace("\\\"", "\"");
                translatedText = decodeUnicode(translatedText); // decodes any unicode escape sequences in the translated text to ensure it is properly formatted
                String newFileName = language.replace(" ", "_") + ".txt"; // creates the new file using the name of the target language
                Files.writeString(Path.of(newFileName), translatedText);

                System.out.println("Translation saved to: " + newFileName); //says to the user that the translation has been saved
            }else{
                System.out.println("Error: Could not extract translated text from the response.");
                System.out.println(response);

            }
        }catch(Exception e){
            System.out.println("An error occurred: " + e.getMessage());
    }finally{
            scanner.close();
        }
    }
    //function that converts unicode secuences into real characters 
    public static String decodeUnicode(String text) {
        Pattern unicodePattern = Pattern.compile("\\\\u([0-9a-fA-F]{4})");
        Matcher matcher = unicodePattern.matcher(text);
        StringBuffer decodedText = new StringBuffer();

        while (matcher.find()) { //replaces unicode escape sequences in the text with their corresponding characters
            char ch = (char) Integer.parseInt(matcher.group(1), 16);
            matcher.appendReplacement(decodedText, Character.toString(ch));
        }
        matcher.appendTail(decodedText);
        return decodedText.toString();
    }
}
