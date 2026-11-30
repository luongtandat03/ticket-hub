/*
 * @ (#) S3Config.java       1.0     11/16/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.config.aws;
/*
 * @author: Luong Tan Dat
 * @date: 11/16/2026
 */

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Configuration
public class S3Config {

    @Bean
    public S3Client s3Client(@Value("${aws.region}") String region,
                             @Value("${aws.access-key-id}") String accessKeyId,
                             @Value("${aws.secret-access-key}") String secretAccessKey) {
        var builder = S3Client.builder().region(Region.of(region));

        if (!accessKeyId.isBlank()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(accessKeyId, secretAccessKey)));
        }

        return builder.build();
    }

    @Bean
    public S3Presigner s3Presigner(@Value("${aws.region}") String region,
                                   @Value("${aws.access-key-id}") String accessKeyId,
                                   @Value("${aws.secret-access-key}") String secretAccessKey) {
        var builder = S3Presigner.builder().region(Region.of(region));

        if (!accessKeyId.isBlank()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(accessKeyId, secretAccessKey)));
        }

        return builder.build();
    }
}
