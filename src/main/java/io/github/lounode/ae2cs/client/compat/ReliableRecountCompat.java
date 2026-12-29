package io.github.lounode.ae2cs.client.compat;

import io.github.lounode.ae2cs.AE2CrystalScience;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.jetbrains.annotations.Nullable;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 对 Reliable Recount 的试探性兼容（不反射其代码）。
 * <p>
 * 只复用它的字体资源与配置文件：读取 {@code config/reliable_recount.json} 的 {@code fontStyle}，
 * 选择对应字体（CREATE → 3x5、NOELLE → noelle、NOELLE_TINY → noelle_tiny、VANILLA 不改）。
 * 它自己的 FontMixin 会为 {@code reliable_recount:3x5} 追加描边，无需调用其类。
 * 未安装时保持原版字体，配置文件缺失或异常时按它的默认值 CREATE 处理。
 */
public final class ReliableRecountCompat {

    private static final String MOD_ID = "reliable_recount";
    private static final String CONFIG_FILE = "reliable_recount.json";
    private static final String FONT_STYLE_FIELD = "fontStyle";
    private static final String DEFAULT_STYLE = "CREATE";

    private static boolean initialized;
    private static boolean modLoaded;
    @Nullable
    private static Path configPath;
    private static long configModifiedAt = Long.MIN_VALUE;
    @Nullable
    private static FontDescription activeFont;

    private ReliableRecountCompat() {}

    /**
     * 返回套用 Reliable Recount 当前数字字体的文本；未安装或配置为原版字体时返回等价的普通文本。
     */
    public static Component styleAmount(String text) {
        FontDescription font = activeFont();
        if (font == null) {
            return Component.literal(text);
        }
        return Component.literal(text).withStyle(Style.EMPTY.withFont(font));
    }

    /**
     * Reliable Recount 的自定义数字字体比原版少 2 像素高度；启用时按 7 对齐，否则沿用原版行高。
     */
    public static int countLineHeight(int vanillaLineHeight) {
        return activeFont() != null ? 7 : vanillaLineHeight;
    }

    @Nullable
    private static FontDescription activeFont() {
        if (!initialized) {
            initialized = true;
            modLoaded = ModList.get().isLoaded(MOD_ID);
        }
        if (!modLoaded) {
            return null;
        }
        if (configPath == null) {
            configPath = FMLPaths.CONFIGDIR.get().resolve(CONFIG_FILE);
        }
        try {
            long modified = Files.exists(configPath) ? Files.getLastModifiedTime(configPath).toMillis() : -1L;
            if (modified != configModifiedAt) {
                configModifiedAt = modified;
                activeFont = readConfiguredFont(configPath);
            }
        } catch (Exception e) {
            AE2CrystalScience.LOGGER.warn("Failed to read Reliable Recount config, using its default number font", e);
            activeFont = fontForStyle(DEFAULT_STYLE);
            configModifiedAt = Long.MIN_VALUE;
        }
        return activeFont;
    }

    @Nullable
    private static FontDescription readConfiguredFont(Path path) {
        if (!Files.exists(path)) {
            return fontForStyle(DEFAULT_STYLE);
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (root.isJsonObject()) {
                JsonElement style = root.getAsJsonObject().get(FONT_STYLE_FIELD);
                if (style != null && style.isJsonPrimitive()) {
                    return fontForStyle(style.getAsString());
                }
            }
        } catch (Exception e) {
            AE2CrystalScience.LOGGER.warn("Failed to parse Reliable Recount config, using its default number font", e);
        }
        return fontForStyle(DEFAULT_STYLE);
    }

    @Nullable
    private static FontDescription fontForStyle(String style) {
        return switch (style) {
            case "NOELLE" -> new FontDescription.Resource(Identifier.fromNamespaceAndPath(MOD_ID, "noelle"));
            case "NOELLE_TINY" -> new FontDescription.Resource(Identifier.fromNamespaceAndPath(MOD_ID, "noelle_tiny"));
            case "VANILLA" -> null;
            default -> new FontDescription.Resource(Identifier.fromNamespaceAndPath(MOD_ID, "3x5"));
        };
    }
}
