package cn.yanyuting.yytmod;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/**
 * 侧边栏（记分板）自定义渲染，对应原 SidebarMod 的 GuiSidebar。
 */
public final class SidebarRenderer {
    public static boolean enabled = true;
    public static boolean shadow = false;
    public static float scale = 1.0f;
    public static int offsetX = 0;
    public static int offsetY = 0;
    public static int color = 0x000000;
    public static int alpha = 50;
    public static boolean chromaEnabled = false;
    public static int chromaSpeed = 2;

    public static int sidebarX;
    public static int sidebarY;
    public static int sidebarWidth;
    public static int sidebarHeight;

    private SidebarRenderer() {
    }

    public static boolean contains(double mouseX, double mouseY) {
        return mouseX > sidebarX - 2 && mouseX < sidebarX + sidebarWidth + 1
                && mouseY > sidebarY - sidebarHeight - 9 && mouseY < sidebarY;
    }

    public static void render(GuiGraphics graphics, Objective objective) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        Scoreboard scoreboard = objective.getScoreboard();

        List<PlayerScoreEntry> scores = new ArrayList<>();
        for (PlayerScoreEntry entry : scoreboard.listPlayerScores(objective)) {
            if (!entry.isHidden()) {
                scores.add(entry);
            }
        }
        scores.sort(Comparator.comparingInt(PlayerScoreEntry::value).reversed());
        if (scores.size() > 15) {
            scores = new ArrayList<>(scores.subList(0, 15));
        }

        Component title = objective.getDisplayName();
        int width = font.width(title);
        List<Component> names = new ArrayList<>();
        for (PlayerScoreEntry entry : scores) {
            PlayerTeam team = scoreboard.getPlayersTeam(entry.owner());
            Component name = PlayerTeam.formatNameForTeam(team, entry.ownerName());
            names.add(name);
            width = Math.max(width, font.width(name));
        }

        int height = scores.size() * 9;
        int x = graphics.guiWidth() - width - 3 + offsetX;
        int y = graphics.guiHeight() / 2 + height / 3 + offsetY;

        sidebarX = x;
        sidebarY = y;
        sidebarWidth = width;
        sidebarHeight = height;

        int scalePointX = x + width;
        int scalePointY = y - height / 2;

        graphics.pose().pushPose();
        graphics.pose().translate(scalePointX, scalePointY, 0.0f);
        graphics.pose().scale(scale, scale, 1.0f);
        graphics.pose().translate(-scalePointX, -scalePointY, 0.0f);

        int topRowY = y - scores.size() * 9;
        for (int i = 0; i < scores.size(); i++) {
            int rowY = y - (scores.size() - i) * 9;
            graphics.fill(x - 2, rowY, x + width + 1, rowY + 9, getColor(false));
            graphics.drawString(font, names.get(i), x, rowY + 1, 0x20FFFFFF, shadow);
        }
        if (!scores.isEmpty()) {
            graphics.fill(x - 2, topRowY - 9 - 1, x + width + 1, topRowY - 1, getColor(true));
            graphics.fill(x - 2, topRowY - 1, x + width + 1, topRowY, getColor(false));
            graphics.drawString(font, title, x + (width - font.width(title)) / 2, topRowY - 9 + 1, 0x20FFFFFF, shadow);
        }

        graphics.pose().popPose();
    }

    public static int getColor(boolean darker) {
        int rgb = color;
        if (chromaEnabled) {
            long time = 10000L / Math.max(1, chromaSpeed);
            rgb = Color.HSBtoRGB((float) (System.currentTimeMillis() % time) / (float) time, 0.8f, 0.8f);
        }
        return withAlpha(rgb, darker ? Math.min(255, alpha + 10) : alpha);
    }

    private static int withAlpha(int rgb, int a) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
