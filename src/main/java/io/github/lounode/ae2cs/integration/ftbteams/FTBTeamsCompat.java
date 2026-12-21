package io.github.lounode.ae2cs.integration.ftbteams;

import net.neoforged.fml.ModList;

import java.util.UUID;

/**
 * FTB Teams 软兼容入口。
 * <p>
 * 本类不引用任何 FTB Teams 的类；仅在 FTB Teams 已加载时才会触碰 {@link FTBTeamsIntegration}，
 * 因此未安装 FTB Teams 时不会触发类加载错误。
 */
public final class FTBTeamsCompat {

    private static final String MOD_ID = "ftbteams";

    private static final boolean LOADED = ModList.get().isLoaded(MOD_ID);

    private FTBTeamsCompat() {}

    public static boolean isLoaded() {
        return LOADED;
    }

    /**
     * 两名玩家是否处于同一个 FTB 团队（未安装 FTB Teams 时返回 false，同一玩家恒为 true）。
     */
    public static boolean arePlayersInSameTeam(UUID a, UUID b) {
        if (a.equals(b)) return true;
        return LOADED && FTBTeamsIntegration.arePlayersInSameTeam(a, b);
    }
}
