/*
package com.taskify.todo.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskify.todo.config.OpenAiProperties;
import com.taskify.todo.dtos.responseDtos.GeneratedTaskDescriptionResponse;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;

@Service
public class TaskDescriptionGeneratorService {

    private static final String INSTRUCTIONS = "You turn a short task request into a useful software task. " +
            "Be specific and practical. Do not invent requirements; list missing details as assumptions.";

    private final RestClient openAiRestClient;
    private final OpenAiProperties properties;
    private final ObjectMapper objectMapper;

    public TaskDescriptionGeneratorService(RestClient openAiRestClient, OpenAiProperties properties,
                                           ObjectMapper objectMapper) {
        this.openAiRestClient = openAiRestClient;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public GeneratedTaskDescriptionResponse generate(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("input must not be blank");
        }
        if (properties.apiKey() == null || properties.apiKey().isBlank()) {
            throw new IllegalStateException("OPENAI_API_KEY is not configured");
        }

        Map<String, Object> request = Map.of(
                "model", properties.model(),
                "instructions", INSTRUCTIONS,
                "input", input.trim(),
                "text", Map.of("format", Map.of(
                        "type", "json_schema",
                        "name", "task_description",
                        "strict", true,
                        "schema", taskDescriptionSchema()
                ))
        );

        try {
            JsonNode response = openAiRestClient.post()
                    .uri("/responses")
                    .body(request)
                    .retrieve()
                    .body(JsonNode.class);

            System.out.println("OpenAI response: " + response.toPrettyString());

            String outputText = response
                    .path("output")
                    .path(0)
                    .path("content")
                    .path(0)
                    .path("text")
                    .asText();

            if (outputText.isBlank()) {
                throw new IllegalStateException(
                        "OpenAI returned no task description. Response: " + response
                );
            }

            return objectMapper.readValue(outputText, GeneratedTaskDescriptionResponse.class);

        } catch (RestClientResponseException ex) {
            System.err.println("OpenAI status: " + ex.getStatusCode());
            System.err.println("OpenAI response: " + ex.getResponseBodyAsString());

            throw new IllegalStateException(
                    "OpenAI request failed: " + ex.getStatusCode()
                            + " - " + ex.getResponseBodyAsString(),
                    ex
            );

        } catch (Exception ex) {
            ex.printStackTrace();

            if (ex instanceof IllegalStateException) {
                throw (IllegalStateException) ex;
            }

            throw new IllegalStateException(
                    "Could not process the OpenAI response: " + ex.getMessage(),
                    ex
            );
        }
    }

    private Map<String, Object> taskDescriptionSchema() {
        return Map.of(
                "type", "object",
                "additionalProperties", false,
                "properties", Map.of(
                        "title", Map.of("type", "string"),
                        "detailedDescription", Map.of("type", "string"),
                        "acceptanceCriteria", stringArraySchema(),
                        "implementationSteps", stringArraySchema(),
                        "priority", Map.of("type", "string", "enum", List.of("LOW", "MEDIUM", "HIGH")),
                        "estimatedEffort", Map.of("type", "string"),
                        "assumptions", stringArraySchema()
                ),
                "required", List.of("title", "detailedDescription", "acceptanceCriteria", "implementationSteps",
                        "priority", "estimatedEffort", "assumptions")
        );
    }

    private Map<String, Object> stringArraySchema() {
        return Map.of("type", "array", "items", Map.of("type", "string"));
    }
}
*/

