package org.example.minio;

import io.minio.MinioClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;

@ApplicationScoped
public class MinioClientProducer {

    @Inject
    MinioConfig minioConfig;

    @Produces
    public MinioClient produceMinioClient() {
        return MinioClient.builder()
                .endpoint(minioConfig.getMinioUrl())
                .credentials(minioConfig.getLogin(), minioConfig.getPassword())
                .build();
    }
}
