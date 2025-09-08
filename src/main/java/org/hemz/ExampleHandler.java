package org.hemz;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ExampleHandler implements RequestHandler<Map<String, Object>, Map<String, Object>> {
    private static final ObjectMapper mapper = new ObjectMapper();
    DynamoDbEnhancedClient enhancedClient = DynamoDbEnhancedClient.create();
    DynamoDbTable<Video> videoTable = enhancedClient.table("video", TableSchema.fromBean(Video.class));

    @Override
    public Map<String, Object> handleRequest(Map<String, Object> stringObjectMap, Context context) {
        try {
            context.getLogger().log("Raw Input: " + mapper.writeValueAsString(stringObjectMap));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        Video video = new Video();
        String videoId = UUID.randomUUID().toString();
        video.setId(videoId);
        video.setDescription("Random Description");
        video.setEpoch(1234);
        videoTable.putItem(video);

        // Create S3 client (region can be omitted if set via Lambda environment)
        S3Client s3 = S3Client.builder().build();

        // Put the object
        s3.putObject(
                PutObjectRequest.builder()
                        .bucket("raw-video-bucket-hemd-123")
                        .key(videoId)
                        .build(),
                RequestBody.fromString(videoId, StandardCharsets.UTF_8)
        );


        Map<String, Object> response = new HashMap<>();
        response.put("body", "{\"test\":" + videoId + "}");
        return response;
    }
}
