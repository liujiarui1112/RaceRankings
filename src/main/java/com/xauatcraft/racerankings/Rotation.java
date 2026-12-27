package com.xauatcraft.racerankings;

import com.xauatcraft.racerankings.BestTimes.Race;
import com.xauatcraft.racerankings.BestTimes.Time;

import java.util.List;
import java.util.Map;

final class Rotation {
    static final int PAGE_SIZE = 10;
    static final long PAGE_TICKS = 200;
    private static final Race[] EVENTS = Race.values();

    record Page(Race race, int offset, List<Time> rows) {}

    private int index = -1;
    private int offset;
    private List<Time> times = List.of();

    Page advance(Map<Race, List<Time>> available) {
        if (index < 0 || times.size() - offset <= PAGE_SIZE) {
            index = (index + 1) % EVENTS.length;
            offset = 0;
            times = available.getOrDefault(EVENTS[index], List.of());
        } else {
            offset += PAGE_SIZE;
        }
        int end = offset + Math.min(PAGE_SIZE, times.size() - offset);
        return new Page(EVENTS[index], offset, times.subList(offset, end));
    }
}
