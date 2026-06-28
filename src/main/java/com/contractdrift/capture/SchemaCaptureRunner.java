package com.contractdrift.capture;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public class SchemaCaptureRunner {

    public static void main(String[] args) {
        System.out.println("Starting API Contract Schema Capture Runner...\n");

        Properties properties = new Properties();
        try (InputStream input = SchemaCaptureRunner.class.getClassLoader().getResourceAsStream("apis.properties")) {
            if (input == null) {
                throw new FileNotFoundException("Unable to find 'apis.properties' in classpath/resources folder.");
            }
            properties.load(input);
        } catch (Exception e) {
            System.err.println("Error loading properties file: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }

        // Identify distinct API keys from apis.properties (e.g. jsonplaceholder, openmeteo, exchangerate)
        Set<String> apiKeys = new HashSet<>();
        for (String propertyName : properties.stringPropertyNames()) {
            if (propertyName.endsWith(".url")) {
                int index = propertyName.lastIndexOf(".url");
                apiKeys.add(propertyName.substring(0, index));
            }
        }

        if (apiKeys.isEmpty()) {
            System.out.println("No APIs defined in apis.properties.");
            return;
        }

        SchemaExtractor extractor = new SchemaExtractor();
        ObjectMapper objectMapper = new ObjectMapper();
        
        // Define directory to save history schemas
        File targetDir = new File("schemas/history");
        if (!targetDir.exists()) {
            boolean created = targetDir.mkdirs();
            if (created) {
                System.out.println("Created schemas history directory: " + targetDir.getAbsolutePath());
            }
        }

        // Common timestamp for the execution run
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HHmmss").format(new Date());

        for (String apiKey : apiKeys) {
            String apiName = properties.getProperty(apiKey + ".name", apiKey);
            String apiUrl = properties.getProperty(apiKey + ".url");

            if (apiUrl == null || apiUrl.trim().isEmpty()) {
                System.err.println("URL is not defined for API key: " + apiKey);
                continue;
            }

            System.out.println("================================================");
            System.out.println("Processing API: " + apiName + " (" + apiKey + ")");
            System.out.println("URL: " + apiUrl);
            System.out.println("================================================");

            try {
                // Call URL using existing ApiCaller
                String responseBody = ApiCaller.callUrl(apiUrl);
                
                // Extract shape/schema
                Map<String, Object> schema = extractor.extractSchema(responseBody);
                
                // Construct filename and file path
                String fileName = String.format("%s_%s.json", apiKey, timestamp);
                File schemaFile = new File(targetDir, fileName);
                
                // Save JSON shape to schemas/history
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(schemaFile, schema);
                System.out.println("\nSUCCESS: Saved schema to: " + schemaFile.getPath());
                System.out.println("================================================\n");
                
            } catch (Exception e) {
                System.err.println("Failed to capture and save schema for API key " + apiKey + ": " + e.getMessage());
                e.printStackTrace();
                System.out.println("================================================\n");
            }
        }

        System.out.println("API Contract Schema Capture Runner execution completed.");
    }
}
