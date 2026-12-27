package com.dace.vanillaplus.extension.world.item.alchemy;

import com.dace.vanillaplus.data.config.PotionConfig;
import com.dace.vanillaplus.extension.VPConfigurable;
import com.dace.vanillaplus.extension.VPMixin;
import lombok.NonNull;
import net.minecraft.world.item.alchemy.Potion;

/**
 * {@link Potion}을 확장하는 인터페이스.
 *
 * @see PotionConfig
 */
public interface VPPotion extends VPMixin<Potion>, VPConfigurable<Potion, PotionConfig> {
    @NonNull
    static VPPotion cast(@NonNull Potion object) {
        return (VPPotion) object;
    }
}
