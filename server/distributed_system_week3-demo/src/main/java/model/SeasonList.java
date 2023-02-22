package model;

import java.util.Arrays;
import java.util.List;


public class SeasonList {
    private List<Season> seasons;


    public SeasonList() {
    }


    static public SeasonList getInstance() {
        SeasonList seasonList = new SeasonList();
        seasonList.seasons = Arrays.asList(new Season ("2018"), new Season("2019"));
        return seasonList;

    }


}
