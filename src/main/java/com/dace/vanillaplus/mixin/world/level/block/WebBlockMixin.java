package com.dace.vanillaplus.mixin.world.level.block;

import com.dace.vanillaplus.extension.world.effect.VPMobEffect;
import com.dace.vanillaplus.util.IdentifierUtil;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Objects;

@Mixin(WebBlock.class)
public abstract class WebBlockMixin extends BlockMixin<WebBlock> {
    @Unique
    private static final Identifier WEAVING_EFFECT_VALUE_ID = IdentifierUtil.fromPath("ignore_cobweb_speed_reduction");

    @WrapOperation(method = "entityInside", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;makeStuckInBlock(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/phys/Vec3;)V"))
    private void cancelStuckInBlock(Entity instance, BlockState blockState, Vec3 speedMultiplier, Operation<Void> original) {
        if (!(instance instanceof LivingEntity livingEntity) || !livingEntity.hasEffect(MobEffects.WEAVING)
                || !VPMobEffect.cast(Objects.requireNonNull(livingEntity.getEffect(MobEffects.WEAVING)).getEffect().value()).getConfig()
                .has(WEAVING_EFFECT_VALUE_ID))
            original.call(instance, blockState, speedMultiplier);
    }
}
