package com.company.taskcenter.oss;

import java.time.LocalDateTime;

public interface OssPresignService {
    PresignedResult presign(String fileKey, LocalDateTime expireTime);
}
