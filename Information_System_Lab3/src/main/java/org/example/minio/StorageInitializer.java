package org.example.minio;

import io.minio.BucketExistsArgs;
import io.minio.MinioClient;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.logging.Logger;

@ApplicationScoped
public class StorageInitializer {

    @Inject
    MinioClient minioClient;

    @Inject
    StorageConfig storageConfig;

    private static final Logger logger = Logger.getLogger(StorageInitializer.class.getName());

    @PostConstruct
    public void init() {
        String bucketName = storageConfig.getImportsBucket();
        try {
            minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        } catch (Exception e) {
            logger.warning("Ошибка инициализации бакета" + e.getMessage());
        }
    }
}

