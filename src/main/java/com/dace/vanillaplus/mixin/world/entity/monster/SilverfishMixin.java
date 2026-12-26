package com.dace.vanillaplus.mixin.world.entity.monster;

import com.dace.vanillaplus.data.registryobject.EntityConfigComponentTypes;
import com.dace.vanillaplus.extension.world.entity.monster.VPSilverfish;
import com.dace.vanillaplus.mixin.world.entity.ai.goal.RandomStrollGoalMixin;
import com.dace.vanillaplus.world.entity.monster.SilverfishConfig;
import lombok.Getter;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Silverfish.class)
public abstract class SilverfishMixin extends MonsterMixin<Silverfish> implements VPSilverfish {
    @Unique
    @Getter
    private boolean canInfestBlocks = true;
    @Unique
    @Getter
    private boolean isSpawnedByInfested = false;
    @Unique
    private int lifeTick = 0;

    @Override
    public void setSpawnedByInfested(boolean isSpawnedByInfested) {
        this.isSpawnedByInfested = isSpawnedByInfested;
        canInfestBlocks = !isSpawnedByInfested;
    }

    @Override
    protected void onAddAdditionalSaveData(ValueOutput output, CallbackInfo ci) {
        super.onAddAdditionalSaveData(output, ci);

        output.putBoolean("CanInfestBlocks", canInfestBlocks);
        output.putBoolean("IsSpawnedByInfested", isSpawnedByInfested);
        output.putInt("Lifetime", lifeTick);
    }

    @Override
    protected void onReadAdditionalSaveData(ValueInput input, CallbackInfo ci) {
        super.onReadAdditionalSaveData(input, ci);

        canInfestBlocks = input.getBooleanOr("CanInfestBlocks", true);
        isSpawnedByInfested = input.getBooleanOr("IsSpawnedByInfested", false);
        lifeTick = input.getIntOr("Lifetime", 0);
    }

    @Override
    protected boolean modifyAllyCondition(boolean isAllied, Entity other) {
        return super.modifyAllyCondition(isAllied, other) || SilverfishConfig.get().infestedAttackAllMobsExceptInfestedMobs() && isSpawnedByInfested
                && other instanceof LivingEntity livingEntity && livingEntity.hasEffect(MobEffects.INFESTED);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!level().isClientSide())
            SilverfishConfig.get().infestedLifespan().ifPresent(lifespan -> {
                if (!isSpawnedByInfested)
                    return;

                if (!isPersistenceRequired())
                    lifeTick++;

                if (lifeTick >= lifespan)
                    discard();
            });
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void addAttackGoals(CallbackInfo ci) {
        if (SilverfishConfig.get().infestedAttackAllMobsExceptInfestedMobs())
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(getThis(), LivingEntity.class, true,
                    (target, _) -> !target.is(getType()) && !target.is(EntityTypes.CREEPER) && target.isAttackable()) {
                @Override
                public boolean canUse() {
                    return isSpawnedByInfested && super.canUse();
                }

                @Override
                public boolean canContinueToUse() {
                    return (target == null || !target.hasEffect(MobEffects.INFESTED)) && super.canContinueToUse();
                }
            });

        if (!getConfigComponents().getBoolean(EntityConfigComponentTypes.ATTACK_NPCS))
            return;

        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(getThis(), AbstractVillager.class, true));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(getThis(), IronGolem.class, true));
    }

    @Mixin(targets = "net.minecraft.world.entity.monster.Silverfish$SilverfishMergeWithStoneGoal")
    private abstract static class SilverfishMergeWithStoneGoalMixin extends RandomStrollGoalMixin {
        @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
        private void disableIfSpawnedByInfested(CallbackInfoReturnable<Boolean> cir) {
            if (mob instanceof Silverfish silverfish && !VPSilverfish.cast(silverfish).isCanInfestBlocks())
                cir.setReturnValue(false);
        }
    }
}
