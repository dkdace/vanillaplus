package com.dace.vanillaplus.mixin.world.level.block.entity.trialspawner;

import com.dace.vanillaplus.extension.VPMixin;
import com.dace.vanillaplus.extension.world.entity.VPMob;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
import java.util.UUID;

@Mixin(TrialSpawner.class)
public abstract class TrialSpawnerMixin implements VPMixin<TrialSpawner> {
    @Definition(id = "hasNoConfiguration", local = @Local(type = boolean.class, name = "hasNoConfiguration"))
    @Expression("hasNoConfiguration")
    @Inject(method = "spawnMob", at = @At("MIXINEXTRAS:EXPRESSION"))
    private void setSpawnedMobTrialSpawnerPos(ServerLevel level, BlockPos spawnerPos, CallbackInfoReturnable<Optional<UUID>> cir,
                                              @Local(name = "mob") Mob mob) {
        VPMob.cast(mob).setTrialSpawnerPos(spawnerPos);
    }

    @ModifyExpressionValue(method = "ejectReward", at = @At(value = "NEW",
            target = "(Lnet/minecraft/server/level/ServerLevel;)Lnet/minecraft/world/level/storage/loot/LootParams$Builder;"))
    private LootParams.Builder modifyRewardLootParams(LootParams.Builder builder, @Local(argsOnly = true) BlockPos pos) {
        return builder.withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos));
    }

    @ModifyArg(method = "ejectReward", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/loot/LootParams$Builder;create(Lnet/minecraft/util/context/ContextKeySet;)Lnet/minecraft/world/level/storage/loot/LootParams;"))
    private ContextKeySet modifyRewardLootContextParamSet(ContextKeySet contextKeySet) {
        return LootContextParamSets.VAULT;
    }
}
