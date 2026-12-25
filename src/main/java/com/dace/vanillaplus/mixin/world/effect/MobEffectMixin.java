package com.dace.vanillaplus.mixin.world.effect;

import com.dace.vanillaplus.extension.world.effect.VPMobEffect;
import com.dace.vanillaplus.world.entity.MobEffectConfig;
import lombok.NonNull;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.jetbrains.annotations.MustBeInvokedByOverriders;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;

import java.util.Map;
import java.util.Objects;

@Mixin(MobEffect.class)
public abstract class MobEffectMixin<T extends MobEffect> implements VPMobEffect<T> {
    @Mutable
    @Shadow
    @Final
    private MobEffectCategory category;
    @Mutable
    @Shadow
    @Final
    private Map<Holder<Attribute>, MobEffect.AttributeTemplate> attributeModifiers;
    @Unique
    @Nullable
    private MobEffectConfig config;

    @Shadow
    public abstract void onMobRemoved(ServerLevel level, LivingEntity mob, int amplifier, Entity.RemovalReason reason);

    @Override
    @NonNull
    public final MobEffectConfig getConfig() {
        return Objects.requireNonNull(config, "Not initialized yet");
    }

    @Override
    @MustBeInvokedByOverriders
    public void setConfig(@Nullable MobEffectConfig config) {
        this.config = config == null ? MobEffectConfig.DEFAULT : config;

        MobEffectConfig mobEffectConfig = getConfig();
        mobEffectConfig.getCategory().ifPresent(mobEffectCategory -> this.category = mobEffectCategory);

        Map<Holder<Attribute>, MobEffect.AttributeTemplate> attributeTemplateMap = mobEffectConfig.getAttributeTemplateMap();
        if (!attributeTemplateMap.isEmpty())
            this.attributeModifiers = attributeTemplateMap;
    }
}
