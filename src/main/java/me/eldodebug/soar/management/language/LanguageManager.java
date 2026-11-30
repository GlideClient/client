package me.eldodebug.soar.management.language;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

import me.eldodebug.soar.logger.GlideLogger;

public class LanguageManager {

	private HashMap<String, String> translateMap = new HashMap<String, String>();
	
	private Language currentLanguage;
	
	public LanguageManager() {
		setCurrentLanguage(Language.ENGLISHGB);
	}
	
	private void loadMap(HashMap<String, String> map, String language) {
		String path = "assets/minecraft/soar/language/" + language + ".properties";
		InputStream stream = LanguageManager.class.getClassLoader().getResourceAsStream(path);
		if (stream == null) {
			GlideLogger.error("Failed to find language file: " + path);
			return;
		}
		
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
			
			String s;
			boolean firstLine = true;
			
			while((s = reader.readLine()) != null) {
				if (firstLine) {
					firstLine = false;
					if (!s.isEmpty() && s.charAt(0) == '\uFEFF') {
						s = s.substring(1);
					}
				}
				
				String trimmed = s.trim();
				if(!trimmed.isEmpty() && !trimmed.startsWith("#")) {
					String[] args = s.split("=", 2);
					if(args.length == 2) {
						map.put(args[0].trim(), args[1]);
					}
				}
			}
			
		} catch(Exception e) {
			GlideLogger.error("Failed to load translate", e);
		}
	}

	public Language getCurrentLanguage() {
		return currentLanguage;
	}

	public void setCurrentLanguage(Language currentLanguage) {
		
		this.currentLanguage = currentLanguage;
		this.translateMap.clear();
		this.loadMap(translateMap, currentLanguage.getId());
		
		for(TranslateText text : TranslateText.values()) {
			if(translateMap.containsKey(text.getKey())) {
				text.setText(translateMap.get(text.getKey()));
			} else {
				text.setText("UNTRANSLATED");
			}
		}
	}
}
