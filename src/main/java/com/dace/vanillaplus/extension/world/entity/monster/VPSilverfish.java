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
     * 벌레 먹음 효과 ({@link MobEffects#INFESTED})에 의해 생성되었는지 확인한다.
     *
     * @return 벌레 먹음 효과에 의한 생성 여부
     */
    boolean isSpawnedByInfested();

    /**
     * 벌레 먹음 효과 ({@link MobEffects#INFESTED})에 의한 생성 여부를 지정한다.
     *
     * @param isSpawnedByInfested 벌레 먹음 효과에 의한 생성 여부
     */
    void setSpawnedByInfested(boolean isSpawnedByInfested);
}
