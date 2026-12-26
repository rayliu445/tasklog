package com.company.taskcenter.oss;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class LocalOssPresignService implements OssPresignService {

    @Value("${tasklog.oss.base-url:http://localhost:8081}")
    private String baseUrl;

    @Override
    public PresignedResult presign(String fileKey, LocalDateTime expireTime) {
        if (fileKey == null || fileKey.isBlank()) {
            return new PresignedResult(null, true);
        }
        LocalDateTime now = LocalDateTime.now();
        if (expireTime != null && now.isAfter(expireTime)) {
            return new PresignedResult(null, true);
        }
        long expires = now.plusMinutes(15).toEpochSecond(ZoneOffset.ofHours(8));
        String url = baseUrl + "/files/" + fileKey + "?expires=" + expires + "&signature=mock";
        return new PresignedResult(url, false);
    }
}
