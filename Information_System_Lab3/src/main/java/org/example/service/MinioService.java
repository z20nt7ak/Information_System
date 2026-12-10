package org.example.service;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.minio.StorageConfig;

import java.io.ByteArrayInputStream;

@ApplicationScoped
public class MinioService {

    @Inject
    MinioClient minioClient;

    @Inject
    StorageConfig storageConfig;

    public void save(String objectKey, byte[] content) throws Exception {
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(storageConfig.getImportsBucket())
                        .object(objectKey)
                        .stream(new ByteArrayInputStream(content), -1, 10 * 1024 * 1024)
                        .contentType("application/octet-stream")
                        .build()
        );
    }

    public byte[] get(String objectKey) throws Exception {
        return minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(storageConfig.getImportsBucket())
                        .object(objectKey)
                        .build()
        ).readAllBytes();
    }

    public void delete(String objectKey) throws Exception {
        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(storageConfig.getImportsBucket())
                        .object(objectKey)
                        .build()
        );
    }

    public void deleteFile(String objectKey) throws Exception {
        delete(objectKey);
    }
}
