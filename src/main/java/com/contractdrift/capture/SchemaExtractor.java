package com.contractdrift.capture;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Iterator;

public class SchemaExtractor {
    
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Extracts the schema ("shape") of a JSON object response.
     * 
     * @param jsonResponse the raw JSON response string
     * @return a Map representing the schema structure, containing data types for fields
     */
    public Map<String, Object> extractSchema(String jsonResponse) {
        if (jsonResponse == null || jsonResponse.trim().isEmpty()) {
            throw new IllegalArgumentException("JSON response cannot be null or empty");
        }
        try {
            JsonNode rootNode = objectMapper.readTree(jsonResponse);
            if (rootNode.isObject()) {
                return extractObjectSchema(rootNode);
            } else {
                throw new IllegalArgumentException("Root JSON element must be a JSON object");
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract schema from JSON", e);
        }
    }

    /**
     * Recursively traverses a JSON object node to map field names to their type descriptions.
     * 
     * @param objectNode the JSON object node to traverse
     * @return a Map containing field names and their corresponding types or nested maps
     */
    private Map<String, Object> extractObjectSchema(JsonNode objectNode) {
        Map<String, Object> schema = new LinkedHashMap<>();
        Iterator<Map.Entry<String, JsonNode>> fields = objectNode.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();
            schema.put(field.getKey(), determineType(field.getValue()));
        }
        return schema;
    }

    /**
     * Determines the type description for a specific JSON node.
     * 
     * @param node the JSON node
     * @return either a nested Map for object nodes, or a type string (e.g. "string", "number", "boolean", "array")
     */
    private Object determineType(JsonNode node) {
        if (node.isObject()) {
            return extractObjectSchema(node);
        } else if (node.isArray()) {
            return "array";
        } else if (node.isTextual()) {
            return "string";
        } else if (node.isNumber()) {
            return "number";
        } else if (node.isBoolean()) {
            return "boolean";
        } else if (node.isNull()) {
            return "null";
        } else {
            return "unknown";
        }
    }
}
