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
    private static final int BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 9;
    private static final int BACKGROUND = 0xD9000000;
    private static final int BORDER = 0xFF777777;
    private static final int GREEN = 0xFF35D058;
    private static final int YELLOW = 0xFFFFD43B;
    private static final int RED = 0xFFE04444;
    private static final int TEXT = 0xFFFFFFFF;

    private HealthHudOverlay() {}

    @SubscribeEvent
    public static void onHealthOverlay(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() != VanillaGuiOverlay.PLAYER_HEALTH.type()) {
            return;
        }

        // Hide vanilla hearts and draw one continuous replacement bar.
        event.setCanceled(true);

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }

        GuiGraphics gui = event.getGuiGraphics();
        float health = minecraft.player.getHealth();
        float maxHealth = Math.max(1.0F, minecraft.player.getMaxHealth());
        float ratio = Mth.clamp(health / maxHealth, 0.0F, 1.0F);

        int fillColor;
        if (ratio > 0.70F) {
            fillColor = GREEN;
        } else if (ratio > 0.30F) {
            fillColor = YELLOW;
        } else {
            fillColor = RED;
        }

        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        int x = (screenWidth - BAR_WIDTH) / 2;
        int y = screenHeight - 43;

        int fillWidth = Math.round((BAR_WIDTH - 2) * ratio);

        // Thin border, dark track, and a single unsegmented fill.
        gui.fill(x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, BORDER);
        gui.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, BACKGROUND);
        if (fillWidth > 0) {
            gui.fill(x + 1, y + 1, x + 1 + fillWidth, y + BAR_HEIGHT - 1, fillColor);
        }

        String label = Mth.ceil(health) + " / " + Mth.ceil(maxHealth);
        int textWidth = minecraft.font.width(label);
        gui.drawString(minecraft.font, label,
                (screenWidth - textWidth) / 2, y - 11, TEXT, true);
    }
}
