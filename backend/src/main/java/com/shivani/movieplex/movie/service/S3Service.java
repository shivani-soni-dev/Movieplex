package com.shivani.movieplex.movie.service;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.time.Duration;
import java.util.List;

@Service
public class S3Service {

    private final S3Presigner s3Presigner;
    private final S3Client s3Client;


    @Value("${aws.s3.bucket}")
    private String bucketName;

    public S3Service(S3Presigner s3Presigner,S3Client s3Client) {
        this.s3Presigner = s3Presigner;
        this.s3Client = s3Client;
    }

    public String getPosterUrl(String posterKey){

        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(posterKey)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(15))
                .getObjectRequest(getObjectRequest)
                .build();

        return s3Presigner.presignGetObject(presignRequest)
                .url()
                .toString();

    }

    // Get all object keys from S3
    public List<String> getAllPosterKeys() {

        ListObjectsV2Request request = ListObjectsV2Request.builder()
                .bucket(bucketName)
                .build();


        //Connects to your S3 bucket.
        //Retrieves its objects, including objects across multiple pages.
        //Extracts their keys (filenames and any folder prefixes).
        //Returns them as a Java List<String>.
        return s3Client.listObjectsV2Paginator(request)
                .contents()
                .stream()
                .map(object -> object.key())
                .toList();
    }
}
