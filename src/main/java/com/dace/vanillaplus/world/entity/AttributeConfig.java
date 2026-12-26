package com.dace.vanillaplus.world.entity;

import com.dace.vanillaplus.util.CodecUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.NonNull;
import net.minecraft.world.entity.ai.attributes.Attribute;

import java.util.Optional;

/**
 * 엔티티 속성을 수정하는 엔티티 속성 설정 클래스.
 *
 * @param sentiment    속성 유형
 * @param defaultValue 기본값
 * @param min          최솟값
 * @param max          최댓값
 */
public record AttributeConfig(@NonNull Optional<Attribute.Sentiment> sentiment, Optional<Double> defaultValue, Optional<Double> min,
                              Optional<Double> max) {
    /** 기본값 */
    public static final AttributeConfig DEFAULT = new AttributeConfig(Optional.empty(), Optional.empty(), Optional.empty(),
            Optional.empty());
    /** JSON 코덱 */
    public static final Codec<AttributeConfig> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance
            .group(CodecUtil.fromEnum(Attribute.Sentiment.class).optionalFieldOf("sentiment").forGetter(AttributeConfig::sentiment),
                    Codec.DOUBLE.optionalFieldOf("default").forGetter(AttributeConfig::defaultValue),
                    Codec.DOUBLE.optionalFieldOf("min").forGetter(AttributeConfig::min),
                    Codec.DOUBLE.optionalFieldOf("max").forGetter(AttributeConfig::max))
            .apply(instance, AttributeConfig::new));
}
