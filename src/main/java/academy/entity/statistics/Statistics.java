package academy.entity.statistics;

import java.io.Serializable;
import java.util.List;

public record Statistics(
        List<String> files,
        int totalRequestsCount,
        ResponseSizeInBytes responseSizeInBytes,
        List<ResourceStat> resources,
        List<ResponseCode> responseCodes,
        List<RequestPerDate> requestsPerDate,
        List<String> uniqueProtocols)
        implements Serializable {}
