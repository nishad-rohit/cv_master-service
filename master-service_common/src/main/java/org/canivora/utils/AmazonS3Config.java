package org.canivora.utils;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3Client;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class AmazonS3Config {
    private static AmazonS3 amazonS3 = null;

    @Value("${amazon.s3.properties.access-key}")
    private String accessKey;

    @Value("${amazon.s3.properties.secret-key}")
    private String secretKey;

    private void init() {
        AWSCredentials awsCredentials = new BasicAWSCredentials(accessKey, secretKey);
        ClientConfiguration clientConfiguration = new ClientConfiguration();
        clientConfiguration.setConnectionTimeout(5000);
        clientConfiguration.setSocketTimeout(5000);

        amazonS3 =
                AmazonS3Client
                        .builder()
                        .withClientConfiguration(clientConfiguration)
                        .withRegion(Regions.AP_SOUTH_1)
                        .withCredentials(new AWSStaticCredentialsProvider(awsCredentials))
                        .build();
    }

    public AmazonS3 getAmazonS3Instance() {
        if (amazonS3 == null) {
            synchronized (AmazonS3Config.class) {
                if (amazonS3 == null) { // Add braces here
                    init();
                }
                return amazonS3;
            }
        }
        return amazonS3;
    }
}

