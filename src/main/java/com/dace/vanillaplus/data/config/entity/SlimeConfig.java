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
import net.minecraft.world.entity.monster.cubemob.Slime;

/**
 * {@link Slime}의 엔티티 설정 데이터 요소 클래스.
 *
 * @param sizes                   크기 목록
 * @param jumpCooldownMultipliers 점프 쿨타임 배수 목록
 */
public record SlimeConfig(@NonNull ConditionalModifierList<NumberModifier<Integer>, Integer> sizes,
                          @NonNull ConditionalModifierList<NumberModifier<Float>, Float> jumpCooldownMultipliers) {
    /** 기본값 */
    private static final SlimeConfig DEFAULT = new SlimeConfig(ConditionalModifierList.empty(), ConditionalModifierList.empty());
    /** JSON 코덱 */
    public static final Codec<SlimeConfig> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(ConditionalModifierList.createCodec(NumberModifier.createCodec(ExtraCodecs.NON_NEGATIVE_INT))
                            .optionalFieldOf("sizes", DEFAULT.sizes).forGetter(SlimeConfig::sizes),
                    ConditionalModifierList.createCodec(NumberModifier.createCodec(ExtraCodecs.NON_NEGATIVE_FLOAT))
                            .optionalFieldOf("jump_cooldown_multipliers", DEFAULT.jumpCooldownMultipliers)
                            .forGetter(SlimeConfig::jumpCooldownMultipliers))
            .apply(instance, SlimeConfig::new));

    /**
     * @return {@link SlimeConfig}
     */
    @NonNull
    public static SlimeConfig get() {
        return VPEntityType.cast(EntityTypes.SLIME).getConfigComponents().getOrDefault(EntityConfigComponentTypes.SLIME, DEFAULT);
    }
}
