package model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ResortSkiers {
    private String time;
    private int numSkiers;

    public ResortSkiers(@JsonProperty("time") String time, @JsonProperty("numSkiers") int numSkiers) {
        this.time = time;
        this.numSkiers = numSkiers;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getNumSkiers() {
        return numSkiers;
    }

    public void setNumSkiers(int numSkiers) {
        this.numSkiers = numSkiers;
    }
}