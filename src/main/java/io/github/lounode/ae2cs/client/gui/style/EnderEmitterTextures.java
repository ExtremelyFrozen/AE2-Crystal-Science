package io.github.lounode.ae2cs.client.gui.style;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.client.gui.icon.AECSIcon;

import appeng.client.gui.style.Blitter;
import appeng.client.gui.widgets.Scrollbar;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** Artwork used by the emitter; the supplied background and range atlas remain unmodified. */
public final class EnderEmitterTextures {

    public static final Identifier RANGE = AE2CrystalScience.makeId("textures/gui/ender_emitter/range.png");
    public static final Scrollbar.Style BAND_SCROLLBAR = Scrollbar.Style.create(
            AE2CrystalScience.makeId("ender_emitter/scrollbar"),
            AE2CrystalScience.makeId("ender_emitter/scrollbar_disabled"));

    private static final int CARD_X = 206;
    private static final int CARD_Y = 197;
    private static final int CHANNEL_ICON_X = 192;
    private static final int CHANNEL_ICON_Y = 196;
    private static final int LINKED_CHANNEL_ICON_Y = 204;

    private EnderEmitterTextures() {}

    private static Blitter state(int x, int y, int width, int height) {
        return Blitter.texture(AECSIcon.TEXTURE, AECSIcon.TEXTURE_WIDTH, AECSIcon.TEXTURE_HEIGHT)
                .src(x, y, width, height);
    }

    /** Preserve the bevel and clipped corner of the 34-by-11 card component. */
    public static void drawCard(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        int[] sourceX = { 0, 2, 30 };
        int[] sourceY = { 0, 2, 7 };
        int[] sourceWidths = { 2, 28, 4 };
        int[] sourceHeights = { 2, 5, 4 };
        int[] destinationWidths = { 2, width - 6, 4 };
        int[] destinationHeights = { 2, height - 6, 4 };
        int destinationY = y;
        for (int row = 0; row < 3; row++) {
            int destinationX = x;
            for (int column = 0; column < 3; column++) {
                state(CARD_X + sourceX[column], CARD_Y + sourceY[row], sourceWidths[column], sourceHeights[row])
                        .dest(destinationX, destinationY, destinationWidths[column], destinationHeights[row]).blit(graphics);
                destinationX += destinationWidths[column];
            }
            destinationY += destinationHeights[row];
        }
    }

    /** Draw the four-pixel channel indicator shared by the channel counters and received-channel row. */
    public static void drawChannelIcon(GuiGraphicsExtractor graphics, int x, int y, boolean linked) {
        state(CHANNEL_ICON_X, linked ? LINKED_CHANNEL_ICON_Y : CHANNEL_ICON_Y, 4, 4)
                .dest(x, y).blit(graphics);
    }
}
