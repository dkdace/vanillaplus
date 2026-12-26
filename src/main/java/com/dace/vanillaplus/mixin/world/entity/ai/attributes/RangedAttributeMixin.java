package com.dace.vanillaplus.mixin.world.entity.ai.attributes;

import com.dace.vanillaplus.extension.VPConfigurable;
import com.dace.vanillaplus.world.entity.AttributeConfig;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import org.apache.commons.lang3.Validate;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.*;

import java.util.Objects;

@Mixin(RangedAttribute.class)
public abstract class RangedAttributeMixin extends AttributeMixin<RangedAttribute> implements VPConfigurable<RangedAttribute, AttributeConfig> {
    @Unique
    @Nullable
    private AttributeConfig config;
    @Mutable
    @Shadow
    @Final
    private double minValue;
    @Mutable
    @Shadow
    @Final
    private double maxValue;

    @Override
    @NonNull
    public AttributeConfig getConfig() {
        return Objects.requireNonNull(config, "Not initialized yet");
    }

    @Override
    public void setConfig(@Nullable AttributeConfig config) {
        this.config = config == null ? AttributeConfig.DEFAULT : config;

        AttributeConfig attributeConfig = getConfig();
        attributeConfig.sentiment().ifPresent(this::setSentiment);
        attributeConfig.defaultValue().ifPresent(super::setDefaultValue);
        attributeConfig.min().ifPresent(min -> this.minValue = min);
        attributeConfig.max().ifPresent(max -> this.maxValue = max);

        Validate.isTrue(maxValue >= minValue, "maxValue >= minValue (%f >= %f)", maxValue, minValue);
        Validate.isTrue(getDefaultValue() >= minValue, "defaultValue >= minValue (%f >= %f)", getDefaultValue(), minValue);
        Validate.isTrue(getDefaultValue() <= maxValue, "defaultValue <= maxValue (%f <= %f)", getDefaultValue(), maxValue);
    }
}
