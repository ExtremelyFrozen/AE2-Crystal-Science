package io.github.lounode.ae2cs.integration.dataenergistics.patternprovider;

import io.github.lounode.ae2cs.common.me.logic.OptionalProviderDispatch;

import appeng.helpers.patternprovider.PatternProviderLogic;

import org.jspecify.annotations.Nullable;

/** 开发环境禁用 Data Energistics 时的占位实现，不挂接额外分发回调。 */
public final class CrystalScienceProviderDispatch {

    private CrystalScienceProviderDispatch() {}

    public static @Nullable OptionalProviderDispatch callbacks(PatternProviderLogic logic) {
        return null;
    }
}