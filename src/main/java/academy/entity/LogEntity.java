package academy.entity;

import java.time.ZonedDateTime;

public record LogEntity(
        String remoteAddress,
        String remoteUser,
        ZonedDateTime zonedDateTime,
        String method,
        String path,
        String protocol,
        int status,
        long bodyBytesSent,
        String httpReferer,
        String httpUserAgent) {}
