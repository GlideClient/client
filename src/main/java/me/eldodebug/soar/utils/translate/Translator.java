package me.eldodebug.soar.utils.translate;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import me.eldodebug.soar.utils.TimerUtils;

public class Translator {
	
	private static String authCache;
	private static TimerUtils timer;
	
	public static final String AUTO_DETECT = "";
	public static final String ENGLISH = "en";
	public static final String JAPANESE = "ja";
	public static final String CHINESE_SIMPLIFIED = "zh-Hans";
	public static final String CHINESE_TRADITIONAL = "zh-Hant";
	public static final String POLISH = "pl";
	
    private static String auth() throws Exception {
    	
    	if(timer == null) {
    		timer = new TimerUtils();
    	}
    	
    	if(timer.delay(300 * 1000) || authCache == null) {
    		
            URL url = new URL("https://edge.microsoft.com/translate/auth");
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(5000);
            con.setReadTimeout(5000);

            StringBuilder content = new StringBuilder();
            try (BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream(), "utf-8"))) {
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    content.append(inputLine);
                }
            }
            
            authCache = content.toString();
            timer.reset();
            
            return authCache;
    	}

    	return authCache;
    }

    public static String translate(String text, String from, String to) throws Exception {
    	
        String encodedFrom = URLEncoder.encode(from != null ? from : "", StandardCharsets.UTF_8.name());
        String encodedTo = URLEncoder.encode(to != null ? to : "", StandardCharsets.UTF_8.name());
        URL url = new URL("https://api.cognitive.microsofttranslator.com/translate?from=" + encodedFrom + "&to=" + encodedTo + "&api-version=3.0&includeSentenceLength=true");
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setConnectTimeout(5000);
        con.setReadTimeout(5000);
        con.setRequestProperty("Content-Type", "application/json");
        con.setRequestProperty("authorization", "Bearer " + auth());

        JsonArray bodyArray = new JsonArray();
        JsonObject textObj = new JsonObject();
        textObj.addProperty("Text", text != null ? text : "");
        bodyArray.add(textObj);

        String jsonInputString = bodyArray.toString();

        con.setDoOutput(true);
        try (OutputStream os = con.getOutputStream()) {
            byte[] input = jsonInputString.getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        StringBuilder responseContent = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), "utf-8"))) {
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                responseContent.append(responseLine.trim());
            }
        }

        JsonParser parser = new JsonParser();
        JsonArray jsonArray = parser.parse(responseContent.toString()).getAsJsonArray();

        StringBuilder sb = new StringBuilder();
        for (JsonElement json : jsonArray) {
            JsonObject jsonObject = json.getAsJsonObject();
            JsonArray translations = jsonObject.getAsJsonArray("translations");
            for (JsonElement trans : translations) {
                JsonObject translation = trans.getAsJsonObject();
                sb.append(translation.get("text").getAsString());
                sb.append(",");
            }
        }

        return sb.toString().replaceAll(",$", "");
    }
}
