package com.ritik.job.client;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.ritik.job.config.GeminiProperties;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class GeminiClient {

  private final Client genAiClient;

  private final GeminiProperties properties;

  private final ObjectMapper objectMapper;

  public GeminiClient(Client genAiClient, GeminiProperties properties, ObjectMapper objectMapper) {
    this.genAiClient = genAiClient;
    this.properties = properties;
    this.objectMapper = objectMapper;
  }

  public String generateText(String systemInstruction, String prompt) throws Exception {
    return generateText(systemInstruction, prompt, (float) properties.getTemperature(), properties.getMaxOutputTokens());
  }

  public <T> T generateJSON(String systemInstruction, String prompt, Class<T> responseType) throws Exception {
    return callJson(systemInstruction, prompt, responseType);
  }

  private String generateText(String systemInstruction, String prompt, float temperature, int maxTokens) throws Exception {
    return callText(systemInstruction, prompt, temperature, maxTokens);
  }

  private String callText(String systemInstruction, String prompt, float temperature, int maxTokens) throws Exception {
    try {

      GenerateContentConfig config = buildConfig(systemInstruction, temperature, maxTokens, false);
      GenerateContentResponse response = genAiClient.models.generateContent(
        properties.getModel(),
        prompt,
        config
      );

      return response.text();
    } catch (Exception e) {
      throw new Exception("Failed ot get response from Gemini: " + e.getMessage());
    }
  }

  private GenerateContentConfig buildConfig(String systemInstruction, float temperature, int maxTokens, boolean jsonMode) {

    GenerateContentConfig.Builder builder = GenerateContentConfig.builder()
      .temperature((float) temperature).maxOutputTokens(maxTokens);

    if(systemInstruction != null && !systemInstruction.isBlank()) {
      builder.systemInstruction(
        Content.fromParts(Part.fromText(systemInstruction))
      );
    }

    if(jsonMode) {
      builder.responseMimeType("application/json");
    }
    return builder.build();
  }

  private <T> T callJson(String systemInstruction, String prompt, Class<T> responseType) throws Exception {
    try {

      GenerateContentConfig config = buildConfig(systemInstruction, 0.3f, properties.getMaxOutputTokens(), true);
      GenerateContentResponse response = genAiClient.models.generateContent(
        properties.getModel(),
        prompt,
        config
      );

      return objectMapper.readValue(response.text(), responseType);
    } catch (Exception e) {
      throw new Exception("Failed ot get response from Gemini: " + e.getMessage());
    }
  }
}
