package io.github.lounode.ae2cs.util;

import io.github.lounode.ae2cs.common.me.logic.MirrorPatternProviderLogic;

import appeng.api.config.Setting;
import appeng.api.util.IConfigManager;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class MirrorConfigManager implements IConfigManager {

    private final MirrorPatternProviderLogic host;
    private final IConfigManager delegate;

    public MirrorConfigManager(MirrorPatternProviderLogic host, IConfigManager delegate) {
        this.host = host;
        this.delegate = delegate;
    }

    @Override
    public Set<Setting<?>> getSettings() {
        var target = host.resolveMirrorTargetSource();
        if (target == null) {
            return this.delegate.getSettings();
        }
        Set<Setting<?>> settings = new HashSet<>(this.delegate.getSettings());
        settings.addAll(target.getConfigManager().getSettings());
        return Set.copyOf(settings);
    }

    @Override
    public <T extends Enum<T>> T getSetting(Setting<T> setting) {
        var target = host.resolveMirrorTargetSource();
        if (target != null && target.getConfigManager().getSettings().contains(setting)) {
            return target.getConfigManager().getSetting(setting);
        }

        return this.delegate.getSetting(setting);
    }

    @Override
    public <T extends Enum<T>> void putSetting(Setting<T> setting, T newValue) {
        this.delegate.putSetting(setting, newValue);
    }

    @Override
    public void writeToNBT(ValueOutput destination) {
        this.delegate.writeToNBT(destination);
    }

    @Override
    public boolean readFromNBT(ValueInput src) {
        return this.delegate.readFromNBT(src);
    }

    @Override
    public boolean importSettings(Map<String, String> settings) {
        return this.delegate.importSettings(settings);
    }

    @Override
    public Map<String, String> exportSettings() {
        return this.delegate.exportSettings();
    }
}
