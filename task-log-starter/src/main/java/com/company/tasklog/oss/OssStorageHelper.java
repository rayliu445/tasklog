package com.company.tasklog.oss;

import java.io.File;
import java.io.IOException;

public interface OssStorageHelper {
    String upload(File file, String bizType) throws IOException;

    default long fileSize(File file) {
        return file == null ? 0L : file.length();
    }
}
