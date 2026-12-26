package com.dace.vanillaplus.data.registryobject;

import com.dace.vanillaplus.data.StaticRegistry;
import com.dace.vanillaplus.world.entity.CrossbowMobConfig;
import com.dace.vanillaplus.world.entity.animal.golem.IronGolemConfig;
import com.dace.vanillaplus.world.entity.boss.enderdragon.EnderDragonConfig;
import com.dace.vanillaplus.world.entity.config.ConditionalModifierList;
import com.dace.vanillaplus.world.entity.config.MobEffectModifier;
import com.dace.vanillaplus.world.entity.decoration.ArmorStandConfig;
import com.dace.vanillaplus.world.entity.monster.RavagerConfig;
import com.dace.vanillaplus.world.entity.monster.SilverfishConfig;
import com.dace.vanillaplus.world.entity.monster.WitchConfig;
import com.dace.vanillaplus.world.entity.monster.breeze.BreezeConfig;
import com.dace.vanillaplus.world.entity.monster.cubemob.SlimeConfig;
import com.dace.vanillaplus.world.entity.monster.cubemob.SulfurCubeConfig;
import com.dace.vanillaplus.world.entity.monster.skeleton.SkeletonConfig;
import com.dace.vanillaplus.world.entity.npc.NpcConfig;
import com.dace.vanillaplus.world.entity.npc.villager.VillagerConfig;
import com.dace.vanillaplus.world.entity.projectile.FireworkRocketConfig;
import com.dace.vanillaplus.world.entity.raid.RaiderConfig;
import com.mojang.serialization.Codec;
import lombok.NonNull;
import lombok.experimental.UtilityClass;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.function.Supplier;

/**
 * 엔티티 설정의 데이터 요소 타입을 관리하는 클래스.
 */
@UtilityClass
public final class EntityConfigComponentTypes {
    public static final RegistryObject<Codec<List<AttributeInstance.Packed>>> ATTRIBUTES = create(
            "attributes", () -> AttributeInstance.Packed.LIST_CODEC);
    public static final RegistryObject<Codec<ConditionalModifierList<MobEffectModifier, LivingEntity>>> MOB_EFFECTS = create(
            "mob_effects", () -> ConditionalModifierList.createCodec(MobEffectModifier.CODEC));
    public static final RegistryObject<Codec<Boolean>> CAN_USE_SHIELDS = create(
            "can_use_shields", () -> Codec.BOOL);
    public static final RegistryObject<Codec<Boolean>> ATTACK_NPCS = create(
            "attack_npcs", () -> Codec.BOOL);
    public static final RegistryObject<Codec<NpcConfig>> NPC = create(
            "npc", () -> NpcConfig.CODEC);
    public static final RegistryObject<Codec<CrossbowMobConfig>> CROSSBOW_MOB = create(
            "crossbow_mob", () -> CrossbowMobConfig.CODEC);
    public static final RegistryObject<Codec<FireworkRocketConfig>> FIREWORK_ROCKET = create(
            "firework_rocket", () -> FireworkRocketConfig.CODEC);
    public static final RegistryObject<Codec<ArmorStandConfig>> ARMOR_STAND = create(
            "armor_stand", () -> ArmorStandConfig.CODEC);
    public static final RegistryObject<Codec<VillagerConfig>> VILLAGER = create(
            "villager", () -> VillagerConfig.CODEC);
    public static final RegistryObject<Codec<IronGolemConfig>> IRON_GOLEM = create(
            "iron_golem", () -> IronGolemConfig.CODEC);
    public static final RegistryObject<Codec<SkeletonConfig>> SKELETON = create(
            "skeleton", () -> SkeletonConfig.CODEC);
    public static final RegistryObject<Codec<RaiderConfig>> RAIDER = create(
            "raider", () -> RaiderConfig.CODEC);
    public static final RegistryObject<Codec<RavagerConfig>> RAVAGER = create(
            "ravager", () -> RavagerConfig.CODEC);
    public static final RegistryObject<Codec<WitchConfig>> WITCH = create(
            "witch", () -> WitchConfig.CODEC);
    public static final RegistryObject<Codec<SlimeConfig>> SLIME = create(
            "slime", () -> SlimeConfig.CODEC);
    public static final RegistryObject<Codec<SulfurCubeConfig>> SULFUR_CUBE = create(
            "sulfur_cube", () -> SulfurCubeConfig.CODEC);
    public static final RegistryObject<Codec<SilverfishConfig>> SILVERFISH = create(
            "silverfish", () -> SilverfishConfig.CODEC);
    public static final RegistryObject<Codec<BreezeConfig>> BREEZE = create(
            "breeze", () -> BreezeConfig.CODEC);
    public static final RegistryObject<Codec<EnderDragonConfig>> ENDER_DRAGON = create(
            "ender_dragon", () -> EnderDragonConfig.CODEC);

    @NonNull
    private static <T> RegistryObject<Codec<T>> create(@NonNull String name, @NonNull Supplier<Codec<T>> onCodec) {
        return StaticRegistry.ENTITY_CONFIG_COMPONENT_TYPE.register(name, () -> Codec.lazyInitialized(onCodec));
    }
}
