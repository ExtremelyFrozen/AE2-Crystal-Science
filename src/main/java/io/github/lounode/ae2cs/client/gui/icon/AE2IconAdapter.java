package io.github.lounode.ae2cs.client.gui.icon;

import appeng.client.gui.style.Blitter;
import appeng.util.Icon;

/**
 * 使我们能在IButtonIcon接口下快速复用AE2原生Icon
 */
public record AE2IconAdapter(Icon icon) implements IButtonIcon {

    @Override
    public Blitter getBlitter() {
        return Blitter.icon(icon);
    }
}
