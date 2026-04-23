import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.io.BufferedReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;

public class MapService {
    // constants for the dimensions and layout of the generated map image
    private static final int WIDTH  = 1080;
    private static final int HEIGHT = 1920;
    private static final int MAP_W  = 880;
    private static final int MAP_H  = 900;
    private static final int MAP_X  = 100;
    private static final int MAP_Y  = 250;
    private static final String GENERIC_FINAL_TEXT = "Every place visited became part of this story.";
    // mapbox api token for downloading static map images based on GPS coordinates
    private static final String MAPBOX_TOKEN = System.getenv("MAPBOX_TOKEN");
    private double lastCenterLat = 0.0;
    private double lastCenterLon = 0.0;
    private int lastZoom = 2;

    // main method to create a map image based on the GPS coordinates of the first and last media files, and a final text that can be customized or generated based on the places visited, saving the resulting image to the specified work directory
    public String makeMapImage(MediaFile firstFile, MediaFile lastFile, String finalText, String workDir) {
        try { // ensure the work directory exists before trying to save the generated map image
            new File(workDir).mkdirs();
            String outputPath = workDir + "/final_map.png";
             // resolve the place names for the first and last media files based on their GPS coordinates, and build a phrase to draw on the image that relates to the places visited and the final text provided, using a fallback if the final text is generic or not provided
            String startPlace = resolvePlaceName(firstFile);
            String endPlace = resolvePlaceName(lastFile);
            String phraseToDraw = buildPlaceRelatedPhrase(firstFile, lastFile, startPlace, endPlace, finalText);

            String mapTilePath = downloadMapboxMap(firstFile, lastFile, workDir);

            BufferedImage canvas = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = canvas.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            GradientPaint gradient = new GradientPaint(0, 0, new Color(15, 20, 40), 0, HEIGHT, new Color(30, 45, 80));
            g.setPaint(gradient);
            g.fillRect(0, 0, WIDTH, HEIGHT);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 62));
            drawCentered(g, "Map image", 170, WIDTH);
             // if a map tile was successfully downloaded from Mapbox, scale it to fit the designated area on the canvas and draw it with rounded corners and a semi-transparent border; if not, draw a placeholder rectangle with a message indicating that the map is unavailable
            BufferedImage mapImage = null;
            if (mapTilePath != null && !mapTilePath.isEmpty()) {
                mapImage = ImageIO.read(new File(mapTilePath));
            }

