import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class MainWindow extends JFrame {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }

    private JTextField folderField;
    private JTextField outputField;

    private JButton folderButton;
    private JButton startButton;

    private JProgressBar progressBar;
    private JTextArea logArea;

    private List<String> selectedFiles = new ArrayList<>();

    public MainWindow() {    // set up the main window with a title, size, and default close operation, and then call the method to build the UI components and layout
        setTitle("Video Creator");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        buildWindow();
    }

    // method to build the UI components and layout of the main window, including text fields for folder and output path, buttons for choosing folder and starting the video creation process, a progress bar to show progress, and a text area to display logs and messages during the process
    private void buildWindow() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new GridLayout(3, 1, 8, 8));

        JPanel folderPanel = new JPanel(new BorderLayout(8, 8));
        JLabel folderLabel = new JLabel("Media Folder:");
        folderField = new JTextField();
        folderButton = new JButton("Choose");
        folderPanel.add(folderLabel, BorderLayout.WEST);
        folderPanel.add(folderField, BorderLayout.CENTER);
        folderPanel.add(folderButton, BorderLayout.EAST);

        JPanel outputPanel = new JPanel(new BorderLayout(8, 8));
        JLabel outputLabel = new JLabel("Output Video:");
        outputField = new JTextField("output/final_video.mp4");
        outputPanel.add(outputLabel, BorderLayout.WEST);
        outputPanel.add(outputField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        startButton = new JButton("Create Video");
        buttonPanel.add(startButton);

        topPanel.add(folderPanel);
        topPanel.add(outputPanel);
        topPanel.add(buttonPanel);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);

        logArea = new JTextArea();
        logArea.setEditable(false);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(progressBar, BorderLayout.SOUTH);
        mainPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);

        add(mainPanel);

        folderButton.addActionListener(e -> chooseFolder());
        startButton.addActionListener(e -> startProject());
    }
     // method to open a file chooser dialog that allows the user to select either a single folder or multiple media files, and updates the folder text field accordingly based on the user's selection, while also storing the selected file paths in a list for later processing when creating the video
    private void chooseFolder() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        chooser.setMultiSelectionEnabled(true);
        chooser.setApproveButtonText("Choose");

        int result = chooser.showOpenDialog(this);
        // if the user approves the selection, get the selected files and update the folder text field; if a single folder is selected, set the folder path directly and if multiple files are selected, show the first file name and the count of selected files in the folder text field
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] files = chooser.getSelectedFiles();
            selectedFiles.clear();
        // if only one item is selected and it's a directory, set the folder path directly. otherwise, if multiple files are selected, add their paths to the selectedFiles list and update the folder text field to show the first file name and the count of selected files
            if (files.length == 1 && files[0].isDirectory()) {
                folderField.setText(files[0].getAbsolutePath());
                return;
            }
            for (File f : files) { // if the selected item is a file, add its absolute path to the selectedFiles list; if it's a directory, ignore it since we only want to process files
                if (f.isFile()) {
                    selectedFiles.add(f.getAbsolutePath());
                }
            }
            if (!selectedFiles.isEmpty()) {
                if (selectedFiles.size() == 1) {
                    folderField.setText(selectedFiles.get(0));
                } else {
                    folderField.setText(selectedFiles.get(0) + " (" + selectedFiles.size() + " files)");
                }
            }
        }
    }
    // method to start the video creation process by first resolving the OpenAI API key from the environment or shell configuration files, validating the user input for media files or folder, and then running the video creation process in a background thread using SwingWorker to keep the UI responsive, while updating the progress bar and log area with messages from the process
    private void startProject() {
        String apiKey = resolveApiKey();
        String folderPath = folderField.getText().trim();
        String outputPath = outputField.getText().trim();

        if (apiKey.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "OPENAI_API_KEY is not set. Add it to your environment or ~/.zshrc and reopen the app.");
            return;
        }

        if (selectedFiles.isEmpty() && folderPath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select media files or a media folder.");
            return;
        }

        startButton.setEnabled(false);
        progressBar.setValue(0);
        logArea.setText("");

        // run the video creation process in a background thread using SwingWorker to keep the UI responsive, while updating the progress bar and log area with messages from the process
        SwingWorker<String, String> worker = new SwingWorker<String, String>() {
            @Override
            protected String doInBackground() {
                ProjectController controller = new ProjectController(apiKey);
                if (!selectedFiles.isEmpty()) {
                    return controller.runFromFiles(new ArrayList<>(selectedFiles), outputPath, (value, message) -> {
                        setProgress(value);
                        publish(message);
                    });
                } else {
                    return controller.run(folderPath, outputPath, (value, message) -> {
                        setProgress(value);
                        publish(message);
                    });
                }
            }
            // override the process method to update the log area with messages published from the background thread and update the progress bar with the current progress value, and override the done method to handle the completion of the background task by retrieving the result, updating the log area, showing a message dialog with the result, and re-enabling the start button for future use
            @Override
            protected void process(java.util.List<String> messages) {
                for (String message : messages) {
                    logArea.append(message + "\n");
                }
                progressBar.setValue(getProgress());
            }

            // override the done method to handle the completion of the background task by retrieving the result, updating the log area, showing a message dialog with the result, and re-enabling the start button for future use
            @Override
            protected void done() {
                try {
                    String result = get();
                    logArea.append(result + "\n");
                    progressBar.setValue(100);
                    JOptionPane.showMessageDialog(MainWindow.this, result);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MainWindow.this, "Error while creating the video.");
                }
                startButton.setEnabled(true);
            }
        };

        worker.execute();
    }

        // method to resolve the OpenAI API key by first checking the environment variable and then looking for it in common shell configuration files, returning the API key if found or an empty string if not found, which will be used to authenticate requests to the OpenAI TTS API when generating audio clips for the video
    private String resolveApiKey() {
        String envApiKey = System.getenv("OPENAI_API_KEY");
        if (envApiKey != null && !envApiKey.trim().isEmpty()) {
            return envApiKey.trim();
        }

        String home = System.getProperty("user.home");
        String[] candidateFiles = new String[] {
                home + "/.zshrc",
                home + "/.zprofile"
        };

        for (String path : candidateFiles) {
            String key = readApiKeyFromShellFile(path);
            if (!key.isEmpty()) {
                return key;
            }
        }
        return "";
    }

    // helper method to read the OpenAI API key from a shell configuration file by looking for a line that exports the OPENAI_API_KEY variable
    private String readApiKeyFromShellFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            return "";
        }
    
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.startsWith("export OPENAI_API_KEY=")) {
                    continue;
                }

                String value = trimmed.substring("export OPENAI_API_KEY=".length()).trim();
                if ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }
                return value.trim();
            }
        } catch (Exception ignored) {
        }

        return "";
    }
}
