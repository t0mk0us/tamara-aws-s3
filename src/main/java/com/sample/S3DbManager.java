package com.sample;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service // <-- Tells Spring Boot to control this class lifecycle
public class S3DbManager {
    private final S3Client s3Client;
    private final String bucketName;
    private final String fileKey;
    private final ObjectMapper objectMapper;

    // Spring injects these configurations automatically from application.properties
    public S3DbManager(
            @Value("${aws.s3.bucket}") String bucketName,
            @Value("${aws.s3.region}") String region) {
        this.s3Client = S3Client.builder()
                .region(Region.of(region))
                .build();
        this.bucketName = bucketName;
        this.fileKey = "database/java-users.json";
        this.objectMapper = new ObjectMapper();
    }

    public List<User> readUsers() {
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileKey)
                    .build();

            String jsonContent = s3Client.getObject(getObjectRequest, ResponseTransformer.toBytes()).asUtf8String();
            Map<String, List<User>> data = objectMapper.readValue(jsonContent, new TypeReference<>() {});
            return data.getOrDefault("users", new ArrayList<>());
        } catch (S3Exception e) {
            if (e.statusCode() == 404) return new ArrayList<>();
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to read database from S3", e);
        }
    }

    public void addUser(User newUser) {
        if (newUser.name() == null || newUser.name().length() < 2) {
            throw new IllegalArgumentException("Name must be at least 2 characters long");
        }
        List<User> currentUsers = readUsers();
        currentUsers.add(newUser);
        saveDatabaseToS3(currentUsers);
    }

    public void deleteUser(long userId) {
        List<User> currentUsers = readUsers();
        boolean removed = currentUsers.removeIf(user -> user.id() == userId);
        if (!removed) throw new IllegalArgumentException("User with ID " + userId + " not found.");
        saveDatabaseToS3(currentUsers);
    }
    
    public void updateUser(User modifiedUser) {
    	List<User> currentUsers = readUsers();
    	User currentUser;
    	
    	for(int i = 0; i < currentUsers.size(); i++) {
    		
    		if (currentUsers.get(i).id() == modifiedUser.id()) {
    			try {
    				currentUser = currentUsers.set(i, modifiedUser);
    				break;
    			} catch (Exception e) {
    				throw new RuntimeException("Failed update User with ID " + i, e);
    			}
    		}
    	}
        saveDatabaseToS3(currentUsers);
    }

    private void saveDatabaseToS3(List<User> userList) {
        try {
            Map<String, List<User>> schemaWrapper = Map.of("users", userList);
            String freshJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(schemaWrapper);

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileKey)
                    .contentType("application/json")
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromString(freshJson));
        } catch (Exception e) {
            throw new RuntimeException("Failed to write to S3", e);
        }
    }
}
