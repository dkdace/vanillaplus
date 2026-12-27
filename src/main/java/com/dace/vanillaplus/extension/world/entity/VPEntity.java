package com.dace.vanillaplus.extension.world.entity;

import com.dace.vanillaplus.data.VPDataComponentMap;
import com.dace.vanillaplus.data.config.entity.EntityConfig;
import com.dace.vanillaplus.extension.VPMixin;
import lombok.NonNull;
import net.minecraft.core.TypedInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.extensions.IForgeEntity;
import org.jetbrains.annotations.Nullable;

/**
 * {@link Entity}를 확장하는 인터페이스.
 *
 * @param <T> {@link Entity}를 상속받는 타입
 * @see EntityConfig
 */
public interface VPEntity<T extends Entity> extends VPMixin<T>, TypedInstance<EntityType<?>>, IForgeEntity {
    @NonNull
    @SuppressWarnings("unchecked")
    static <T extends Entity> VPEntity<T> cast(@NonNull T object) {
        return (VPEntity<T>) object;
    }

    /**
     * @return 설정 데이터 요소 목록
     */
    @NonNull
    VPDataComponentMap getConfigComponents();

    /**
     * @return 동맹 ID
     */
    @Nullable
    String getAllianceId();

    /**
     * @param allianceId 동맹 ID
     */
    void setAllianceId(@Nullable String allianceId);
}
