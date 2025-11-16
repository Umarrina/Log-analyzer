package academy.entity.statistics;

import java.io.Serializable;
import java.util.List;

public class Statistics implements Serializable {
    private List<String> files;
    private int totalRequestsCount;
    private ResponseSizeInBytes responseSizeInBytes;
    private List<ResourceStat> resources;
    private List<ResponseCode> responseCodes;
    private List<RequestPerDate> requestsPerDate;
    private List<String> uniqueProtocols;

    public Statistics(
            List<String> files,
            int totalRequestsCount,
            ResponseSizeInBytes responseSizeInBytes,
            List<ResourceStat> resources,
            List<ResponseCode> responseCodes,
            List<RequestPerDate> requestsPerDate,
            List<String> uniqueProtocols) {
        this.files = files;
        this.totalRequestsCount = totalRequestsCount;
        this.responseSizeInBytes = responseSizeInBytes;
        this.resources = resources;
        this.responseCodes = responseCodes;
        this.requestsPerDate = requestsPerDate;
        this.uniqueProtocols = uniqueProtocols;
    }

    public List<String> getFiles() {
        return files;
    }

    public int getTotalRequestsCount() {
        return totalRequestsCount;
    }

    public ResponseSizeInBytes getResponseSizeInBytes() {
        return responseSizeInBytes;
    }

    public List<ResourceStat> getResources() {
        return resources;
    }

    public List<ResponseCode> getResponseCodes() {
        return responseCodes;
    }

    public List<RequestPerDate> getRequestsPerDate() {
        return requestsPerDate;
    }

    public List<String> getUniqueProtocols() {
        return uniqueProtocols;
    }

    public void setRequestsPerDate(List<RequestPerDate> requestsPerDate) {
        this.requestsPerDate = requestsPerDate;
    }

    public void setFiles(List<String> files) {
        this.files = files;
    }

    public void setTotalRequestCount(int totalRequestCount) {
        this.totalRequestsCount = totalRequestCount;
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
