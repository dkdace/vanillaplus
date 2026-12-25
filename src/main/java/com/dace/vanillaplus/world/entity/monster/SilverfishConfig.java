package com.dace.vanillaplus.world.entity.monster;

import com.dace.vanillaplus.data.registryobject.EntityConfigComponentTypes;
import com.dace.vanillaplus.extension.world.entity.VPEntityType;
import com.dace.vanillaplus.util.CodecUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.NonNull;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.Silverfish;

import java.util.Optional;

/**
 * {@link Silverfish}의 엔티티 설정 데이터 요소 클래스.
 *
 * @param infestedAttackAllMobsExceptInfestedMobs 벌레 먹음 효과에 의해 생성됐을 때 벌레 먹은 몹 제외 모든 몹 공격 여부
 * @param infestedLifespan                        벌레 먹음 효과에 의해 생성됐을 때의 수명
 */
public record SilverfishConfig(boolean infestedAttackAllMobsExceptInfestedMobs, @NonNull Optional<Integer> infestedLifespan) {
    /** 기본값 */
    private static final SilverfishConfig DEFAULT = new SilverfishConfig(false, Optional.empty());
    /** JSON 코덱 */
    public static final Codec<SilverfishConfig> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(Codec.BOOL.optionalFieldOf("infested_attack_all_mobs_except_infested_mobs", DEFAULT.infestedAttackAllMobsExceptInfestedMobs)
                            .forGetter(SilverfishConfig::infestedAttackAllMobsExceptInfestedMobs),
                    CodecUtil.secondsToTicks(ExtraCodecs.NON_NEGATIVE_FLOAT).optionalFieldOf("infested_lifespan_seconds")
                            .forGetter(SilverfishConfig::infestedLifespan))
            .apply(instance, SilverfishConfig::new));

    /**
     * @return {@link SilverfishConfig}
     */
    @NonNull
    public static SilverfishConfig get() {
        return VPEntityType.cast(EntityTypes.SILVERFISH).getConfigComponents().getOrDefault(EntityConfigComponentTypes.SILVERFISH, DEFAULT);
    }
}
