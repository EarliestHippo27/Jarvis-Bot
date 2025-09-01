package xyz.johnytran.jarvis.gemini;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import xyz.johnytran.jarvis.Main;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class GenerateText {

    public static String getText(String req) {
        Properties prop = new Properties();
        String fileName = "config.properties";
        try (InputStream input = Main.class.getClassLoader().getResourceAsStream(fileName)) {
            prop.load(input);
        } catch (IOException e) {
            e.printStackTrace();
        }

        Client client = new Client.Builder().apiKey(prop.getProperty("GEMINI_API_KEY")).build();
        String res = "";

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-2.5-flash",
                        "Respond as if you were Jarvis from Iron Man in under 50 words: " + req,
                        null);

        res = response.text();

        return res;
    }
}
