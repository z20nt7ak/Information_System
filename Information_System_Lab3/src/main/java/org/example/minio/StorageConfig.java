package org.example.minio;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@Getter
@NoArgsConstructor
@ApplicationScoped
public class StorageConfig {
    @Inject
    @ConfigProperty(name = "storage.importsBucket", defaultValue = "imports")
    private String importsBucket;
}
