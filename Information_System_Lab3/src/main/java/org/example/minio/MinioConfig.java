package org.example.minio;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@Getter
@NoArgsConstructor
@ApplicationScoped
public class MinioConfig {

    @Inject
    @ConfigProperty(name="minio_url", defaultValue = "http://localhost:9000")
    private String minioUrl;

    @Inject
    @ConfigProperty(name = "minio.accessKey", defaultValue = "minioadmin")
    private String login;

    @Inject
    @ConfigProperty(name = "minio.secretKey", defaultValue = "minioadmin")
    private String password;
}
