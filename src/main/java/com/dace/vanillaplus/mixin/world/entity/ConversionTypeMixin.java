package com.dace.vanillaplus.mixin.world.entity;

import com.dace.vanillaplus.extension.VPMixin;
import com.dace.vanillaplus.extension.world.entity.VPEntity;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.ConversionType;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConversionType.class)
public abstract class ConversionTypeMixin implements VPMixin<ConversionType> {
    @Inject(method = "convertCommon", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;setCustomNameVisible(Z)V"))
    private static void setAllianceId(Mob from, Mob to, ConversionParams params, CallbackInfo ci) {
        VPEntity.cast(to).setAllianceId(VPEntity.cast(from).getAllianceId());
    }
}
