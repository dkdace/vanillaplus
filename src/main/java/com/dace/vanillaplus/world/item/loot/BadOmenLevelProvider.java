package com.dace.vanillaplus.world.item.loot;

import com.dace.vanillaplus.extension.world.entity.VPMob;
import com.dace.vanillaplus.extension.world.level.block.entity.trialspawner.VPTrialSpawnerStateData;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.NonNull;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * 흉조 레벨 기반 값을 반환하는 숫자 제공자 클래스.
 *
 * @param amount 레벨 기반 값
 */
public record BadOmenLevelProvider(@NonNull LevelBasedValue amount) implements NumberProvider {
    /** JSON 코덱 */
    public static final MapCodec<BadOmenLevelProvider> TYPED_CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(LevelBasedValue.CODEC.fieldOf("amount").forGetter(BadOmenLevelProvider::amount))
            .apply(instance, BadOmenLevelProvider::new));

    /**
     * 지정한 블록 위치의 흉조 레벨을 반환한다.
     *
     * @param serverLevel 월드
     * @param blockPos    블록 위치
     * @return 흉조 레벨
     */
    @NonNull
    private static Optional<Integer> getBadOmenLevel(@NonNull ServerLevel serverLevel, @NonNull BlockPos blockPos) {
        return serverLevel.getBlockEntity(blockPos) instanceof TrialSpawnerBlockEntity trialSpawnerBlockEntity
                ? VPTrialSpawnerStateData.cast(trialSpawnerBlockEntity.getTrialSpawner().getStateData()).getTrialOmenLevel()
                : Optional.empty();
    }

    /**
     * 지정한 엔티티의 흉조 레벨을 반환한다.
     *
     * @param serverLevel 월드
     * @param entity      엔티티
     * @return 흉조 레벨
     */
    @NonNull
    private static Optional<Integer> getBadOmenLevel(@NonNull ServerLevel serverLevel, @Nullable Entity entity) {
        if (!(entity instanceof Mob mob))
            return Optional.empty();

        if (mob instanceof Raider raider) {
            Raid raid = raider.getCurrentRaid();

            if (raid != null && raid.isActive())
                return Optional.of(raid.getRaidOmenLevel());
        }

        BlockPos blockPos = VPMob.cast(mob).getTrialSpawnerPos();
        return blockPos != null ? getBadOmenLevel(serverLevel, blockPos) : Optional.empty();
    }

    @Override
    @NonNull
    public MapCodec<? extends NumberProvider> codec() {
        return TYPED_CODEC;
    }

    @Override
    public float getFloat(@NonNull LootContext context) {
        ServerLevel serverLevel = context.getLevel();

        return getBadOmenLevel(serverLevel, BlockPos.containing(context.getParameter(LootContextParams.ORIGIN)))
                .or(() -> getBadOmenLevel(serverLevel, context.getOptionalParameter(LootContextParams.THIS_ENTITY)))
                .map(amount::calculate)
                .orElse(0F);
    }
}
