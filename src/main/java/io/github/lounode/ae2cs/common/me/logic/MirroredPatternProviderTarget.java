package io.github.lounode.ae2cs.common.me.logic;

import io.github.lounode.ae2cs.common.me.logic.mirroring.MirroredPatternSource;
import io.github.lounode.ae2cs.common.me.logic.mirroring.PatternProviderSources;

import appeng.api.parts.IPartHost;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import appeng.menu.locator.MenuHostLocator;
import appeng.menu.locator.MenuLocators;
import appeng.parts.AEBasePart;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public record MirroredPatternProviderTarget(GlobalPos pos, @Nullable Direction side) {

    private static final String TAG_MIRROR = "mirror_target";
    private static final String TAG_DIMENSION = "dimension";
    private static final String TAG_POS = "pos";
    private static final String TAG_HAS_SIDE = "has_side";
    private static final String TAG_SIDE = "side";

    public static final Codec<MirroredPatternProviderTarget> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            GlobalPos.CODEC.fieldOf("pos").forGetter(MirroredPatternProviderTarget::pos),
            Direction.CODEC.optionalFieldOf("side").forGetter(target -> Optional.ofNullable(target.side()))).apply(instance, (pos, side) -> new MirroredPatternProviderTarget(pos, side.orElse(null))));

    public static final StreamCodec<RegistryFriendlyByteBuf, MirroredPatternProviderTarget> STREAM_CODEC = StreamCodec.composite(
            GlobalPos.STREAM_CODEC,
            MirroredPatternProviderTarget::pos,
            ByteBufCodecs.optional(ByteBufCodecs.idMapper(Direction.BY_ID, Direction::get3DDataValue)),
            target -> Optional.ofNullable(target.side()),
            (pos, side) -> new MirroredPatternProviderTarget(pos, side.orElse(null)));

    public static @Nullable MirroredPatternProviderTarget read(CompoundTag root) {
        if (!root.contains(TAG_MIRROR)) {
            return null;
        }

        CompoundTag tag = root.getCompound(TAG_MIRROR).orElse(null);
        if (tag == null || !tag.contains(TAG_DIMENSION)) {
            return null;
        }

        Identifier dimId = Identifier.tryParse(tag.getStringOr(TAG_DIMENSION, ""));
        if (dimId == null) {
            return null;
        }

        Direction readSide = null;
        if (tag.getBooleanOr(TAG_HAS_SIDE, false)) {
            if (!tag.contains(TAG_SIDE)) {
                return null;
            }
            int sideId = tag.getIntOr(TAG_SIDE, -1);
            if (sideId < 0 || sideId >= Direction.values().length) {
                return null;
            }
            readSide = Direction.from3DDataValue(sideId);
        }

        var pos = readTargetPosition(tag);
        return pos.isEmpty() ? null : new MirroredPatternProviderTarget(
                GlobalPos.of(ResourceKey.create(Registries.DIMENSION, dimId), pos.get()), readSide);
    }

    private static Optional<BlockPos> readTargetPosition(CompoundTag tag) {
        var compound = tag.getCompound(TAG_POS);
        if (compound.isPresent()) {
            CompoundTag pos = compound.get();
            if (!pos.contains("X") || !pos.contains("Y") || !pos.contains("Z")) {
                return Optional.empty();
            }
            return Optional.of(new BlockPos(pos.getIntOr("X", 0), pos.getIntOr("Y", 0), pos.getIntOr("Z", 0)));
        }
        int[] arr = tag.getIntArray(TAG_POS).orElse(null);
        if (arr != null && arr.length == 3) {
            return Optional.of(new BlockPos(arr[0], arr[1], arr[2]));
        }
        return Optional.empty();
    }

    public static void write(@Nullable MirroredPatternProviderTarget target, CompoundTag root) {
        if (target == null) {
            root.remove(TAG_MIRROR);
            return;
        }

        CompoundTag tag = new CompoundTag();
        tag.putString(TAG_DIMENSION, target.pos.dimension().identifier().toString());
        tag.putIntArray(TAG_POS, new int[] { target.pos.pos().getX(), target.pos.pos().getY(), target.pos.pos().getZ() });
        tag.putBoolean(TAG_HAS_SIDE, target.side != null);
        if (target.side != null) {
            tag.putInt(TAG_SIDE, target.side.get3DDataValue());
        }
        root.put(TAG_MIRROR, tag);
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeIdentifier(pos.dimension().identifier());
        buf.writeBlockPos(pos.pos());
        buf.writeBoolean(side != null);
        if (side != null) {
            buf.writeEnum(side);
        }
    }

    public static MirroredPatternProviderTarget read(RegistryFriendlyByteBuf buf) {
        ResourceKey<Level> dim = ResourceKey.create(Registries.DIMENSION, buf.readIdentifier());
        var pos = buf.readBlockPos();
        Direction side = buf.readBoolean() ? buf.readEnum(Direction.class) : null;
        return new MirroredPatternProviderTarget(GlobalPos.of(dim, pos), side);
    }

    public @Nullable PatternProviderLogicHost resolve(@Nullable Level currentLevel) {
        Object host = resolveHost(currentLevel, true);
        return host instanceof PatternProviderLogicHost provider && !(host instanceof MirrorPatternProviderHost) ? provider : null;
    }

    public @Nullable MirroredPatternSource resolveSource(@Nullable Level currentLevel) {
        return PatternProviderSources.fromHost(resolveHost(currentLevel, true));
    }

    public boolean isPresent(Level currentLevel) {
        return PatternProviderSources.fromHost(resolveHost(currentLevel, false)) != null;
    }

    private @Nullable Object resolveHost(@Nullable Level currentLevel, boolean serverOnly) {
        Level level = currentLevel;
        if (level == null || !level.dimension().equals(pos.dimension())) {
            MinecraftServer server = currentLevel == null ? null : currentLevel.getServer();
            if (server == null) {
                return null;
            }
            level = server.getLevel(pos.dimension());
        }

        if (level == null || (serverOnly && !(level instanceof ServerLevel)) || !level.hasChunkAt(pos.pos())) {
            return null;
        }

        BlockEntity be = level.getBlockEntity(pos.pos());
        if (side == null) {
            return be;
        }

        if (be instanceof IPartHost partHost) {
            return partHost.getPart(side);
        }

        return null;
    }

    public @Nullable MenuHostLocator toMenuLocator(@Nullable Level currentLevel) {
        Object host = resolveHost(currentLevel, true);
        if (PatternProviderSources.fromHost(host) == null) {
            return null;
        }
        return switch (host) {
            case null -> null;
            case AEBasePart part -> MenuLocators.forPart(part);
            case BlockEntity be -> MenuLocators.forBlockEntity(be);
            default -> null;
        };
    }
}
