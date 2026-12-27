package com.xauatcraft.racerankings;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

final class Sidebars {
    static final String ID = "race_rankings";
    private static final DisplaySlot SLOT = DisplaySlot.SIDEBAR;
    private final Map<Scoreboard, View> views = new IdentityHashMap<>();
    private final boolean compact;

    Sidebars(boolean compact) {
        this.compact = compact;
    }

    void update(Rotation.Page page, boolean changed) {
        Set<Scoreboard> online = new HashSet<>();
        for (var player : Bukkit.getOnlinePlayers()) {
            Scoreboard board = player.getScoreboard();
            online.add(board);
            View view = views.get(board);
            if (view == null || view.objective.getScoreboard() == null) {
                view = new View(board);
                views.put(board, view);
                view.show(page, compact);
            } else if (changed && view.page != page) {
                view.show(page, compact);
            }
        }
        views.entrySet().removeIf(entry -> {
            if (online.contains(entry.getKey())) {
                return false;
            }
            entry.getValue().close();
            return true;
        });
    }

    void close() {
        views.values().forEach(View::close);
        views.clear();
    }

    private static final class View {
        private final Scoreboard board;
        private final Objective objective;
        private String previous;
        private Rotation.Page page;

        View(Scoreboard board) {
            this.board = board;
            Objective existing = board.getObjective(ID);
            objective = existing == null ? board.registerNewObjective(ID, Criteria.DUMMY, Component.empty()) : existing;
            objective.numberFormat(NumberFormat.blank());
        }

        void show(Rotation.Page page, boolean compact) {
            this.page = page;
            SidebarLayout.Layout layout = SidebarLayout.layout(page, compact);
            if (!objective.displayName().equals(layout.title())) {
                objective.displayName(layout.title());
            }
            List<SidebarLayout.Line> lines = layout.lines();
            for (int n = 0; n <= Rotation.PAGE_SIZE; n++) {
                var score = objective.getScore("rr-line-" + n);
                if (n >= lines.size()) {
                    if (score.isScoreSet()) { score.resetScore(); }
                    continue;
                }
                SidebarLayout.Line line = lines.get(n);
                if (!Objects.equals(score.customName(), line.name())) { score.customName(line.name()); }
                if (!Objects.equals(score.numberFormat(), line.number())) { score.numberFormat(line.number()); }
                int order = Rotation.PAGE_SIZE + 1 - n;
                if (score.getScore() != order) { score.setScore(order); }
            }
            Objective displayed = board.getObjective(SLOT);
            if (!objective.equals(displayed)) {
                previous = displayed == null ? null : displayed.getName();
                objective.setDisplaySlot(SLOT);
            }
        }

        void close() {
            if (objective.getScoreboard() == null) {
                return;
            }
            boolean inUse = objective.equals(board.getObjective(SLOT));
            objective.unregister();
            if (inUse && previous != null) {
                Objective restore = board.getObjective(previous);
                if (restore != null) {
                    restore.setDisplaySlot(SLOT);
                }
            }
        }
    }
}
