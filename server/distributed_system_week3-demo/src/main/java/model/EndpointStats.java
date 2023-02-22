package model;

public class EndpointStats {
    private String URL;
    private String operation;
    private int mean;
    private int max;

    public EndpointStats(String URL, String operation, int mean, int max) {
        this.URL = URL;
        this.operation = operation;
        this.mean = mean;
        this.max = max;
    }

    public String getURL() {
        return URL;
    }

    public String getOperation() {
        return operation;
    }

    public int getMean() {
        return mean;
    }

    public int getMax() {
        return max;
    }
}
