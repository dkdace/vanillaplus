package com.dace.vanillaplus.data.config.entity;

import com.dace.vanillaplus.data.config.entity.modifier.ConditionalModifierList;
import com.dace.vanillaplus.data.config.entity.modifier.NumberModifier;
import com.dace.vanillaplus.data.registryobject.EntityConfigComponentTypes;
import com.dace.vanillaplus.extension.world.entity.VPEntityType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.NonNull;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.breeze.Breeze;

/**
 * {@link Breeze}의 엔티티 설정 데이터 요소 클래스.
 *
 * @param maxShots 최대 발사 횟수 목록
 */
public record BreezeConfig(@NonNull ConditionalModifierList<NumberModifier<Integer>, Integer> maxShots) {
    /** 기본값 */
    private static final BreezeConfig DEFAULT = new BreezeConfig(ConditionalModifierList.empty());
    /** JSON 코덱 */
    public static final Codec<BreezeConfig> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(ConditionalModifierList.createCodec(NumberModifier.createCodec(ExtraCodecs.POSITIVE_INT))
                    .optionalFieldOf("max_shots", DEFAULT.maxShots)
                    .forGetter(BreezeConfig::maxShots))
            .apply(instance, BreezeConfig::new));

    /**
     * @return {@link BreezeConfig}
     */
    @NonNull
    public static BreezeConfig get() {
        return VPEntityType.cast(EntityTypes.BREEZE).getConfigComponents().getOrDefault(EntityConfigComponentTypes.BREEZE, DEFAULT);
    }
}
