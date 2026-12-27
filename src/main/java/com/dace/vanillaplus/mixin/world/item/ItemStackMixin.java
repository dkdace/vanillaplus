package com.dace.vanillaplus.mixin.world.item;

import com.dace.vanillaplus.data.config.item.ProjectileWeaponConfig;
import com.dace.vanillaplus.data.registryobject.BlockConfigComponentTypes;
import com.dace.vanillaplus.data.registryobject.VPDataComponentTypes;
import com.dace.vanillaplus.data.registryobject.VPEnchantmentEffectComponentTypes;
import com.dace.vanillaplus.extension.world.item.VPItemStack;
import com.dace.vanillaplus.extension.world.item.alchemy.VPPotion;
import com.dace.vanillaplus.extension.world.item.equipment.trim.VPTrimMaterial;
import com.dace.vanillaplus.extension.world.level.block.VPBlock;
import com.dace.vanillaplus.util.DynamicComponent;
import com.dace.vanillaplus.world.item.component.ExtraFood;
import com.dace.vanillaplus.world.item.enchantment.RepairWithItem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import lombok.NonNull;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.*;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements VPItemStack {
    @Unique
    private static final String TAG_MINEABLE = "mineable";
    @Unique
    private static final DynamicComponent COMPONENT_REMOVE_STATUS_EFFECT = args ->
            Component.translatable("item.remove_status_effect", args);
    @Unique
    private static final Component COMPONENT_CLEAR_ALL_STATUS_EFFECTS = Component.translatable("item.clear_all_status_effects")
            .withStyle(MobEffectCategory.NEUTRAL.getTooltipFormatting());
    @Unique
    private static final DynamicComponent COMPONENT_APPLY_STATUS_EFFECTS = args ->
            Component.translatable("item.apply_status_effects", args);
    @Unique
    private static final Component COMPONENT_TELEPORT_RANDOMLY = Component.translatable("item.teleport_randomly")
            .withStyle(MobEffectCategory.NEUTRAL.getTooltipFormatting());
    @Unique
    private static final DynamicComponent COMPONENT_NUTRITION = args ->
            Component.translatable("item.nutrition", args).withStyle(ChatFormatting.BLUE);
    @Unique
    private static final DynamicComponent COMPONENT_SATURATION = args ->
            Component.translatable("item.saturation", args).withStyle(ChatFormatting.BLUE);
    @Unique
    private static final DynamicComponent COMPONENT_FOOD_ADDED = args ->
            Component.translatable("item.food_added", args).withStyle(ChatFormatting.GRAY);
    @Unique
    private static final Component COMPONENT_TRIM_MATERIAL = Component.translatable("item.trim_material")
            .withStyle(ChatFormatting.GRAY);
    @Unique
    private static final DynamicComponent COMPONENT_MINING_EFFICIENCY = args ->
            Component.translatable("item.mining_efficiency", args);
    @Unique
    private static final DynamicComponent COMPONENT_SHIELD_DISABLING_TIME = args ->
            Component.translatable("item.shield_disabling_time", args);
    @Unique
    private static final DynamicComponent COMPONENT_ATTACK_REACH_SINGLE = args ->
            Component.translatable("item.attack_reach.single", args);
    @Unique
    private static final DynamicComponent COMPONENT_ATTACK_REACH_FULL = args ->
            Component.translatable("item.attack_reach.full", args);
    @Unique
    private static final DynamicComponent COMPONENT_ATTACK_RANGE = args ->
            Component.translatable("item.attack_range", args);
    @Unique
    private static final DynamicComponent COMPONENT_CHARGE_ATTACK_DAMAGE_MULTIPLIER = args ->
            Component.translatable("item.charge_attack_damage_multiplier", args);
    @Unique
    private static final DynamicComponent COMPONENT_ARROW_DAMAGE_MULTIPLIER = args ->
            Component.translatable("item.arrow_damage_multiplier", args);
    @Unique
    private static final DynamicComponent COMPONENT_ARROW_SPEED = args ->
            Component.translatable("item.arrow_speed", args);
    @Unique
    private static final DynamicComponent COMPONENT_REPAIR_LIMIT = args ->
            Component.translatable("item.repair_limit", args);

    @Unique
    private static void addConsumableTooltip(@NonNull Consumable consumable, @NonNull Item.TooltipContext tooltipContext,
                                             @NonNull Consumer<Component> componentConsumer) {
        consumable.onConsumeEffects().forEach(consumeEffect -> {
            switch (consumeEffect) {
                case RemoveStatusEffectsConsumeEffect removeStatusEffectsConsumeEffect ->
                        removeStatusEffectsConsumeEffect.effects().forEach(mobEffectHolder -> {
                            MobEffectCategory mobEffectCategory = switch (mobEffectHolder.value().getCategory()) {
                                case BENEFICIAL -> MobEffectCategory.HARMFUL;
                                case HARMFUL -> MobEffectCategory.BENEFICIAL;
                                default -> MobEffectCategory.NEUTRAL;
                            };

                            componentConsumer.accept(COMPONENT_REMOVE_STATUS_EFFECT.get(
                                    mobEffectHolder.value().getDisplayName()).withStyle(mobEffectCategory.getTooltipFormatting()));
                        });
                case ClearAllStatusEffectsConsumeEffect _ -> componentConsumer.accept(COMPONENT_CLEAR_ALL_STATUS_EFFECTS);
                case ApplyStatusEffectsConsumeEffect applyStatusEffectsConsumeEffect -> {
                    float probability = applyStatusEffectsConsumeEffect.probability();
                    if (probability < 1) {
                        componentConsumer.accept(Component.empty());
                        componentConsumer.accept(COMPONENT_APPLY_STATUS_EFFECTS.get(
                                ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(probability * 100)));
                    }

                    PotionContents.addPotionTooltip(applyStatusEffectsConsumeEffect.effects(), componentConsumer, 1,
                            tooltipContext.tickRate());
                }
                case TeleportRandomlyConsumeEffect _ -> componentConsumer.accept(COMPONENT_TELEPORT_RANDOMLY);
                default -> {
                    // 미사용
                }
            }
        });
    }

    @Unique
    private static void addFoodTooltip(@NonNull FoodProperties foodProperties, @NonNull Consumer<Component> componentConsumer) {
        componentConsumer.accept(COMPONENT_NUTRITION.get(
                ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(foodProperties.nutrition())));
        componentConsumer.accept(COMPONENT_SATURATION.get(
                ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(foodProperties.saturation())));
    }

    @Unique
    private static void addExtraFoodTooltip(@NonNull ExtraFood extraFood, @NonNull Consumer<Component> componentConsumer) {
        componentConsumer.accept(Component.empty());
        componentConsumer.accept(COMPONENT_FOOD_ADDED.get(extraFood.getNameComponent()));

        FoodProperties foodProperties = extraFood.getFoodProperties();
        if (foodProperties == null)
            return;

        componentConsumer.accept(CommonComponents.space().append(COMPONENT_NUTRITION.get(
                ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(foodProperties.nutrition()))));
        componentConsumer.accept(CommonComponents.space().append(COMPONENT_SATURATION.get(
                ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(foodProperties.saturation()))));
    }

    @Unique
    private static void addTrimMaterialTooltip(@NonNull Holder<TrimMaterial> providesTrimMaterialHolder, @NonNull Consumer<Component> componentConsumer) {
        componentConsumer.accept(COMPONENT_TRIM_MATERIAL);
        VPTrimMaterial.cast(providesTrimMaterialHolder.value()).applyTooltip(componentConsumer);
    }

    @Unique
    private static void addToolTooltip(@NonNull Tool tool, @NonNull Consumer<Component> componentConsumer) {
        tool.rules().forEach(rule -> rule.blocks().unwrapKey().ifPresent(blockTagKey -> {
            if (blockTagKey.location().getPath().startsWith(TAG_MINEABLE))
                componentConsumer.accept(COMPONENT_MINING_EFFICIENCY.get(
                        ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(rule.speed().orElse(tool.defaultMiningSpeed()))));
        }));
    }

    @Unique
    private static void addAttackRangeTooltip(@NonNull AttackRange attackRange, @NonNull Consumer<Component> componentConsumer) {
        float minRange = attackRange.minReach();
        float maxRange = attackRange.maxReach();
        if (minRange > 0)
            componentConsumer.accept(COMPONENT_ATTACK_REACH_FULL.get(
                    ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(minRange),
                    ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(maxRange)));
        else
            componentConsumer.accept(COMPONENT_ATTACK_REACH_SINGLE.get(ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(maxRange)));

        float hitboxMargin = attackRange.hitboxMargin();
        if (hitboxMargin > 0)
            componentConsumer.accept(COMPONENT_ATTACK_RANGE.get(ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(hitboxMargin)));
    }

    @Unique
    private static void addWeaponTooltip(@NonNull Weapon weapon, @NonNull Consumer<Component> componentConsumer) {
        float disableBlockingForSeconds = weapon.disableBlockingForSeconds();
        if (disableBlockingForSeconds > 0)
            componentConsumer.accept(COMPONENT_SHIELD_DISABLING_TIME.get(
                    ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(disableBlockingForSeconds)));
    }

    @Unique
    private static void addKineticWeaponTooltip(@NonNull KineticWeapon kineticWeapon, @NonNull Consumer<Component> componentConsumer) {
        componentConsumer.accept(COMPONENT_CHARGE_ATTACK_DAMAGE_MULTIPLIER.get(
                ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(kineticWeapon.damageMultiplier())));
    }

    @Unique
    private static void addProjectileWeaponTooltip(@NonNull ProjectileWeaponItem projectileWeaponItem, @NonNull Consumer<Component> componentConsumer) {
        ProjectileWeaponConfig projectileWeaponConfig = ProjectileWeaponConfig.get(projectileWeaponItem);

        projectileWeaponConfig.baseDamage().ifPresent(value -> componentConsumer.accept(COMPONENT_ARROW_DAMAGE_MULTIPLIER.get(
                ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(value))));
        projectileWeaponConfig.shootingPower().ifPresent(value -> componentConsumer.accept(COMPONENT_ARROW_SPEED.get(
                ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(value))));
    }

    @Shadow
    @Nullable
    public abstract <T> T set(DataComponentType<T> type, @Nullable T value);

    @Shadow
    public abstract Item getItem();

    @Shadow
    public abstract boolean isEnchanted();

    @Shadow
    public abstract int getUseDuration(LivingEntity user);

    @Unique
    private <T> void addTooltip(@NonNull DataComponentType<T> dataComponentType, @NonNull TooltipDisplay tooltipDisplay, @NonNull Consumer<T> onAdd) {
        if (!tooltipDisplay.shows(dataComponentType))
            return;

        T component = get(dataComponentType);
        if (component != null)
            onAdd.accept(component);
    }

    @Override
    public int getRepairLimit() {
        return Math.clamp(getOrDefault(VPDataComponentTypes.REPAIR_LIMIT.get(), 0), 0, getMaxRepairLimit());
    }

    @Override
    public void setRepairLimit(int repairLimit) {
        set(VPDataComponentTypes.REPAIR_LIMIT.get(), Math.clamp(repairLimit, 0, getMaxRepairLimit()));
    }

    @Override
    public int getMaxRepairLimit() {
        RepairWithItem repairWithItem = getRepairWithItem();
        Integer maxDamage = getThis().get(DataComponents.MAX_DAMAGE);

        return repairWithItem == null || maxDamage == null ? 0 : (int) (maxDamage * repairWithItem.maxRepairLimitRatio());
    }

    @Override
    public RepairWithItem getRepairWithItem() {
        return EnchantmentHelper.has(getThis(), VPEnchantmentEffectComponentTypes.REPAIR_WITH_ITEM.get())
                ? EnchantmentHelper.getHighestLevel(getThis(), VPEnchantmentEffectComponentTypes.REPAIR_WITH_ITEM.get()).getFirst()
                : null;
    }

    @ModifyExpressionValue(method = "getRarity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEnchanted()Z"))
    public boolean removeRarityEnchantedCondition(boolean isEnchanted) {
        return false;
    }

    @ModifyExpressionValue(method = "hasFoil", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item;isFoil(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean modifyFoilState(boolean isFoil) {
        PotionContents potionContents = get(DataComponents.POTION_CONTENTS);
        if (potionContents == null)
            return isFoil;

        return potionContents.potion()
                .map(potionHolder -> VPPotion.cast(potionHolder.value()).getConfig().isGlistering())
                .orElse(isFoil);
    }

    @Inject(method = {"getStyledHoverName", "getDisplayName"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;has(Lnet/minecraft/core/component/DataComponentType;)Z"))
    private void applyEnchantmentStyle(CallbackInfoReturnable<Component> cir, @Local(name = "hoverName") MutableComponent hoverName) {
        if (isEnchanted())
            hoverName.withStyle(ChatFormatting.BOLD);
    }

    @Redirect(method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Lorg/apache/commons/lang3/function/TriConsumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;forEachModifier(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V"))
    private void removeEnchantmentAttributeDisplay(ItemStack itemStack, EquipmentSlotGroup slot,
                                                   BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
    }

    @Inject(method = "addDetailsToTooltip", at = @At(value = "FIELD",
            target = "Lnet/minecraft/core/component/DataComponents;POTION_CONTENTS:Lnet/minecraft/core/component/DataComponentType;",
            opcode = Opcodes.GETSTATIC))
    private void addExtraTooltips0(Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag tooltipFlag,
                                   Consumer<Component> builder, CallbackInfo ci) {
        addTooltip(DataComponents.CONSUMABLE, display, consumable -> addConsumableTooltip(consumable, context, builder));
        addTooltip(DataComponents.FOOD, display, foodProperties -> addFoodTooltip(foodProperties, builder));
        addTooltip(VPDataComponentTypes.EXTRA_FOOD.get(), display, extraFood -> addExtraFoodTooltip(extraFood, builder));

        if (is(Items.CAKE))
            VPBlock.cast(Blocks.CAKE).getConfigComponents().get(BlockConfigComponentTypes.FOOD).ifPresent(foodProperties ->
                    addFoodTooltip(foodProperties, builder));

        addTooltip(DataComponents.PROVIDES_TRIM_MATERIAL, display, providesTrimMaterial ->
                addTrimMaterialTooltip(providesTrimMaterial, builder));
    }

    @Inject(method = "addDetailsToTooltip", at = @At(value = "FIELD",
            target = "Lnet/minecraft/core/component/DataComponents;CHARGED_PROJECTILES:Lnet/minecraft/core/component/DataComponentType;",
            opcode = Opcodes.GETSTATIC))
    private void addExtraTooltips1(Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag tooltipFlag,
                                   Consumer<Component> builder, CallbackInfo ci) {
        addTooltip(DataComponents.TOOL, display, tool -> addToolTooltip(tool, builder));
        addTooltip(DataComponents.ATTACK_RANGE, display, attackRange -> addAttackRangeTooltip(attackRange, builder));
        addTooltip(DataComponents.KINETIC_WEAPON, display, kineticWeapon -> addKineticWeaponTooltip(kineticWeapon, builder));
        addTooltip(DataComponents.WEAPON, display, weapon -> addWeaponTooltip(weapon, builder));

        if (getItem() instanceof ProjectileWeaponItem projectileWeaponItem)
            addProjectileWeaponTooltip(projectileWeaponItem, builder);
    }

    @Inject(method = "addDetailsToTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isDamaged()Z"))
    private void addRepairLimitTooltip(Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag tooltipFlag,
                                       Consumer<Component> builder, CallbackInfo ci) {
        RepairWithItem repairWithItem = getRepairWithItem();
        if (repairWithItem == null || !display.shows(VPDataComponentTypes.REPAIR_LIMIT.get()))
            return;

        int maxRepairLimit = getMaxRepairLimit();
        builder.accept(COMPONENT_REPAIR_LIMIT.get(maxRepairLimit - getRepairLimit(), maxRepairLimit));
    }

    @Redirect(method = "onUseTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/Consumable;shouldEmitParticlesAndSounds(I)Z"))
    private boolean redirectEatingEffectCheck(Consumable instance, int useItemRemainingTicks, @Local(argsOnly = true) LivingEntity livingEntity) {
        int duration = getUseDuration(livingEntity);
        return duration - useItemRemainingTicks > duration * Consumable.CONSUME_EFFECTS_START_FRACTION
                && useItemRemainingTicks % Consumable.CONSUME_EFFECTS_INTERVAL == 0;
    }
}
