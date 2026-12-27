package com.dace.vanillaplus.mixin.world.level.block;

import com.dace.vanillaplus.data.VPDataComponentMap;
import com.dace.vanillaplus.data.config.block.BlockConfig;
import com.dace.vanillaplus.extension.world.effect.VPMobEffect;
import com.dace.vanillaplus.extension.world.level.block.VPBlock;
import com.dace.vanillaplus.util.IdentifierUtil;
import lombok.NonNull;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.MustBeInvokedByOverriders;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Objects;

@Mixin(Block.class)
public abstract class BlockMixin<T extends Block> implements VPBlock<T> {
    @Unique
    private static final Identifier WEAVING_EFFECT_VALUE_ID = IdentifierUtil.fromPath("enable_wall_climbing");
    @Unique
    @Nullable
    private BlockConfig config;

    @Shadow
    public abstract void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random);

    @Shadow
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack destroyedWith) {
    }

    @Override
    @NonNull
    public final VPDataComponentMap getConfigComponents() {
        return getConfig().components();
    }

    @Override
    @NonNull
    public final BlockConfig getConfig() {
        return Objects.requireNonNull(config, "Not initialized yet");
    }

    @Override
    @MustBeInvokedByOverriders
    public void setConfig(@Nullable BlockConfig config) {
        this.config = config == null ? BlockConfig.DEFAULT : config;
    }

    @Override
    public boolean isLadder(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
        return state.is(BlockTags.CLIMBABLE) || entity.horizontalCollision && entity.hasEffect(MobEffects.WEAVING)
                && VPMobEffect.cast(Objects.requireNonNull(entity.getEffect(MobEffects.WEAVING)).getEffect().value()).getConfig()
                .has(WEAVING_EFFECT_VALUE_ID);
    }
}
