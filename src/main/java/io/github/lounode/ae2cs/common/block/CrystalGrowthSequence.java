package io.github.lounode.ae2cs.common.block;

import net.minecraft.resources.Identifier;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Defines the ordered block IDs used by one mother rock when advancing crystal growth.
 */
public final class CrystalGrowthSequence {

    private final List<Identifier> stageIds;

    public CrystalGrowthSequence(List<Identifier> stageIds) {
        Objects.requireNonNull(stageIds, "stageIds");
        if (stageIds.isEmpty()) {
            throw new IllegalArgumentException("A crystal growth sequence must contain at least one stage");
        }
        if (stageIds.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Crystal growth stages cannot contain null IDs");
        }
        if (new HashSet<>(stageIds).size() != stageIds.size()) {
            throw new IllegalArgumentException("Crystal growth stages must be unique: " + stageIds);
        }
        this.stageIds = List.copyOf(stageIds);
    }

    public Identifier firstStageId() {
        return stageIds.getFirst();
    }

    public Optional<Identifier> nextStageId(Identifier currentStageId) {
        int currentIndex = stageIds.indexOf(currentStageId);
        if (currentIndex < 0 || currentIndex == stageIds.size() - 1) {
            return Optional.empty();
        }
        return Optional.of(stageIds.get(currentIndex + 1));
    }

    public List<Identifier> stageIds() {
        return stageIds;
    }
}
