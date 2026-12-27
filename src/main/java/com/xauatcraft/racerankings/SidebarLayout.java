package com.xauatcraft.racerankings;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class SidebarLayout {
    private static final Key ROW_FONT = Key.key("racerankings", "row");
    private static final Key SMALL_FONT = Key.key("racerankings", "small");
    private static final Key TITLE_FONT = Key.key("racerankings", "title");
    private static final int PIXEL = 8;
    private static final char SPACE_ONE = '\ue300';
    private static final char TIGHTEN_ONE = '\ue600';
    private static final int RANK_WIDTH = 8 * PIXEL;
    private static final int NAME_WIDTH = 56 * PIXEL;
    private static final int TIME_WIDTH = 21 * PIXEL;
    private static final int MAX_COMPACT_MINUTES = 100;
    private static final String NO_RESULTS = "暂无完赛成绩";
    private static final NumberFormat BLANK = NumberFormat.blank();
    private static final String[] VANILLA_WIDTHS = {"!',.:;i|", "`l", "\"()*I[]t{}", "<>fk", "", "@~"};

    record Line(Component name, NumberFormat number) {}
    record Layout(Component title, List<Line> lines) {}
    private record Cell(String glyphs, int width, Key font) {}

    private SidebarLayout() {}

    static String time(long millis) {
        return String.format(Locale.ROOT, "%02d:%02d:%03d", millis / 60_000, millis / 1_000 % 60, millis % 1_000);
    }

    static Layout layout(Rotation.Page page, boolean preferCompact) {
        boolean compact = preferCompact && page.offset() + page.rows().size() <= 999 && page.rows().stream().allMatch(time ->
                time.millis() / 60_000 < MAX_COMPACT_MINUTES && time.name().matches("[!-~]{1,23}")
                        && latin(time.name(), NAME_WIDTH).width <= NAME_WIDTH);
        Component title = Component.text(page.race().title, NamedTextColor.GOLD);
        if (compact) { title = title.font(TITLE_FONT); }
        var result = new ArrayList<Line>();
        result.add(compact ? new Line(compactRow("排名", "玩家名称", "成绩", true), BLANK)
                : new Line(Component.text("排名  │  玩家名称  │", NamedTextColor.GRAY),
                NumberFormat.fixed(Component.text("成绩", NamedTextColor.GRAY))));
        if (page.rows().isEmpty()) {
            Component notice = compact
                    ? Component.text(label(NO_RESULTS).glyphs(), NamedTextColor.GRAY).font(ROW_FONT)
                    : Component.text(NO_RESULTS, NamedTextColor.GRAY);
            result.add(new Line(notice, BLANK));
        }
        for (int index = 0; index < page.rows().size(); index++) {
            var record = page.rows().get(index);
            String rank = Integer.toString(page.offset() + index + 1);
            String duration = time(record.millis());
            result.add(compact ? new Line(compactRow(rank, record.name(), duration, false), BLANK)
                    : new Line(Component.text(rank, NamedTextColor.YELLOW)
                            .append(Component.text("  │  ", NamedTextColor.DARK_GRAY))
                            .append(Component.text(record.name(), NamedTextColor.WHITE))
                            .append(Component.text("  │", NamedTextColor.DARK_GRAY)),
                            NumberFormat.fixed(Component.text(duration, NamedTextColor.AQUA))));
        }
        return new Layout(title, result);
    }

    private static Component compactRow(String rank, String player, String duration, boolean header) {
        NamedTextColor rankColor = header ? NamedTextColor.GRAY : NamedTextColor.YELLOW;
        NamedTextColor playerColor = header ? NamedTextColor.GRAY : NamedTextColor.WHITE;
        NamedTextColor timeColor = header ? NamedTextColor.GRAY : NamedTextColor.AQUA;
        Component separator = Component.text("|" + spacing(-PIXEL), NamedTextColor.GRAY).font(ROW_FONT);
        return Component.empty()
                .append(column(header ? label(rank) : latin(rank, RANK_WIDTH), RANK_WIDTH, rankColor, false))
                .append(separator)
                .append(column(header ? label(player) : latin(player, NAME_WIDTH), NAME_WIDTH, playerColor, false))
                .append(separator)
                .append(column(header ? label(duration) : clock(duration), TIME_WIDTH, timeColor, true));
    }

    private static Cell latin(String value, int span) {
        Cell regular = latin(value, ROW_FONT, 4, 5);
        return regular.width <= span ? regular : latin(value, SMALL_FONT, 3, 4);
    }

    private static Cell latin(String value, Key font, int sourcePixel, int tracking) {
        int width = 0;
        var glyphs = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            int ink = vanillaWidth(character);
            int scaledInk = ink * sourcePixel;
            int advance = scaledInk + tracking;
            // Bitmap providers round to whole GUI pixels before adding one pixel of spacing.
            int nativeAdvance = ((scaledInk + PIXEL / 2) / PIXEL + 1) * PIXEL;
            width += advance;
            glyphs.append(character).append(spacing(advance - nativeAdvance));
        }
        return new Cell(glyphs.toString(), width, font);
    }

    private static int vanillaWidth(char character) {
        for (int i = 0; i < VANILLA_WIDTHS.length; i++) {
            if (VANILLA_WIDTHS[i].indexOf(character) >= 0) { return i + 1; }
        }
        return 5;
    }

    private static Cell label(String value) {
        var glyphs = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            glyphs.append(value.charAt(i)).append(spacing(-PIXEL));
        }
        return new Cell(glyphs.toString(), value.length() * 4 * PIXEL, ROW_FONT);
    }

    private static Cell clock(String value) {
        int width = 0;
        var glyphs = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            int advance = character == ':' ? 7 : 22;
            int nativeAdvance = character == ':' ? 2 * PIXEL : 4 * PIXEL;
            glyphs.append(character).append(spacing(advance - nativeAdvance));
            width += advance;
        }
        return new Cell(glyphs.toString(), width, ROW_FONT);
    }

    private static Component column(Cell cell, int span, NamedTextColor color, boolean rightAligned) {
        int empty = span - cell.width;
        int left = rightAligned ? empty : empty / 2;
        return Component.text(spacing(left) + cell.glyphs + spacing(empty - left), color).font(cell.font);
    }

    private static String spacing(int units) {
        if (units == 0) { return ""; }
        return Character.toString(units > 0 ? SPACE_ONE + units - 1 : TIGHTEN_ONE - units - 1);
    }
}
