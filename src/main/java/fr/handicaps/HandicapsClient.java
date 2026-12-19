package fr.handicaps;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * Effets visuels légers. Ils ne masquent jamais le centre de l'écran
 * et n'altèrent ni les contrôles ni l'orientation de la caméra.
 */
public final class HandicapsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HandicapsConfig.load();
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath(HandicapsMod.MOD_ID, "handicap_visuals"),
            graphics -> render(graphics)
        );
    }

    private static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || !HandicapsConfig.isEnabled()) return;

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        long time = System.nanoTime() / 1_000_000L;

        // Teintes colorées très transparentes : le jeu reste parfaitement lisible.
        tint(graphics, 243, width, height, 0x18202020);
        tint(graphics, 244, width, height, 0x142C668F);
        tint(graphics, 245, width, height, 0x14A65A25);
        tint(graphics, 254, width, height, 0x18A07848);
        tint(graphics, 255, width, height, 0x142A70B8);
        tint(graphics, 256, width, height, 0x142A8A50);
        tint(graphics, 268, width, height, 0x0C6A4B8A);
        tint(graphics, 270, width, height, 0x0C6B9AA8);

        tint(graphics, 249, width, height, 0x087A9AAA);

        // Pulsations et variations de luminosité très modérées.
        pulse(graphics, 241, width, height, time, 0x10000000, 0.7);
        pulse(graphics, 247, width, height, time, 0x0CFFFFFF, 0.5);
        pulse(graphics, 248, width, height, time, 0x0A9AB0C0, 1.1);
        pulse(graphics, 251, width, height, time, 0x0C526A8A, 0.8);
        pulse(graphics, 258, width, height, time, 0x0AFFFFFF, 0.35);
        pulse(graphics, 259, width, height, time, 0x0A17202A, 0.35);
        pulse(graphics, 260, width, height, time, 0x0A17202A, 0.35);
        pulse(graphics, 262, width, height, time, 0x0AFFFFFF, 0.45);
        pulse(graphics, 266, width, height, time, 0x0C243040, 0.55);

        // Vignettage périphérique doux, sans assombrir le centre.
        vignette(graphics, 246, width, height, 0x26302018);
        vignette(graphics, 257, width, height, 0x183A6A9A);
        vignette(graphics, 269, width, height, 0x184A6A38);

        // Décalage chromatique suggéré par de fines bandes en bord d'écran.
        chromaticEdges(graphics, 242, width, height, 0x183A80C0, 0x18C05050);
        chromaticEdges(graphics, 250, width, height, 0x123A80C0, 0x12C05050);
        chromaticEdges(graphics, 261, width, height, 0x163A80C0, 0x16C05050);

        // Contraste adouci ou renforcé par un voile discret.
        tint(graphics, 252, width, height, 0x0A777777);
        pulse(graphics, 253, width, height, time, 0x0AFFFFFF, 0.25);

        // Assombrissement souterrain et éclaircissement extérieur très légers.
        if (HandicapsConfig.isHandicapActive(263) && minecraft.player.onGround()
            && minecraft.player.getY() < 48.0) {
            graphics.fill(0, 0, width, height, 0x18302028);
        }
        if (HandicapsConfig.isHandicapActive(264) && minecraft.player.getY() > 80.0) {
            graphics.fill(0, 0, width, height, 0x08FFFFFF);
        }
        if (HandicapsConfig.isHandicapActive(265) && minecraft.level.isRaining()) {
            graphics.fill(0, 0, width, height, 0x0C6088A8);
        }

        // Ondulation discrète simulée par deux bandes latérales fixes.
        if (HandicapsConfig.isHandicapActive(267)) {
            int edge = Math.max(2, width / 180);
            graphics.fill(0, 0, edge, height, 0x124A80A0);
            graphics.fill(width - edge, 0, width, height, 0x124A80A0);
        }
    }

    private static void tint(net.minecraft.client.gui.GuiGraphicsExtractor g, int id,
                             int w, int h, int color) {
        if (HandicapsConfig.isHandicapActive(id)) g.fill(0, 0, w, h, color);
    }

    private static void pulse(net.minecraft.client.gui.GuiGraphicsExtractor g, int id,
                              int w, int h, long time, int color, double speed) {
        if (!HandicapsConfig.isHandicapActive(id)) return;
        double wave = (Math.sin(time / 1800.0 * speed) + 1.0) * 0.5;
        int alpha = 4 + (int) (wave * 9.0);
        int argb = (alpha << 24) | (color & 0x00FFFFFF);
        g.fill(0, 0, w, h, argb);
    }

    private static void vignette(net.minecraft.client.gui.GuiGraphicsExtractor g, int id,
                                 int w, int h, int color) {
        if (!HandicapsConfig.isHandicapActive(id)) return;
        int x = Math.max(8, w / 18);
        int y = Math.max(8, h / 18);
        g.fill(0, 0, w, y, color);
        g.fill(0, h - y, w, h, color);
        g.fill(0, y, x, h - y, color);
        g.fill(w - x, y, w, h - y, color);
    }

    private static void chromaticEdges(net.minecraft.client.gui.GuiGraphicsExtractor g, int id,
                                       int w, int h, int first, int second) {
        if (!HandicapsConfig.isHandicapActive(id)) return;
        int strip = Math.max(1, h / 220);
        g.fill(0, 0, w, strip, first);
        g.fill(0, h - strip, w, h, second);
    }
}
