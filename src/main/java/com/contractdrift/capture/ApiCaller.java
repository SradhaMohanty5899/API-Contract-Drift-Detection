package com.contractdrift.capture;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class ApiCaller {

    /**
     * Calls the specified URL using REST Assured and prints the raw JSON response to the console.
     * 
     * @param url the endpoint URL to call
     * @return the raw JSON response body
     */
    public static String callUrl(String url) {
        System.out.println("Sending GET request to: " + url);
        try {
            Response response = RestAssured.get(url);
            
            System.out.println("\n--- Response Headers ---");
            System.out.println("Status Code: " + response.getStatusCode());
            System.out.println("Content-Type: " + response.contentType());
            
            System.out.println("\n--- Raw JSON Response Body ---");
            System.out.println(response.asPrettyString());
            
            return response.asString();
        } catch (Exception e) {
            System.err.println("An error occurred while calling the API: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to call API endpoint: " + url, e);
        }
    }

    public static void main(String[] args) {
        // Default URL if none provided via command line arguments
        String url = "https://jsonplaceholder.typicode.com/posts/1";
        
        if (args.length > 0 && args[0] != null && !args[0].trim().isEmpty()) {
            url = args[0];
        }
        
        callUrl(url);
    }
}
