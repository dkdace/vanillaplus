package com.dace.vanillaplus.mixin.world.entity.ai.attributes;

import com.dace.vanillaplus.extension.VPMixin;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(Attributes.class)
public abstract class AttributesMixin implements VPMixin<Attributes> {
    @ModifyArg(method = "<clinit>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/attributes/RangedAttribute;<init>(Ljava/lang/String;DDD)V", ordinal = 0), index = 2,
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=explosion_knockback_resistance")))
    private static double modifyMinExplosionKnockbackResistance(double minValue) {
        return -1;
    }
}
