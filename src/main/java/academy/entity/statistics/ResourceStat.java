package academy.entity.statistics;

public class ResourceStat {
    private String resource;
    private int totalRequestCount;

    public ResourceStat(String resource, int totalRequestCount) {
        this.resource = resource;
        this.totalRequestCount = totalRequestCount;
    }

    public String getResource() {
        return resource;
    }

    public void setResource(String resource) {
        this.resource = resource;
    }

    public int getTotalRequestCount() {
        return totalRequestCount;
    }

    public void setTotalRequestCount(int totalRequestCount) {
        this.totalRequestCount = totalRequestCount;
    }
}
