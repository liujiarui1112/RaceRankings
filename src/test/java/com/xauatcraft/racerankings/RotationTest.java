package com.xauatcraft.racerankings;

import com.xauatcraft.racerankings.BestTimes.Race;
import com.xauatcraft.racerankings.BestTimes.Time;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class RotationTest {
    @TempDir Path directory;

    @Test
    void playsAllPagesOfEachRaceBeforeRepeating() {
        Map<Race, List<Time>> data = Map.of(Race.FLIGHT, results(23), Race.BOAT, results(11), Race.PARKOUR, results(2));
        var rotation = new Rotation();
        assertPage(rotation.advance(data), Race.FLIGHT, 0, 10);
        assertPage(rotation.advance(data), Race.FLIGHT, 10, 10);
        assertPage(rotation.advance(data), Race.FLIGHT, 20, 3);
        assertPage(rotation.advance(data), Race.BOAT, 0, 10);
        assertPage(rotation.advance(data), Race.BOAT, 10, 1);
        assertPage(rotation.advance(data), Race.PARKOUR, 0, 2);
        assertPage(rotation.advance(data), Race.FLIGHT, 0, 10);
        assertEquals(200, Rotation.PAGE_TICKS);
    }

    @Test
    void finishesExistingRacePagesBeforeUsingNewSnapshot() {
        var rotation = new Rotation();
        assertPage(rotation.advance(Map.of(Race.FLIGHT, results(11))), Race.FLIGHT, 0, 10);
        assertPage(rotation.advance(Map.of(Race.FLIGHT, results(2))), Race.FLIGHT, 10, 1);
        assertPage(rotation.advance(Map.of()), Race.BOAT, 0, 0);
        assertPage(rotation.advance(Map.of()), Race.PARKOUR, 0, 0);
        assertPage(rotation.advance(Map.of(Race.FLIGHT, results(2))), Race.FLIGHT, 0, 2);
    }

    @Test
    void keepsFastestRecordAndOrdersTiesByCompletionTime() throws Exception {
        Path file = directory.resolve("best-times.json");
        Files.writeString(file, """
                {"schemaVersion":1,"bestTimes":[
                {"gameId":"elytra","playerUuid":"00000000-0000-0000-0000-000000000001","playerName":"Old","bestTimeMs":5000,"achievedAt":"2026-12-14T09:00:00Z"},
                {"gameId":"elytra","playerUuid":"00000000-0000-0000-0000-000000000001","playerName":"Alex","bestTimeMs":3000,"achievedAt":"2026-12-14T09:10:00Z"},
                {"gameId":"elytra","playerUuid":"00000000-0000-0000-0000-000000000002","playerName":"Steve","bestTimeMs":3000,"achievedAt":"2026-12-14T09:00:00Z"},
                {"gameId":"iceboat","playerUuid":"00000000-0000-0000-0000-000000000001","playerName":"Alex","bestTimeMs":2900,"achievedAt":"2026-12-14T09:20:00Z"}]}
                """);
        var source = new BestTimes(file, Logger.getAnonymousLogger());
        source.refresh();
        assertTrue(source.ready());
        assertEquals(List.of("Steve", "Alex"), source.snapshot().get(Race.FLIGHT).stream().map(Time::name).toList());
        assertEquals(2900, source.snapshot().get(Race.BOAT).getFirst().millis());
        assertEquals("01:23:045", SidebarLayout.time(83_045));
        assertEquals("100:00:000", SidebarLayout.time(6_000_000));
        var saved = source.snapshot();
        Files.writeString(file, "incomplete");
        source.refresh();
        assertSame(saved, source.snapshot());
    }

    private static List<Time> results(int size) {
        return IntStream.range(0, size).mapToObj(index -> new Time(new UUID(0, index), "Player" + index, index, Instant.EPOCH)).toList();
    }

    private static void assertPage(Rotation.Page page, Race race, int offset, int size) {
        assertEquals(race, page.race());
        assertEquals(offset, page.offset());
        assertEquals(size, page.rows().size());
        if (size > 0) {
            assertEquals(offset, page.rows().getFirst().millis());
        }
    }
}
