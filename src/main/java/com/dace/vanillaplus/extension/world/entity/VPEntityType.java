package com.dace.vanillaplus.extension.world.entity;

import com.dace.vanillaplus.data.VPDataComponentMap;
import com.dace.vanillaplus.data.config.entity.EntityConfig;
import com.dace.vanillaplus.extension.VPConfigurable;
import com.dace.vanillaplus.extension.VPMixin;
import lombok.NonNull;
import net.minecraft.world.entity.EntityType;

/**
 * {@link EntityType}을 확장하는 인터페이스.
 *
 * @see EntityConfig
 */
public interface VPEntityType extends VPMixin<EntityType<?>>, VPConfigurable<EntityType<?>, EntityConfig> {
    @NonNull
    static VPEntityType cast(@NonNull EntityType<?> object) {
        return (VPEntityType) object;
    }

    /**
     * @return 설정 데이터 요소 목록
     */
    @NonNull
    VPDataComponentMap getConfigComponents();
}
