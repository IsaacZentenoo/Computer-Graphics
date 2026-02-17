package up.edu.cg;

import java.io.FileWriter;
import java.io.IOException;

public class Main {
  public static void main(String[] args) {
    String FirstSvg = """
        <svg width="800" height="600" xmlns="http://www.w3.org/2000/svg">
          <polygon points="0,0 800,600 800,0" style="fill:red"/>
          <polygon points="0,0 0,600 800,600" style="fill:blue"/>
        </svg>
        """;

    String SecondSvg = """
        <svg xmlns="http://www.w3.org/2000/svg"
             width="400" height="300"
             viewBox="0 0 400 300">
          <rect width="400" height="300" fill="white"/>
          <path fill="lime"
                d=" M 0 200
                    Q 16.67 165 33.33 200
                    Q 50 235 66.67 200
                    Q 83.33 165 100 200
                    Q 116.67 235 133.33 200
                    Q 150 165 166.67 200
                    Q 183.33 235 200 200
                    Q 216.67 165 233.33 200
                    Q 250 235 266.67 200
                    Q 283.33 165 300 200
                    Q 316.67 235 333.33 200
                    Q 350 165 366.67 200
                    Q 383.33 235 400 200
                    L 400 300
                    L 0 300
                    Z"/>
          <g stroke="red" stroke-width="0.7" stroke-linecap="round" opacity="0.5">
            <line x1="95" y1="0"  x2="95" y2="30"/>
            <line x1="95" y1="80" x2="95" y2="110"/>
            <line x1="40" y1="55" x2="65" y2="55"/>
            <line x1="125" y1="55" x2="150" y2="55"/>
            <line x1="60" y1="25" x2="75" y2="40"/>
            <line x1="130" y1="25" x2="115" y2="40"/>
            <line x1="60" y1="85" x2="75" y2="70"/>
            <line x1="130" y1="85" x2="115" y2="70"/>
          </g>
          <circle cx="95" cy="55" r="35" fill="yellow"/>
        </svg>
        """;

    writeSvg("FirstImage.svg", FirstSvg);
    writeSvg("SecondImage.svg", SecondSvg);
  }

  private static void writeSvg(String fileName, String content) {
    try (FileWriter writer = new FileWriter(fileName)) {
      writer.write(content);
      System.out.println("SVG file created: " + fileName);
    } catch (IOException e) {
      System.err.println("Failed to write SVG: " + fileName);
      e.printStackTrace();
    }
  }
}
