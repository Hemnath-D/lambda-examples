package org.hemz;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.AttributeValue;

import java.util.List;
import java.util.Map;

public class OpensearchTransformer implements RequestHandler<DynamodbEvent, Void> {
    @Override
    public Void handleRequest(DynamodbEvent dynamodbEvent, Context context) {
        List<DynamodbEvent.DynamodbStreamRecord> records = dynamodbEvent.getRecords();
        for(DynamodbEvent.DynamodbStreamRecord record: records) {
            Map<String, AttributeValue> newImage = record.getDynamodb().getNewImage();
            if(newImage != null)
                newImage.forEach((k, v) -> System.out.println("Key: " + k + ", " + "Value: " + v));
        }
        return null;
    }
}
