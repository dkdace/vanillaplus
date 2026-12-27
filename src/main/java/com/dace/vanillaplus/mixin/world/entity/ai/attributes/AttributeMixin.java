package com.dace.vanillaplus.mixin.world.entity.ai.attributes;

import com.dace.vanillaplus.extension.VPMixin;
import lombok.AccessLevel;
import lombok.Setter;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Attribute.class)
public abstract class AttributeMixin<T extends Attribute> implements VPMixin<T> {
    @Mutable
    @Shadow
    @Final
    @Setter(AccessLevel.PROTECTED)
    private double defaultValue;

    @Shadow
    public abstract Attribute setSentiment(Attribute.Sentiment sentiment);

    @Shadow
    public abstract double getDefaultValue();
}
