package dev.tonyd365.theatricalboost.mixin;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Without Extra Lights there is nothing to speed up: no mixin is applied. */
public final class Plugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        return FabricLoader.getInstance().isModLoaded("theatricalextralights");
    }

    @Override
    public void onLoad(String p) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> a, Set<String> b) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String t, ClassNode c, String m, IMixinInfo i) {
    }

    @Override
    public void postApply(String t, ClassNode c, String m, IMixinInfo i) {
    }
}
