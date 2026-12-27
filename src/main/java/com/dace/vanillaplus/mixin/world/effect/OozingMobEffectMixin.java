package com.dace.vanillaplus.mixin.world.effect;

import com.dace.vanillaplus.util.IdentifierUtil;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.OozingMobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.ToIntFunction;

@Mixin(OozingMobEffect.class)
public abstract class OozingMobEffectMixin extends MobEffectMixin<OozingMobEffect> {
    @Unique
    private static final Identifier VALUE_ID = IdentifierUtil.fromPath("number_of_slimes_to_spawn_upon_death");

    @WrapOperation(method = "onMobRemoved", at = @At(value = "INVOKE", target = "Ljava/util/function/ToIntFunction;applyAsInt(Ljava/lang/Object;)I"))
    private <T> int modifySlimeCount(ToIntFunction<RandomSource> instance, T value, Operation<Integer> original,
                                     @Local(argsOnly = true) int amplifier) {
        return getConfig().calculate(VALUE_ID, amplifier).map(Float::intValue).orElse(original.call(instance, value));
    }
}
