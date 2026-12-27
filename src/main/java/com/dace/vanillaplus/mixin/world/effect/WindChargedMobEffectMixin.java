package com.dace.vanillaplus.mixin.world.effect;

import com.dace.vanillaplus.util.IdentifierUtil;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.WindChargedMobEffect;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Optional;
import java.util.function.Function;

@Mixin(WindChargedMobEffect.class)
public abstract class WindChargedMobEffectMixin extends MobEffectMixin<WindChargedMobEffect> {
    @Unique
    private static final Identifier VALUE_ID = IdentifierUtil.fromPath("wind_burst_radius_upon_death");

    @ModifyArg(method = "onMobRemoved", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/util/random/WeightedList;Lnet/minecraft/core/Holder;)V"),
            index = 2)
    private ExplosionDamageCalculator modifyExplosionDamageCalculator(@Nullable ExplosionDamageCalculator damageCalculator) {
        return getConfig().has(VALUE_ID)
                ? new SimpleExplosionDamageCalculator(true, false, Optional.of(3F),
                BuiltInRegistries.BLOCK.get(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity()))
                : damageCalculator;
    }

    @ModifyArg(method = "onMobRemoved", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/util/random/WeightedList;Lnet/minecraft/core/Holder;)V"),
            index = 6)
    private float modifyExplosionRadius(float r, @Local(argsOnly = true) int amplifier) {
        return getConfig().calculate(VALUE_ID, amplifier).orElse(r);
    }
}
