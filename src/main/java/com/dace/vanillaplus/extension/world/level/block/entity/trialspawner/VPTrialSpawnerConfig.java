package com.dace.vanillaplus.extension.world.level.block.entity.trialspawner;

import com.dace.vanillaplus.extension.VPMixin;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.NonNull;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerConfig;

import java.util.Collections;
import java.util.List;

/**
 * {@link TrialSpawnerConfig}를 확장하는 인터페이스.
 */
public interface VPTrialSpawnerConfig extends VPMixin<TrialSpawnerConfig> {
    @NonNull
    static VPTrialSpawnerConfig cast(@NonNull TrialSpawnerConfig object) {
        return (VPTrialSpawnerConfig) (Object) object;
    }

    /**
     * @return 불길한 시련 생성기 설정
     */
    @NonNull
    Ominous getOminous();

    /**
     * 불길한 시련 생성기 설정 클래스.
     *
     * @param experiences                 흉조 레벨별 클리어 시 경험치 목록
     * @param ominousItemCooldowns        흉조 레벨별 불길한 아이템 생성 쿨타임 목록
     * @param ominousItemActivationDelays 흉조 레벨별 불길한 아이템 활성화 딜레이 목록
     * @param randomizeOminousItems       불길한 아이템이 생성될 때 무작위 재설정 여부
     */
    record Ominous(@NonNull List<Integer> experiences, @NonNull List<Integer> ominousItemCooldowns,
                   @NonNull List<Integer> ominousItemActivationDelays, boolean randomizeOminousItems) {
        /** 기본값 */
        public static final Ominous DEFAULT = new Ominous(Collections.emptyList(), Collections.emptyList(), Collections.emptyList(),
                false);
        /** JSON 코덱 */
        public static final Codec<Ominous> CODEC = RecordCodecBuilder.create(instance -> instance
                .group(ExtraCodecs.NON_NEGATIVE_INT.listOf().optionalFieldOf("experiences", DEFAULT.experiences)
                                .forGetter(Ominous::experiences),
                        ExtraCodecs.NON_NEGATIVE_INT.listOf().optionalFieldOf("ominous_item_cooldowns", DEFAULT.ominousItemCooldowns)
                                .forGetter(Ominous::ominousItemCooldowns),
                        ExtraCodecs.NON_NEGATIVE_INT.listOf()
                                .optionalFieldOf("ominous_item_activation_delays", DEFAULT.ominousItemActivationDelays)
                                .forGetter(Ominous::ominousItemActivationDelays),
                        Codec.BOOL.optionalFieldOf("randomize_ominous_items", DEFAULT.randomizeOminousItems)
                                .forGetter(Ominous::randomizeOminousItems))
                .apply(instance, Ominous::new));
    }
}
