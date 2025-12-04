package com.absensi.simkuliahbackend.scheduler.jobs;

import com.absensi.simkuliahbackend.config.properties.CloudProperties;
import com.absensi.simkuliahbackend.repository.UserRepository;
import com.absensi.simkuliahbackend.service.minio.ObjectStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImageCleanupScheduler {

    private final ObjectStorageService objectStorageService;
    private final UserRepository userRepository;
    private final CloudProperties cloudProperties;

    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupOrphanedImages(){
        var bucketName = cloudProperties.s3().defaultBuckets().getFirst();
        log.info("Starting cleanup job for bucket: {}", bucketName);

        var storedFiles = objectStorageService.listObjects(bucketName);
        if(storedFiles.isEmpty()) return;

        var dbUrls = userRepository.findAllProfilePictureUrls();

        var usedFileNames = dbUrls.stream()
            .map(url -> url.substring(url.lastIndexOf("/") + 1))
            .collect(Collectors.toSet());

        var deletedCount = 0;
        var oneHourAgo = ZonedDateTime.now().minusHours(1);

        for (var item : storedFiles){
            String fileName = item.objectName();

            if(!usedFileNames.contains(fileName)){
                if(item.lastModified().isBefore(oneHourAgo)){
                    log.info("Deleting orphaned file: {}", fileName);
                    objectStorageService.deleteFile(fileName, bucketName);
                    deletedCount++;
                }
            }
        }
        log.info("Cleanup job finished. Deleted {} orphaned files.", deletedCount);
    }
}
