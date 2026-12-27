package com.dace.vanillaplus.mixin.world.effect;

import com.dace.vanillaplus.util.IdentifierUtil;
import com.google.common.collect.Sets;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.WeavingMobEffect;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;

@Mixin(WeavingMobEffect.class)
public abstract class WeavingMobEffectMixin extends MobEffectMixin<WeavingMobEffect> {
    @Unique
    private static final Identifier VALUE_ID = IdentifierUtil.fromPath("cobweb_radius_upon_death");

    @WrapWithCondition(method = "onMobRemoved", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/effect/WeavingMobEffect;spawnCobwebsRandomlyAround(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)V"))
    private boolean redirectSpawnCobwebs(WeavingMobEffect instance, ServerLevel level, RandomSource random, BlockPos pos,
                                         @Local(argsOnly = true) int amplifier) {
        return getConfig().calculate(VALUE_ID, amplifier).map(Float::intValue).map(value -> {
            Set<BlockPos> positions = Sets.newHashSet();

            BlockPos.breadthFirstTraversal(pos, value, 64, (blockPos, onBlockPos) -> {
                for (Direction direction : Direction.values())
                    onBlockPos.accept(blockPos.relative(direction));
            }, blockPos -> {
                for (Direction direction : Direction.values()) {
                    BlockPos wallBlockPos = blockPos.relative(direction);

                    if (level.getFluidState(blockPos).isEmpty() && level.getBlockState(blockPos).canBeReplaced()
                            && level.getBlockState(wallBlockPos).isFaceSturdy(level, wallBlockPos, direction)) {
                        positions.add(blockPos);
                        return BlockPos.TraversalNodeStatus.ACCEPT;
                    }
                }

                return BlockPos.TraversalNodeStatus.SKIP;
            });

            positions.forEach(blockPos -> {
                level.setBlock(blockPos, Blocks.COBWEB.defaultBlockState(), Block.UPDATE_ALL);
                level.levelEvent(LevelEvent.ANIMATION_SPAWN_COBWEB, blockPos, 0);
            });

            return false;
        }).orElse(true);
    }
}
