package model;

import java.util.Arrays;
import java.util.List;


public class ResortList {
    private List<Resort> resorts = null;


    public ResortList() {
    }


    static public ResortList createExample() {
        ResortList resorts = new ResortList();
        resorts.resorts = Arrays.asList(new Resort("the whistler", 1), new Resort("Vail", 2));
        return resorts;
    }
}
