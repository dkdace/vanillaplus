package com.dace.vanillaplus.mixin.world.entity.ai.goal;

import com.dace.vanillaplus.extension.VPMixin;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(RandomStrollGoal.class)
public abstract class RandomStrollGoalMixin implements VPMixin<RandomStrollGoal> {
    @Shadow
    @Final
    protected PathfinderMob mob;
}
