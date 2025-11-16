package academy.entity.statistics;

import java.io.Serializable;

public class ResourceStat implements Serializable {
    private String resource;
    private int totalRequestsCount;

    public ResourceStat(String resource, int totalRequestCount) {
        this.resource = resource;
        this.totalRequestsCount = totalRequestCount;
    }

    public String getResource() {
        return resource;
    }

    public void setResource(String resource) {
        this.resource = resource;
    }

    public int getTotalRequestsCount() {
        return totalRequestsCount;
    }

    public void setTotalRequestsCount(int totalRequestCount) {
        this.totalRequestsCount = totalRequestCount;
    }
}
