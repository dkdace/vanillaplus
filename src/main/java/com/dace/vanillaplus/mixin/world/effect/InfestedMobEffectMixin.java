package com.dace.vanillaplus.mixin.world.effect;

import com.dace.vanillaplus.extension.world.entity.VPEntity;
import com.dace.vanillaplus.extension.world.entity.monster.VPSilverfish;
import com.dace.vanillaplus.util.IdentifierUtil;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.InfestedMobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.level.gamerules.GameRules;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(InfestedMobEffect.class)
public abstract class InfestedMobEffectMixin extends MobEffectMixin<InfestedMobEffect> {
    @Unique
    private static final Identifier CHANCE_TO_SPAWN_SILVERFISH_UPON_TAKING_DAMAGE_VALUE_ID = IdentifierUtil.fromPath("chance_to_spawn_silverfish_upon_taking_damage");
    @Unique
    private static final Identifier NUMBER_OF_SILVERFISH_TO_SPAWN_UPON_DEATH_VALUE_ID = IdentifierUtil.fromPath("number_of_silverfish_to_spawn_upon_death");

    @Override
    public void onMobRemoved(ServerLevel level, LivingEntity mob, int amplifier, Entity.RemovalReason reason) {
        if (reason != Entity.RemovalReason.KILLED)
            return;

        getConfig().calculate(NUMBER_OF_SILVERFISH_TO_SPAWN_UPON_DEATH_VALUE_ID, amplifier).map(Float::intValue).ifPresent(value -> {
            int maxEntityCramming = level.getGameRules().get(GameRules.MAX_ENTITY_CRAMMING);
            if (maxEntityCramming >= 1) {
                List<Silverfish> list = new ArrayList<>();
                mob.level().getEntities(EntityTypes.SILVERFISH, mob.getBoundingBox().inflate(1),
                        silverfish -> silverfish != mob, list, maxEntityCramming);

                value = Math.min(maxEntityCramming - list.size(), value);
            }

            for (int i = 0; i < value; i++) {
                Silverfish silverfish = EntityTypes.SILVERFISH.create(level, EntitySpawnReason.TRIGGERED);
                if (silverfish == null)
                    return;

                VPSilverfish vpSilverfish = VPSilverfish.cast(silverfish);
                vpSilverfish.setAllianceId(VPEntity.cast(mob).getAllianceId());
                vpSilverfish.setSpawnedByInfested(true);

                silverfish.snapTo(mob.getX(), mob.getY(), mob.getZ(), level.getRandom().nextFloat() * 360, 0);
                level.addFreshEntity(silverfish);
            }
        });
    }

    @ModifyExpressionValue(method = "onMobHurt", at = @At(value = "FIELD", target = "Lnet/minecraft/world/effect/InfestedMobEffect;chanceToSpawn:F",
            opcode = Opcodes.GETFIELD))
    private float modifySilverfishSpawnChance(float chanceToSpawn, @Local(argsOnly = true) int amplifier) {
        return getConfig().calculate(CHANCE_TO_SPAWN_SILVERFISH_UPON_TAKING_DAMAGE_VALUE_ID, amplifier).orElse(chanceToSpawn);
    }

    @Definition(id = "mob", local = @Local(type = LivingEntity.class, argsOnly = true))
    @Definition(id = "getRandom", method = "Lnet/minecraft/world/entity/LivingEntity;getRandom()Lnet/minecraft/util/RandomSource;")
    @Definition(id = "nextFloat", method = "Lnet/minecraft/util/RandomSource;nextFloat()F")
    @Definition(id = "chanceToSpawn", field = "Lnet/minecraft/world/effect/InfestedMobEffect;chanceToSpawn:F")
    @Expression("mob.getRandom().nextFloat() <= this.chanceToSpawn")
    @ModifyExpressionValue(method = "onMobHurt", at = @At(value = "INVOKE",
            target = "Ljava/util/function/ToIntFunction;applyAsInt(Ljava/lang/Object;)I"))
    private int modifySilverfishCount(int count) {
        return getConfig().has(CHANCE_TO_SPAWN_SILVERFISH_UPON_TAKING_DAMAGE_VALUE_ID) ? 1 : count;
    }

    @Inject(method = "spawnSilverfish", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Silverfish;snapTo(DDDFF)V"))
    private void setSpawnedByInfested(ServerLevel level, LivingEntity mob, double x, double y, double z, CallbackInfo ci,
                                      @Local(name = "silverfish") Silverfish silverfish) {
        VPSilverfish vpSilverfish = VPSilverfish.cast(silverfish);
        vpSilverfish.setAllianceId(VPEntity.cast(mob).getAllianceId());
        vpSilverfish.setSpawnedByInfested(true);
    }
}
