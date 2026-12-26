package com.company.tasklog.oss;

import org.springframework.beans.factory.annotation.Value;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.UUID;

public class LocalOssStorageHelper implements OssStorageHelper {

    @Value("${tasklog.oss.local-dir:${java.io.tmpdir}/tasklog-oss}")
    private String localDir;

    @Override
    public String upload(File file, String bizType) throws IOException {
        String safeBizType = (bizType == null || bizType.isBlank()) ? "default" : bizType;
        String date = LocalDate.now().toString();
        String key = safeBizType + "/" + date + "/" + UUID.randomUUID() + "-" + file.getName();
        Path target = Paths.get(localDir, key.split("/"));
        Files.createDirectories(target.getParent());
        Files.copy(file.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        return key;
    }
}
