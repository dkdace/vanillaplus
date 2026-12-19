package com.dace.vanillaplus.mixin.world.entity.monster.breeze;

import com.dace.vanillaplus.extension.VPMixin;
import com.dace.vanillaplus.world.entity.monster.breeze.BreezeConfig;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.breeze.Shoot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Shoot.class)
public abstract class ShootMixin implements VPMixin<Shoot> {
    @Shadow
    @Final
    private static int SHOOT_RECOVER_DELAY_TICKS;

    @ModifyArg(method = "start(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/monster/breeze/Breeze;J)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ai/Brain;setMemoryWithExpiry(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;Ljava/lang/Object;J)V"),
            index = 2)
    private long modifyShootInitialDelay(long timeToLive, @Local(argsOnly = true) Breeze breeze) {
        return timeToLive - (long) SHOOT_RECOVER_DELAY_TICKS * (BreezeConfig.get().maxShots().apply(breeze, 1) - 1);
    }
}
