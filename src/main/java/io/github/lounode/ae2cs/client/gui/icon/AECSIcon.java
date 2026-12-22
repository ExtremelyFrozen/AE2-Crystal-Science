package io.github.lounode.ae2cs.client.gui.icon;

import io.github.lounode.ae2cs.AE2CrystalScience;

import appeng.client.gui.style.Blitter;

import net.minecraft.resources.ResourceLocation;

public enum AECSIcon implements IButtonIcon {

    WHITE_LIST_MODE(0, 0),
    BLACK_LIST_MODE(16, 0),
    PULL_MODE_ON(32, 0),
    PULL_MODE_OFF(48, 0),
    ENTROPY_INCREASE(64, 0),
    ENTROPY_DECREASE(80, 0),
    REST(96, 0),
    FLOW(112, 0),
    AUTO_LINK_ENABLE(128, 0),
    AUTO_LINK_DISABLE(144, 0),
    AUTO_LINK_CABLE_ENABLE(160, 0),
    AUTO_LINK_CABLE_DISABLE(176, 0),
    SOUND_MUTE(192, 0),
    SOUND_UNMUTE(208, 0),
    ALLOW_MEMORY_CARD(224, 0),
    DENY_MEMORY_CARD(240, 0),

    SENDER_STATE(0, 16),
    RECEIVER_STATE(16, 16),
    TERMINAL_SLOT_VIRTUAL(32, 16),
    TERMINAL_SLOT_REAL(48, 16),
    TERMINAL_ENCODING_NORMAL(64, 16),
    TERMINAL_ENCODING_RESONATING(80, 16),
    AVERAGE(96, 16),
    AVERAGE_DISABLED(112, 16),
    ORGANIZE(128, 16),
    ORGANIZE_DISABLED(144, 16),

    GROW_SMALL(0, 32),
    GROW_MIDDLE(16, 32),
    GROW_BIG(32, 32),
    GROW_FULL(48, 32),
    GROW_DUST(64, 32),
    GROW_CRYSTAL(80, 32),

    SUBTRACTION_SIGN(0, 48),
    ADDITION_SIGN(16, 48),
    BREAK_ALL_LINKS(32, 48),
    LINK_TO_ALL(48, 48),
    BAND_VIEW(64, 48),
    BAND_CREATE(80, 48),
    BAND_MANAGER(96, 48),
    SIDE_CONFIG(112, 48),

    CRAFTING_TAB(0, 64),
    PROCESSING_TAB(16, 64),
    SMITHING_TAB(32, 64),
    STONECUTTING_TAB(48, 64),
    ANVIL_TAB(64, 64),

    PROCESSING_TRANSFER_MERGE(0, 88, 8, 8),
    PROCESSING_TRANSFER_PARTIAL_SPLIT(32, 80, 8, 8),
    PROCESSING_TRANSFER_FULL_SPLIT(32, 88, 8, 8),

    BUTTON_PURPLE_DARK(130, 216, 18, 20),
    BUTTON_PURPLE_DARK_HOVER(112, 216, 18, 20),
    BUTTON_PURPLE_LIGHT(94, 216, 18, 20),
    BUTTON_PURPLE_LIGHT_HOVER(76, 216, 18, 20),
    BUTTON_PURPLE_COMMON(58, 216, 18, 20),
    BUTTON_PURPLE_COMMON_HOVER(40, 216, 18, 20),

    BUTTON_BLUE_DARK(238, 216, 18, 20),
    BUTTON_BLUE_DARK_HOVER(220, 216, 18, 20),
    BUTTON_BLUE_LIGHT(202, 216, 18, 20),
    BUTTON_BLUE_LIGHT_HOVER(184, 216, 18, 20),
    BUTTON_BLUE_COMMON(166, 216, 18, 20),
    BUTTON_BLUE_COMMON_HOVER(148, 216, 18, 20),

    BUTTON_RED_DARK(130, 236, 18, 20),
    BUTTON_RED_DARK_HOVER(112, 236, 18, 20),
    BUTTON_RED_LIGHT(94, 236, 18, 20),
    BUTTON_RED_LIGHT_HOVER(76, 236, 18, 20),
    BUTTON_RED_COMMON(58, 236, 18, 20),
    BUTTON_RED_COMMON_HOVER(40, 236, 18, 20),

    BUTTON_ORIGINAL_DARK(238, 236, 18, 20),
    BUTTON_ORIGINAL_DARK_HOVER(220, 236, 18, 20),
    BUTTON_ORIGINAL_LIGHT(202, 236, 18, 20),
    BUTTON_ORIGINAL_LIGHT_HOVER(184, 236, 18, 20),
    BUTTON_ORIGINAL_COMMON(166, 236, 18, 20),
    BUTTON_ORIGINAL_COMMON_HOVER(148, 236, 18, 20);

    public final int x;
    public final int y;
    public final int width;
    public final int height;

    AECSIcon(int x, int y) {
        this(x, y, 16, 16);
    }

    AECSIcon(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public static final ResourceLocation TEXTURE = AE2CrystalScience.makeId("textures/gui/states.png");
    public static final int TEXTURE_WIDTH = 256;
    public static final int TEXTURE_HEIGHT = 256;

    @Override
    public Blitter getBlitter() {
        return Blitter.texture(TEXTURE, TEXTURE_WIDTH, TEXTURE_HEIGHT)
                .src(x, y, width, height);
    }
}
