package com.example.eventapp;

import android.os.Bundle;

public class FilterSortState {

    public static final int FILTER_NONE = 0;
    public static final int FILTER_FUTURE = 1;
    public static final int FILTER_PAST = 2;
    public static final int FILTER_BY_ORGANIZER = 3;
    public static final int FILTER_BY_GUEST = 4;

    public static final int SORT_DATE = 0;
    public static final int SORT_ORGANIZER = 1;
    public static final int SORT_GUESTS = 2;

    public int filterType = FILTER_NONE;
    public int sortType = SORT_DATE;
    public long personId = -1; // используется для organizer/guest фильтра

    public Bundle toBundle() {
        Bundle b = new Bundle();
        b.putInt("filterType", filterType);
        b.putInt("sortType", sortType);
        b.putLong("personId", personId);
        return b;
    }

    public static FilterSortState fromBundle(Bundle b) {
        FilterSortState s = new FilterSortState();
        if (b == null) return s;
        s.filterType = b.getInt("filterType", FILTER_NONE);
        s.sortType = b.getInt("sortType", SORT_DATE);
        s.personId = b.getLong("personId", -1);
        return s;
    }
}
