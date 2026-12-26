package com.company.taskcenter.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
public class FileDownloadController {

    @Value("${tasklog.oss.local-dir:./data/oss}")
    private String localDir;

    @GetMapping("/files/**")
    public ResponseEntity<Resource> download(HttpServletRequest request) {
        String pathWithin = (String) request.getAttribute(org.springframework.web.servlet.HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        if (pathWithin == null || !pathWithin.startsWith("/files/")) {
            return ResponseEntity.notFound().build();
        }
        String key = pathWithin.substring("/files/".length());
        try {
            key = java.net.URLDecoder.decode(key, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
        if (!StringUtils.hasText(key) || key.contains("..")) {
            return ResponseEntity.badRequest().build();
        }
        Path base = Paths.get(localDir).toAbsolutePath().normalize();
        Path target = base.resolve(key).normalize();
        if (!target.startsWith(base)) {
            return ResponseEntity.badRequest().build();
        }
        File file = target.toFile();
        if (!file.exists() || !file.isFile()) {
            return ResponseEntity.notFound().build();
        }
        String filename = URLEncoder.encode(file.getName(), StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new FileSystemResource(file));
    }
}