            // scale the downloaded map image to fit the designated area on the canvas
            if (mapImage != null) {
                BufferedImage scaled = new BufferedImage(MAP_W, MAP_H, BufferedImage.TYPE_INT_RGB);
                Graphics2D sg = scaled.createGraphics();
                sg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                sg.drawImage(mapImage, 0, 0, MAP_W, MAP_H, null);
                sg.dispose();

                g.setClip(new java.awt.geom.RoundRectangle2D.Float(MAP_X, MAP_Y, MAP_W, MAP_H, 30, 30));
                g.drawImage(scaled, MAP_X, MAP_Y, null);
                g.setClip(null);

                g.setColor(new Color(255, 255, 255, 60));
                g.setStroke(new BasicStroke(3));
                g.drawRoundRect(MAP_X, MAP_Y, MAP_W, MAP_H, 30, 30);

                drawLocationPins(g, firstFile, lastFile);
            } else {
                g.setColor(new Color(60, 80, 120));
                g.fillRoundRect(MAP_X, MAP_Y, MAP_W, MAP_H, 30, 30);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.PLAIN, 28));
                drawCentered(g, "Map unavailable", MAP_Y + MAP_H / 2, WIDTH);
            }

            // draw the legend below the map with the resolved place names and GPS coordinates for the start and end locations
            int legendY = MAP_Y + MAP_H + 60;
            g.setFont(new Font("Arial", Font.PLAIN, 30));
            g.setColor(new Color(200, 210, 230));
            // first format the GPS coordinates for the first and last media files, showing "GPS not available" if the coordinates are not present
            String firstCoord = firstFile != null && firstFile.hasLocation()
                    ? String.format("%.4f°, %.4f°", firstFile.getLatitude(), firstFile.getLongitude())
                    : "GPS not available";
            // then build the start and end labels for the legend, including the resolved place names and the formatted GPS coordinates, and draw them on the canvas
            String lastCoord = lastFile != null && lastFile.hasLocation()
                    ? String.format("%.4f°, %.4f°", lastFile.getLatitude(), lastFile.getLongitude())
                    : "GPS not available";
                String startLabel = "Start: " + startPlace + " (" + firstCoord + ")";
                String endLabel = "End:   " + endPlace + " (" + lastCoord + ")";
                g.drawString(startLabel, MAP_X, legendY);
                g.drawString(endLabel,  MAP_X, legendY + 45);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.ITALIC, 38));
                drawParagraphCentered(g, phraseToDraw, legendY + 130, WIDTH - 120, 58, WIDTH);

            g.dispose();
            ImageIO.write(canvas, "png", new File(outputPath));
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
    // helper method to draw a multi-line paragraph centered on the canvas, splitting the text into lines that fit within the specified maximum width and using the provided line height for spacing between lines
    private String downloadMapboxMap(MediaFile first, MediaFile last, String workDir) {
        try {
            double lat1 = first != null && first.hasLocation() ? first.getLatitude()  : 20.0;
            double lon1 = first != null && first.hasLocation() ? first.getLongitude() : 0.0;
            double lat2 = last  != null && last.hasLocation()  ? last.getLatitude()   : lat1;
            double lon2 = last  != null && last.hasLocation()  ? last.getLongitude()  : lon1;

            double centerLat = (lat1 + lat2) / 2.0;
            double centerLon = (lon1 + lon2) / 2.0;
            
            // compute the appropriate zoom level to fit both points on the map, with some padding, and store the last used center and zoom level to help with drawing location pins later
            int zoom = computeFitZoom(lat1, lon1, lat2, lon2, MAP_W, MAP_H, 0.22);

            lastCenterLat = centerLat;
            lastCenterLon = centerLon;
            lastZoom = zoom;

            
            String pathOverlay = "";
            if (first != null && first.hasLocation() && last != null && last.hasLocation()) {
                String encodedPath = URLEncoder.encode("geojson({\"type\":\"Feature\",\"geometry\":{\"type\":\"LineString\",\"coordinates\":[["
                        + String.format("%.6f,%.6f", lon1, lat1)
                        + "],["
                        + String.format("%.6f,%.6f", lon2, lat2)
                        + "]]}})", StandardCharsets.UTF_8);
                pathOverlay = "path-5+f6c344-0.8(" + encodedPath + "),";
            }
            // build the Mapbox Static API URL with the appropriate parameters for the center, zoom level, markers for the start and end points, and the optional path overlay if both points have valid GPS coordinates, then download the resulting map image and save it to the work directory, returning the path to the saved image or null if there was an error during download or if the response was not a valid image
            String urlStr = String.format("https://api.mapbox.com/styles/v1/mapbox/satellite-streets-v12/static/"
            + "%s"
            + "pin-l+ff0000(%.6f,%.6f),pin-l+0064dc(%.6f,%.6f)"
            + "/%.6f,%.6f,%d/%dx%d"
             + "?access_token=%s&attribution=false&logo=false",
            pathOverlay,
            lon1, lat1, lon2, lat2,
            centerLon, centerLat, zoom, MAP_W, MAP_H, MAPBOX_TOKEN);

            System.out.println("[MapService] Mapbox URL: " + urlStr);

            // make the HTTP request to download the map image, setting a user agent and timeouts, and save the image to the specified output path if the response is successful and contains valid image data
            String outputPath = workDir + "/map_tile.png";
            URL url = URI.create(urlStr).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("User-Agent", "TravelVideoCreator/1.0");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            // check the response code and content type to ensure we got a valid image back before trying to read and save it, returning null if there was an error 
            int status = conn.getResponseCode();
            if (status == 200) {
                InputStream in = conn.getInputStream();
                FileOutputStream fos = new FileOutputStream(outputPath);
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) != -1) fos.write(buf, 0, n);
                fos.close();
                in.close();
                System.out.println("[MapService] Map downloaded successfully.");
                return outputPath;
            } else {
                System.out.println("[MapService] Mapbox returned status: " + status);
                return null;
            }
        } catch (Exception e) {
            System.out.println("[MapService] Could not download Mapbox map: " + e.getMessage());
            return null;
        }
    }

    private String resolvePlaceName(MediaFile mediaFile) {
        if (mediaFile == null || !mediaFile.hasLocation()) {
            return "Unknown place";
        }

        try {
            String urlStr = String.format(
                    "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=%.6f&lon=%.6f&zoom=10&addressdetails=1",
                    mediaFile.getLatitude(), mediaFile.getLongitude());

            URL url = URI.create(urlStr).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("User-Agent", "TravelVideoCreator/1.0");
            conn.setConnectTimeout(7000);
            conn.setReadTimeout(7000);

            if (conn.getResponseCode() != 200) {
                return formatLatLon(mediaFile);
            }

            StringBuilder response = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
            }

            String json = response.toString();
            String city = firstNonEmpty(
                    readJsonString(json, "city"),
                    readJsonString(json, "town"),
                    readJsonString(json, "village"),
                    readJsonString(json, "municipality"),
                    readJsonString(json, "county"));
            String country = readJsonString(json, "country");

            if (!city.isEmpty() && !country.isEmpty()) {
                return city + ", " + country;
            }
            if (!country.isEmpty()) {
                return country;
            }
            return formatLatLon(mediaFile);
        } catch (Exception e) {
            return formatLatLon(mediaFile);
        }
    }

    private String buildPlaceRelatedPhrase(MediaFile firstFile, MediaFile lastFile, String startPlace, String endPlace, String finalText) {
        String text = finalText == null ? "" : finalText.trim();
        if (!text.isEmpty() && !isGenericFinalText(text)) {
            return text;
        }

        boolean hasStart = firstFile != null && firstFile.hasLocation();
        boolean hasEnd = lastFile != null && lastFile.hasLocation();

        if (hasStart && hasEnd) {
            if (startPlace.equals(endPlace)) {
                return "In " + startPlace + ", each memory turned a familiar place into something unforgettable.";
            }
            return "From " + startPlace + " to " + endPlace + ", every stop added a new meaning to this journey.";
        }
        if (hasStart) {
            return "This journey began in " + startPlace + ", and every captured moment kept the adventure alive.";
        }
        if (hasEnd) {
            return "It all led to " + endPlace + ", where these memories became part of the road behind us.";
        }
        return "Every place visited became part of this story.";
    }

    private boolean isGenericFinalText(String text) {
        String lower = text.toLowerCase();
        return text.equals(GENERIC_FINAL_TEXT)
                || lower.equals("a special moment from this journey.")
                || lower.contains("every place visited became part of this story");
    }

    private String formatLatLon(MediaFile mediaFile) {
        return String.format("%.4f, %.4f", mediaFile.getLatitude(), mediaFile.getLongitude());
    }

    private String firstNonEmpty(String... values) {
        for (String v : values) {
            if (v != null && !v.isEmpty()) {
                return v;
            }
        }
        return "";
    }
    // helper method to read a string value for a given key from a JSON object represented as a string, by finding the key and extracting the value between the corresponding quotes, handling escaped quotes properly, and returning an empty string if the key is not found or if there is an error during parsing
    private String readJsonString(String json, String key) {
        String marker = "\"" + key + "\"";
        int keyIndex = json.indexOf(marker);
        if (keyIndex < 0) {
            return "";
        }
        int colon = json.indexOf(':', keyIndex + marker.length());
        if (colon < 0) {
            return "";
        }
        int firstQuote = json.indexOf('"', colon + 1);
        if (firstQuote < 0) {
            return "";
        }
        int secondQuote = firstQuote + 1;
        while (secondQuote < json.length()) {
            secondQuote = json.indexOf('"', secondQuote);
            if (secondQuote < 0) {
                return "";
            }
            if (json.charAt(secondQuote - 1) != '\\') {
                break;
            }
            secondQuote++;
        }
        if (secondQuote <= firstQuote) {
            return "";
        }
        return json.substring(firstQuote + 1, secondQuote).trim();
    }
    // helper method to draw a single line of text centered horizontally at a specific vertical position on the canvas, using the provided Graphics2D object and font settings
    private void drawLocationPins(Graphics2D g, MediaFile firstFile, MediaFile lastFile) {
        boolean hasStart = firstFile != null && firstFile.hasLocation();
        boolean hasEnd = lastFile != null && lastFile.hasLocation();
        if (!hasStart && !hasEnd) {
            return;
        }

        Point start = hasStart // first project the GPS coordinates of the first and last media files to pixel positions on the map using the last used center and zoom level, if they have valid locations; if both points are very close together, adjust the end point slightly to avoid overlap when drawing the pins
                ? projectToMapPixel(firstFile.getLatitude(), firstFile.getLongitude(), lastCenterLat, lastCenterLon, lastZoom)
                : null;
        Point end = hasEnd // then project the GPS coordinates of the last media file to pixel positions on the map using the last used center and zoom level, if it has a valid location; if both points are very close together, adjust the end point slightly to avoid overlap when drawing the pins
                ? projectToMapPixel(lastFile.getLatitude(), lastFile.getLongitude(), lastCenterLat, lastCenterLon, lastZoom)
                : null;

            // if the start and end points are very close together, adjust the end point slightly to avoid overlap when drawing the pins
        if (start != null && end != null && start.distance(end) < 18) {
            end = new Point(end.x + 18, end.y - 18);
        }

        if (start != null) {
            drawPin(g, start.x, start.y, new Color(20, 190, 120), "START");
        }
        if (end != null) {
            drawPin(g, end.x, end.y, new Color(240, 65, 85), "END");
        }
    }
    // helper method to compute the appropriate zoom level for a map that needs to fit two geographic points within a specified pixel width and height, with some padding, by calculating the required zoom level based on the Mercator projection of the coordinates and the dimensions of the map area, and returning a zoom level between 1 and 18
    private int computeFitZoom(double lat1, double lon1, double lat2, double lon2, int pixelWidth, int pixelHeight, double paddingRatio) {
        double minLat = Math.min(lat1, lat2);
        double maxLat = Math.max(lat1, lat2);
        double minLon = Math.min(lon1, lon2);
        double maxLon = Math.max(lon1, lon2);

        double usableW = Math.max(32.0, pixelWidth * (1.0 - paddingRatio * 2.0));
        double usableH = Math.max(32.0, pixelHeight * (1.0 - paddingRatio * 2.0));

        // iterate through zoom levels from 1 to 18 and calculate the pixel distance between the two points at each zoom level using the mercator projection
        int best = 2;
        for (int z = 1; z <= 18; z++) {
            double world = 512.0 * Math.pow(2, z);
            double dx = Math.abs(mercatorX(maxLon, world) - mercatorX(minLon, world));
            double dy = Math.abs(mercatorY(minLat, world) - mercatorY(maxLat, world));

            // if the pixel distance between the two points at the current zoom level is less than or equal to the usable width and height of the map area, update the best zoom level; otherwise, break the loop and return the last best zoom level found, ensuring that it is between 1 and 18
            if (dx <= usableW && dy <= usableH) {
                best = z;
            } else {
                break;
            }
        }

        return Math.max(1, Math.min(18, best));
    }


    // helper method to project geographic coordinates (latitude and longitude) to pixel coordinates on the map image based on the last used center latitude, longitude, and zoom level, using the Mercator projection formulas, and ensuring that the resulting pixel coordinates are within the bounds of the designated map area on the canvas
    private Point projectToMapPixel(double lat, double lon, double centerLat, double centerLon, int zoom) {
        double worldSize = 512.0 * Math.pow(2, zoom);
        double x = mercatorX(lon, worldSize);
        double y = mercatorY(lat, worldSize);
        double cx = mercatorX(centerLon, worldSize);
        double cy = mercatorY(centerLat, worldSize);

        int px = (int) Math.round(MAP_X + (MAP_W / 2.0) + (x - cx));
        int py = (int) Math.round(MAP_Y + (MAP_H / 2.0) + (y - cy));
        // ensure that the projected pixel coordinates are within the bounds of the designated map area on the canvas, with a minimum padding of 12 pixels from the edges
        px = Math.max(MAP_X + 12, Math.min(MAP_X + MAP_W - 12, px));
        py = Math.max(MAP_Y + 12, Math.min(MAP_Y + MAP_H - 12, py));

        return new Point(px, py);
    }
    // helper method to convert a longitude value to its corresponding x coordinate in the Mercator projection, given the world size in pixels for the current zoom level, by normalizing the longitude to a range of 0 to 1 and then scaling it to the world size
    private double mercatorX(double lon, double worldSize) {
        return (lon + 180.0) / 360.0 * worldSize;
    }
    // helper method to convert a latitude value to its corresponding y coordinate in the Mercator projection, given the world size in pixels for the current zoom level, by clamping the latitude to the valid range for Mercator projection, converting it to radians, applying the Mercator formula, and then scaling it to the world size
    private double mercatorY(double lat, double worldSize) {
        double clamped = Math.max(-85.05112878, Math.min(85.05112878, lat));
        double rad = Math.toRadians(clamped);
        double y = (1.0 - Math.log(Math.tan(rad) + 1.0 / Math.cos(rad)) / Math.PI) / 2.0;
        return y * worldSize;
    }
    // helper method to draw a custom location pin on the map at the specified pixel coordinates, with a given color and label, by drawing a circle with a shadow, a pointed tip, and a label box above it, using the provided Graphics2D object for drawing
    private void drawPin(Graphics2D g, int x, int y, Color color, String label) {
        int r = 14;
        g.setColor(new Color(0, 0, 0, 110));
        g.fillOval(x - r - 2, y - r + 4, (r * 2) + 4, (r * 2) + 4);

        g.setColor(color);
        g.fillOval(x - r, y - r, r * 2, r * 2);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3f));
        g.drawOval(x - r, y - r, r * 2, r * 2);

        int tipH = 18;
        Polygon tip = new Polygon(
                new int[]{x, x - 8, x + 8},
                new int[]{y + r + tipH, y + r + 4, y + r + 4},
                3);
        g.setColor(color);
        g.fillPolygon(tip);
        g.setColor(Color.WHITE);
        g.drawPolygon(tip);

        g.setFont(new Font("Arial", Font.BOLD, 18));
        FontMetrics fm = g.getFontMetrics();
        int padX = 10;
        int boxW = fm.stringWidth(label) + (padX * 2);
        int boxH = 26;
        int boxX = x - (boxW / 2);
        int boxY = y - r - boxH - 10;
        g.setColor(new Color(10, 18, 30, 210));
        g.fillRoundRect(boxX, boxY, boxW, boxH, 10, 10);
        g.setColor(Color.WHITE);
        g.drawRoundRect(boxX, boxY, boxW, boxH, 10, 10);
        g.drawString(label, boxX + padX, boxY + 18);
    }

    private void drawCentered(Graphics2D g, String text, int y, int width) {
        FontMetrics fm = g.getFontMetrics();
        int x = (width - fm.stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }
    // helper method to draw a multi-line paragraph centered on the canvas, splitting the text into lines that fit within the specified maximum width and using the provided line height for spacing between lines, and ensuring that the entire paragraph is centered horizontally by calculating the x coordinate for each line based on its width and the total canvas width
    private void drawParagraphCentered(Graphics2D g, String text, int y, int maxWidth, int lineHeight, int canvasWidth) {
        FontMetrics fm = g.getFontMetrics();
        String[] words = text.split(" ");
        String line = "";
        java.util.ArrayList<String> lines = new java.util.ArrayList<>();
        for (String word : words) {
            String test = line + word + " ";
            if (fm.stringWidth(test) > maxWidth) {
                lines.add(line.trim());
                line = word + " ";
            } else {
                line = test;
            }
        }
        if (!line.isEmpty()) lines.add(line.trim());
        for (String l : lines) {
            int x = (canvasWidth - fm.stringWidth(l)) / 2;
            g.drawString(l, x, y);
            y += lineHeight;
        }
    }
}