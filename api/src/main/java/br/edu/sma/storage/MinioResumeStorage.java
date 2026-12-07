package br.edu.sma.storage;

import br.edu.sma.config.SmaProperties;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;

@Component
public class MinioResumeStorage implements ResumeStorage {
    private static final String PDF = "application/pdf";

    private final MinioClient minio;
    private final String bucket;
    private volatile boolean bucketReady;

    public MinioResumeStorage(MinioClient minio, SmaProperties properties) {
        this.minio = minio;
        this.bucket = properties.minio().bucket();
    }

    @Override
    public void store(String objectKey, byte[] pdf) {
        try {
            ensureBucket();
            minio.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectKey)
                    .contentType(PDF)
                    .stream(new ByteArrayInputStream(pdf), pdf.length, -1)
                    .build());
        } catch (Exception exception) {
            throw new StorageException("Não foi possível salvar o currículo no armazenamento.", exception);
        }
    }

    @Override
    public byte[] load(String objectKey) {
        try (GetObjectResponse object = minio.getObject(
                GetObjectArgs.builder().bucket(bucket).object(objectKey).build())) {
            return object.readAllBytes();
        } catch (Exception exception) {
            throw new StorageException("Não foi possível ler o currículo do armazenamento.", exception);
        }
    }

    private void ensureBucket() throws Exception {
        if (bucketReady) {
            return;
        }
        synchronized (this) {
            if (!minio.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                minio.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            bucketReady = true;
        }
    }
}
