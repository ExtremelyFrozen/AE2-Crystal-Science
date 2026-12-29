package io.github.lounode.ae2cs.util;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import com.mojang.authlib.GameProfile;

import java.util.Optional;
import java.util.UUID;

public class ServerUtil {

    /**
     * 从UUID查玩家名称
     */
    public static String getPlayerNameByUUID(UUID uuid, MinecraftServer infoProvider) {
        // 在线查询
        ServerPlayer onlinePlayer = infoProvider.getPlayerList().getPlayer(uuid);
        if (onlinePlayer != null) {
            return onlinePlayer.getGameProfile().name();
        }

        // 缓存查询
        var gameProfile = infoProvider.services().profileResolver().fetchById(uuid);
        if (gameProfile.isPresent()) return gameProfile.get().name();

        return "Unknown";
    }

    public static void sendMessage(Player player, Component message, boolean overlay) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(message, overlay);
        } else if (player != null) {
            player.sendSystemMessage(message);
        }
    }
}