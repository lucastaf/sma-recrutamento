package br.edu.sma.storage;

import br.edu.sma.exception.StorageUnavailableException;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;

/** Armazena os PDFs originais dos currículos no MinIO (bucket configurado por ambiente). */
@Service
public class StorageService {
    private static final Logger log = LoggerFactory.getLogger(StorageService.class);

    private final MinioClient client;
    private final String bucket;
    private volatile boolean bucketReady;

    public StorageService(
            @Value("${sma.minio.endpoint}") String endpoint,
            @Value("${sma.minio.access-key}") String accessKey,
            @Value("${sma.minio.secret-key}") String secretKey,
            @Value("${sma.minio.bucket}") String bucket) {
        this.client = MinioClient.builder().endpoint(endpoint).credentials(accessKey, secretKey).build();
        this.bucket = bucket;
    }

    public void put(String key, byte[] content, String contentType) {
        try {
            ensureBucket();
            client.putObject(PutObjectArgs.builder().bucket(bucket).object(key)
                    .stream(new ByteArrayInputStream(content), content.length, -1)
                    .contentType(contentType).build());
        } catch (Exception e) {
            throw new StorageUnavailableException("Não foi possível salvar o currículo no armazenamento.", e);
        }
    }

    public byte[] get(String key) {
        try (GetObjectResponse response = client.getObject(GetObjectArgs.builder().bucket(bucket).object(key).build())) {
            return response.readAllBytes();
        } catch (Exception e) {
            throw new StorageUnavailableException("Não foi possível ler o currículo no armazenamento.", e);
        }
    }

    private void ensureBucket() throws Exception {
        if (bucketReady) {
            return;
        }
        synchronized (this) {
            if (!bucketReady) {
                if (!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                    client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                    log.info("Bucket '{}' criado no MinIO", bucket);
                }
                bucketReady = true;
            }
        }
    }
}
