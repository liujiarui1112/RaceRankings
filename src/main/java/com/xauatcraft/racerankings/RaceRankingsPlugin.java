package com.xauatcraft.racerankings;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class RaceRankingsPlugin extends JavaPlugin {
    private final Rotation rotation = new Rotation();
    private BestTimes best;
    private Sidebars sidebars;
    private Rotation.Page page;
    private long ticksToTurn;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        var source = getDataFolder().toPath().toAbsolutePath().resolveSibling("RaceClock/best-times.json");
        best = new BestTimes(source, getLogger());
        sidebars = new Sidebars(getConfig().getBoolean("compact", true));
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, best::refresh, 0, 40);
        Bukkit.getScheduler().runTaskTimer(this, this::show, 1, 20);
    }

    private void show() {
        if (Bukkit.getOnlinePlayers().isEmpty()) {
            sidebars.close();
            return;
        }
        if (!best.ready()) {
            return;
        }
        boolean turn = ticksToTurn <= 0;
        if (turn) {
            page = rotation.advance(best.snapshot());
            ticksToTurn = Rotation.PAGE_TICKS;
        }
        sidebars.update(page, turn);
        ticksToTurn -= 20;
    }

    @Override
    public void onDisable() {
        if (sidebars != null) {
            sidebars.close();
        }
    }
}
