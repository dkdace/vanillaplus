package com.dace.vanillaplus.mixin.world.entity.ai.behavior;

import com.dace.vanillaplus.data.config.entity.CrossbowMobConfig;
import com.dace.vanillaplus.extension.VPMixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BehaviorUtils.class)
public abstract class BehaviorUtilsMixin implements VPMixin<BehaviorUtils> {
    @ModifyExpressionValue(method = "isWithinAttackRange", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ProjectileWeaponItem;getDefaultProjectileRange()I"))
    private static int modifyAttackRange(int attackRange, @Local(argsOnly = true) Mob body) {
        return CrossbowMobConfig.get(body).shootingRange().orElse(attackRange);
    }
}
