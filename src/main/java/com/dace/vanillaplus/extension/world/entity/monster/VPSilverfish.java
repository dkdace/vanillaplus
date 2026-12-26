package com.dace.vanillaplus.extension.world.entity.monster;

import com.dace.vanillaplus.extension.world.entity.VPMob;
import lombok.NonNull;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Silverfish;

/**
 * {@link Silverfish}를 확장하는 인터페이스.
 */
public interface VPSilverfish extends VPMob<Silverfish> {
    @NonNull
    static VPSilverfish cast(@NonNull Silverfish object) {
        return (VPSilverfish) object;
    }

    /**
     * 돌 블록에 들어가 벌레 먹은 블록으로 바꿀 수 있는지 확인한다.
     *
     * @return 돌 블록에 들어갈 수 있는지 여부
     */
    boolean isCanInfestBlocks();

    /**
     * 벌레 먹음 효과 ({@link MobEffects#INFESTED})에 의한 생성 여부를 지정한다.
     *
     * @param isSpawnedByInfested 벌레 먹음 효과에 의한 생성 여부
     */
    void setSpawnedByInfested(boolean isSpawnedByInfested);
}
