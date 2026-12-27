package com.dace.vanillaplus.mixin.world.item.alchemy;

import com.dace.vanillaplus.data.config.PotionConfig;
import com.dace.vanillaplus.extension.world.item.alchemy.VPPotion;
import lombok.NonNull;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;

import java.util.List;
import java.util.Objects;

@Mixin(Potion.class)
public abstract class PotionMixin implements VPPotion {
    @Unique
    @Nullable
    private PotionConfig config;
    @Mutable
    @Shadow
    @Final
    private List<MobEffectInstance> effects;

    @Override
    @NonNull
    public PotionConfig getConfig() {
        return Objects.requireNonNull(config, "Not initialized yet");
    }

    public void setConfig(@Nullable PotionConfig config) {
        this.config = config == null ? PotionConfig.DEFAULT : config;

        List<MobEffectInstance> mobEffectInstances = getConfig().effects();
        if (!mobEffectInstances.isEmpty())
            this.effects = mobEffectInstances;
    }
}