package com.taskify.todo.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskify.todo.config.GeminiProperties;
import com.taskify.todo.dtos.responseDtos.GeneratedTaskDescriptionResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class TaskDescriptionGeneratorService {

    /*
    "I integrated Gemini using its REST API through Spring's RestClient. I first externalized the Gemini API key, model and base URL using Spring Boot configuration properties, with the API key loaded from an environment variable rather than hardcoded.

        I created a GeminiProperties class using @ConfigurationProperties and a GeminiConfig class that creates a reusable RestClient bean. The client is configured with the Gemini base URL, JSON content type and x-goog-api-key authentication header.

        In the service layer, I validate the user's input, construct the Gemini request payload containing the task instructions and user input, and provide a JSON schema for structured output. I then send a synchronous POST request to Gemini's generateContent endpoint.

        Gemini returns its response as JSON. I parse the response using Jackson's JsonNode, extract the generated JSON text, and deserialize it using ObjectMapper into my GeneratedTaskDescriptionResponse DTO.

        Finally, my controller exposes this functionality through my own REST endpoint, so the frontend doesn't directly communicate with Gemini. This also keeps the API key and Gemini-specific implementation inside the backend."
     */

    private static final String INSTRUCTIONS =
            "You turn a short task request into a useful software task. " +
                    "Be specific and practical. Do not invent requirements; " +
                    "list missing details as assumptions.";

    private final RestClient geminiRestClient;
    private final GeminiProperties properties;
    private final ObjectMapper objectMapper;

    public TaskDescriptionGeneratorService(
            RestClient geminiRestClient,
            GeminiProperties properties,
            ObjectMapper objectMapper) {

        this.geminiRestClient = geminiRestClient;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public GeneratedTaskDescriptionResponse generate(String input) {

        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("input must not be blank");
        }

        if (properties.apiKey() == null || properties.apiKey().isBlank()) {
            throw new IllegalStateException(
                    "GEMINI_API_KEY is not configured"
            );
        }

        Map<String, Object> request = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of(
                                                "text",
                                                INSTRUCTIONS
                                                        + "\n\nTask request:\n"
                                                        + input.trim()
                                        )
                                )
                        )
                ),

                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "responseSchema", taskDescriptionSchema()
                )
        );

        try {

            JsonNode response = geminiRestClient.post()
                    .uri("/models/" + properties.model() + ":generateContent")
                    .body(request)
                    .retrieve()
                    .body(JsonNode.class);

            /*System.out.println(
                    "Gemini response: " + response.toPrettyString()
            );*/

            String outputText = response
                    .path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text")
                    .asText();

            if (outputText.isBlank()) {
                throw new IllegalStateException(
                        "Gemini returned no task description. Response: "
                                + response
                );
            }

            return objectMapper.readValue(
                    outputText,
                    GeneratedTaskDescriptionResponse.class
            );

        } catch (RestClientResponseException ex) {

            System.err.println(
                    "Gemini status: " + ex.getStatusCode()
            );

            System.err.println(
                    "Gemini response: "
                            + ex.getResponseBodyAsString()
            );

            throw new IllegalStateException(
                    "Gemini request failed: "
                            + ex.getStatusCode()
                            + " - "
                            + ex.getResponseBodyAsString(),
                    ex
            );

        } catch (Exception ex) {

            ex.printStackTrace();

            if (ex instanceof IllegalStateException) {
                throw (IllegalStateException) ex;
            }

            throw new IllegalStateException(
                    "Could not process Gemini response: "
                            + ex.getMessage(),
                    ex
            );
        }
    }

    private Map<String, Object> taskDescriptionSchema() {

        return Map.of(
                "type", "OBJECT",

                "properties", Map.of(

                        "title",
                        Map.of(
                                "type", "STRING"
                        ),

                        "detailedDescription",
                        Map.of(
                                "type", "STRING"
                        ),

                        "acceptanceCriteria",
                        stringArraySchema(),

                        "implementationSteps",
                        stringArraySchema(),

                        "priority",
                        Map.of(
                                "type", "STRING",
                                "enum",
                                List.of(
                                        "LOW",
                                        "MEDIUM",
                                        "HIGH"
                                )
                        ),

                        "estimatedEffort",
                        Map.of(
                                "type", "STRING"
                        ),

                        "assumptions",
                        stringArraySchema()
                ),

                "required",
                List.of(
                        "title",
                        "detailedDescription",
                        "acceptanceCriteria",
                        "implementationSteps",
                        "priority",
                        "estimatedEffort",
                        "assumptions"
                )
        );
    }

    private Map<String, Object> stringArraySchema() {

        return Map.of(
                "type", "ARRAY",
                "items", Map.of(
                        "type", "STRING"
                )
        );
    }
}