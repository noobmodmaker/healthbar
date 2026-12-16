package com.example.robloxhealthhud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = RobloxHealthHUD.MOD_ID,
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class HealthHudOverlay {
    // Ten vanilla hearts occupy about 90 GUI pixels across.
    private static final int BAR_WIDTH = 90;
    private static final int BAR_HEIGHT = 8;
    private static final int BACKGROUND = 0xD9000000;
    private static final int BORDER = 0xFF777777;
    private static final int TEXT = 0xFFFFFFFF;

    private HealthHudOverlay() {}

    @SubscribeEvent
    public static void onHealthOverlay(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() != VanillaGuiOverlay.PLAYER_HEALTH.type()) {
            return;
        }

        // Replace the vanilla heart row with a compact continuous bar.
        event.setCanceled(true);

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }

        GuiGraphics gui = event.getGuiGraphics();
        float health = minecraft.player.getHealth();
        float maxHealth = Math.max(1.0F, minecraft.player.getMaxHealth());
        float ratio = Mth.clamp(health / maxHealth, 0.0F, 1.0F);

        // Continuous red -> yellow -> green colour transition.
        // This changes shade for every health change, not only at fixed thresholds.
        int fillColor = healthColor(ratio);

        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();

        // Align to the vanilla heart row's left edge and keep its compact width.
        int x = screenWidth / 2 - 91;
        int y = screenHeight - 39;

        int innerWidth = BAR_WIDTH - 2;
        int fillWidth = Math.round(innerWidth * ratio);

        // Rounded dark track.
        drawCapsule(gui, x, y, BAR_WIDTH, BAR_HEIGHT, BORDER);
        drawCapsule(gui, x + 1, y + 1, BAR_WIDTH - 2, BAR_HEIGHT - 2, BACKGROUND);

        // Rounded leading and trailing ends on the health fill.
        if (fillWidth > 0) {
            drawCapsule(gui, x + 1, y + 1, fillWidth, BAR_HEIGHT - 2, fillColor);
        }

        // Show only remaining health, e.g. "20", never "20/20".
        String label = Integer.toString(Mth.ceil(health));
        int textWidth = minecraft.font.width(label);
        gui.drawString(minecraft.font, label,
                x + (BAR_WIDTH - textWidth) / 2, y - 10, TEXT, true);
    }

    private static int healthColor(float ratio) {
        // 0% = red, 50% = yellow, 100% = green, with smooth shades between.
        float r, g, b;
        if (ratio <= 0.5F) {
            float t = ratio * 2.0F;
            r = 1.0F;
            g = t;
            b = 0.12F * (1.0F - t);
        } else {
            float t = (ratio - 0.5F) * 2.0F;
            r = 1.0F - t * 0.78F;
            g = 1.0F;
            b = 0.12F + t * 0.12F;
        }
        int ri = Math.round(r * 255.0F);
        int gi = Math.round(g * 255.0F);
        int bi = Math.round(b * 255.0F);
        return 0xFF000000 | (ri << 16) | (gi << 8) | bi;
    }

    // Draws a small pixel-rounded capsule using horizontal scan lines.
    private static void drawCapsule(GuiGraphics gui, int x, int y, int width, int height, int color) {
        if (width <= 0 || height <= 0) return;
        int radius = Math.min(height / 2, width / 2);
        for (int row = 0; row < height; row++) {
            int inset = 0;
            if (row < radius) {
                int dy = radius - row;
                inset = radius - (int) Math.floor(Math.sqrt(radius * radius - dy * dy));
            } else if (row >= height - radius) {
                int dy = row - (height - radius - 1);
                inset = radius - (int) Math.floor(Math.sqrt(radius * radius - dy * dy));
            }
            gui.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
        }
    }
}
