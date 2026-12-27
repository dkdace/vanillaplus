package com.dace.vanillaplus.mixin.world.entity;

import com.dace.vanillaplus.data.VPDataComponentMap;
import com.dace.vanillaplus.data.registryobject.VPAttributes;
import com.dace.vanillaplus.extension.world.entity.VPEntity;
import com.dace.vanillaplus.extension.world.entity.VPEntityType;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin<T extends Entity> implements VPEntity<T> {
    @Shadow
    public int tickCount;
    @Shadow
    @Final
    protected RandomSource random;
    @Unique
    private boolean wasSpawned = false;
    @Unique
    @Nullable
    @Getter
    @Setter
    private String allianceId;

    @Shadow
    public abstract Vec3 position();

    @Shadow
    public abstract double getX();

    @Shadow
    public abstract double getY();

    @Shadow
    public abstract double getY(double progress);

    @Shadow
    public abstract double getZ();

    @Shadow
    public abstract float getYRot();

    @Shadow
    public abstract boolean onGround();

    @Shadow
    public abstract boolean isOnFire();

    @Shadow
    public abstract boolean isInWater();

    @Shadow
    public abstract SynchedEntityData getEntityData();

    @Shadow
    @Nullable
    public abstract Entity getVehicle();

    @Shadow
    public abstract EntityType<?> getType();

    @Shadow
    public abstract Level level();

    @Shadow
    public abstract boolean closerThan(Entity other, double distance);

    @Shadow
    public abstract SoundSource getSoundSource();

    @Shadow
    public abstract void playSound(SoundEvent sound, float volume, float pitch);

    @Shadow
    @Nullable
    public abstract ItemEntity spawnAtLocation(ServerLevel level, ItemLike resource);

    @Shadow
    @Nullable
    public abstract LivingEntity getControllingPassenger();

    @Shadow
    protected abstract boolean shouldPlayLavaHurtSound();

    @Shadow
    public ProjectileDeflection deflection(Projectile projectile) {
        throw new UnsupportedOperationException();
    }

    @Shadow
    public float getBlockExplosionResistance(Explosion explosion, BlockGetter level, BlockPos pos, BlockState block, FluidState fluid,
                                             float resistance) {
        return 0;
    }

    @Shadow
    public void thunderHit(ServerLevel level, LightningBolt lightningBolt) {
    }

    @Shadow
    public abstract void discard();

    @Unique
    protected void onSpawn() {
    }

    @Override
    @NonNull
    public final VPDataComponentMap getConfigComponents() {
        return VPEntityType.cast(getType()).getConfigComponents();
    }

    @Inject(method = "onAddedToLevel", at = @At("TAIL"))
    private void onAddedToLevel(CallbackInfo ci) {
        if (wasSpawned)
            return;

        wasSpawned = true;
        onSpawn();
    }

    @Inject(method = "saveWithoutId", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;addAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueOutput;)V"))
    private void save(ValueOutput output, CallbackInfo ci) {
        output.putBoolean("WasSpawned", wasSpawned);
        if (allianceId != null)
            output.putString("AllianceId", allianceId);
    }

    @Inject(method = "load", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;readAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueInput;)V"))
    private void load(ValueInput input, CallbackInfo ci) {
        wasSpawned = input.getBooleanOr("WasSpawned", false);
        allianceId = input.getString("AllianceId").orElse(null);
    }

    @ModifyArg(method = {"playStepSound", "playMuffledStepSound", "playCombinationStepSounds"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"), index = 1)
    private float modifyFootstepVolume(float volume) {
        return getThis() instanceof LivingEntity livingEntity
                ? (float) (volume * livingEntity.getAttributeValue(VPAttributes.VIBRATION_TRANSMIT_RANGE.getHolder().orElseThrow()))
                : volume;
    }

    @ModifyReturnValue(method = "considersEntityAsAlly", at = @At("RETURN"))
    protected boolean modifyAllyCondition(boolean isAllied, @Local(argsOnly = true) Entity other) {
        String otherAllianceId = ((EntityMixin<?>) (Object) other).allianceId;
        return allianceId != null && allianceId.equals(otherAllianceId) || isAllied;
    }
}
