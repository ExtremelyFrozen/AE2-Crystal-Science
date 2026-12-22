package io.github.lounode.ae2cs.integration.ftbteams;

import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;

import java.util.UUID;

/**
 * 直接调用 FTB Teams API。只能经由 {@link FTBTeamsCompat} 在 FTB Teams 已加载时访问。
 */
final class FTBTeamsIntegration {

    private FTBTeamsIntegration() {}

    static boolean arePlayersInSameTeam(UUID a, UUID b) {
        FTBTeamsAPI.API api = FTBTeamsAPI.api();
        return api.isManagerLoaded() && api.getManager().arePlayersInSameTeam(a, b);
    }
}
