package academy.entity.statistics;

import java.util.List;

public class Statistics {
    private List<String> files;
    private int totalRequestCount;
    private ResponseSizeInBytes responseSizeInBytes;
    private List<ResourceStat> resources;
    private List<ResponseCode> responseCodes;
    private List<RequestPerDate> requestsPerDate;
    private List<String> uniqueProtocols;

    public Statistics(
            List<String> files,
            int totalRequestCount,
            ResponseSizeInBytes responseSizeInBytes,
            List<ResourceStat> resources,
            List<ResponseCode> responseCodes,
            List<RequestPerDate> requestsPerDate,
            List<String> uniqueProtocols) {
        this.files = files;
        this.totalRequestCount = totalRequestCount;
        this.responseSizeInBytes = responseSizeInBytes;
        this.resources = resources;
        this.responseCodes = responseCodes;
        this.requestsPerDate = requestsPerDate;
        this.uniqueProtocols = uniqueProtocols;
    }

    public void setRequestsPerDate(List<RequestPerDate> requestsPerDate) {
        this.requestsPerDate = requestsPerDate;
    }

    public void setFiles(List<String> files) {
        this.files = files;
    }

    public void setTotalRequestCount(int totalRequestCount) {
        this.totalRequestCount = totalRequestCount;
    }

    public void setResponseSizeInBytes(ResponseSizeInBytes responseSizeInBytes) {
        this.responseSizeInBytes = responseSizeInBytes;
    }

    public void setResources(List<ResourceStat> resources) {
        this.resources = resources;
    }

    public void setResponseCodes(List<ResponseCode> responseCodes) {
        this.responseCodes = responseCodes;
    }

    public void setUniqueProtocols(List<String> uniqueProtocols) {
        this.uniqueProtocols = uniqueProtocols;
    }
}
