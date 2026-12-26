package com.dace.vanillaplus.world.entity;

import com.dace.vanillaplus.util.CodecUtil;
import com.dace.vanillaplus.world.item.enchantment.Described;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.*;

/**
 * 상태 효과를 수정하는 상태 효과 설정 클래스.
 */
@EqualsAndHashCode
public final class MobEffectConfig {
    /** 기본값 */
    public static final MobEffectConfig DEFAULT = new MobEffectConfig(Optional.empty(), Collections.emptyMap(), Collections.emptyMap());
    /** 엔티티 속성 수정자 템플릿 코덱 */
    private static final Codec<MobEffect.AttributeTemplate> ATTRIBUTE_TEMPLATE_CODEC = AttributeModifier.CODEC
            .xmap(attributeModifier ->
                            new MobEffect.AttributeTemplate(attributeModifier.id(), attributeModifier.amount(), attributeModifier.operation()),
                    attributeTemplate ->
                            new AttributeModifier(attributeTemplate.id(), attributeTemplate.amount(), attributeTemplate.operation()));
    /** JSON 코덱 */
    public static final Codec<MobEffectConfig> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance
            .group(CodecUtil.fromEnum(MobEffectCategory.class).optionalFieldOf("category")
                            .forGetter(mobEffectConfig -> mobEffectConfig.category),
                    Codec.unboundedMap(Attribute.CODEC, ATTRIBUTE_TEMPLATE_CODEC).optionalFieldOf("attributes", DEFAULT.attributeTemplateMap)
                            .forGetter(mobEffectConfig -> mobEffectConfig.attributeTemplateMap),
                    Codec.unboundedMap(Identifier.CODEC, Described.TYPED_CODEC.codec()).optionalFieldOf("values", DEFAULT.describedMap)
                            .forGetter(mobEffectConfig -> mobEffectConfig.describedMap))
            .apply(instance, MobEffectConfig::new));

    /** 효과 유형 */
    @NonNull
    @Getter
    private final Optional<MobEffectCategory> category;
    /** 엔티티 속성별 수정자 템플릿 목록 (엔티티 속성 : 수정자 템플릿) */
    @NonNull
    @Getter
    private final Map<Holder<Attribute>, MobEffect.AttributeTemplate> attributeTemplateMap;
    /** 식별자별 레벨 기반 값 목록 (식별자 : 레벨 기반 값) */
    @NonNull
    private final Map<Identifier, Described> describedMap;
    /** 레벨 기반 값 목록 */
    @NonNull
    private final TreeSet<Described> describeds;

    private MobEffectConfig(@NonNull Optional<MobEffectCategory> category,
                            @NonNull Map<Holder<Attribute>, MobEffect.AttributeTemplate> attributeTemplateMap,
                            @NonNull Map<Identifier, Described> describedMap) {
        this.category = category;
        this.attributeTemplateMap = attributeTemplateMap;
        this.describedMap = describedMap;
        this.describeds = new TreeSet<>(describedMap.values());
    }

    /**
     * 상태 효과 값 목록을 반환한다.
     *
     * @return 상태 효과 값 목록
     */
    @NonNull
    @UnmodifiableView
    public Collection<Described> getValues() {
        return Collections.unmodifiableCollection(describeds);
    }

    /**
     * 지정한 식별자에 해당하는 레벨 기반 값이 있는지 확인한다.
     *
     * @param identifier 식별자
     * @return 레벨 기반 값이 있으면 {@code true} 반환
     */
    public boolean has(@NonNull Identifier identifier) {
        return describedMap.containsKey(identifier);
    }

    /**
     * 지정한 식별자에 해당하는 레벤 기반 값을 계산하여 반환한다.
     *
     * @param identifier 식별자
     * @param amplifier  효과 레벨
     * @return 계산된 값
     */
    @NonNull
    public Optional<Float> calculate(@NonNull Identifier identifier, int amplifier) {
        Described described = describedMap.get(identifier);
        return described == null ? Optional.empty() : Optional.of(described.calculate(amplifier + 1));
    }
}
