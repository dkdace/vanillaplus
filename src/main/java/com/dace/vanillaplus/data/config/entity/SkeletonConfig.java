package com.dace.vanillaplus.data.config.entity;

import com.dace.vanillaplus.data.config.entity.modifier.ConditionalModifierList;
import com.dace.vanillaplus.data.config.entity.modifier.NumberModifier;
import com.dace.vanillaplus.data.registryobject.EntityConfigComponentTypes;
import com.dace.vanillaplus.extension.world.entity.VPEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.NonNull;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;

/**
 * {@link AbstractSkeleton}의 엔티티 설정 데이터 요소 클래스.
 *
 * @param attackCooldownMultipliers 공격 쿨타임 배수 목록
 */
public record SkeletonConfig(@NonNull ConditionalModifierList<NumberModifier<Float>, Float> attackCooldownMultipliers) {
    /** 기본값 */
    private static final SkeletonConfig DEFAULT = new SkeletonConfig(ConditionalModifierList.empty());
    /** JSON 코덱 */
    public static final Codec<SkeletonConfig> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(ConditionalModifierList.createCodec(NumberModifier.createCodec(ExtraCodecs.NON_NEGATIVE_FLOAT))
                    .optionalFieldOf("attack_cooldown_multipliers", DEFAULT.attackCooldownMultipliers)
                    .forGetter(SkeletonConfig::attackCooldownMultipliers))
            .apply(instance, SkeletonConfig::new));

    /**
     * @param entity 대상 엔티티
     * @return {@link SkeletonConfig}
     */
    @NonNull
    public static SkeletonConfig get(@NonNull Entity entity) {
        return VPEntity.cast(entity).getConfigComponents().getOrDefault(EntityConfigComponentTypes.SKELETON, DEFAULT);
    }
}
