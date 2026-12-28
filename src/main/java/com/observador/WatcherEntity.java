package com.observador;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class WatcherEntity extends Assombro {
    private boolean chefe;
    private int espera;
    private int stareTicks;
    private boolean natural; // criado pela assombração, some ao amanhecer

    public WatcherEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    public void tornarChefe() {
        chefe = true;
        setPersistenceRequired();
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
        setHealth(200);
        setCustomName(net.minecraft.network.chat.Component.literal("Elias, o Observador"));
        setCustomNameVisible(true);
    }

    public boolean isChefe() {
        return chefe;
    }

    public void markNatural() {
        natural = true;
    }

    @Override
    protected void customServerAiStep() {
        if (natural && level().isDay() && level().canSeeSky(blockPosition())) {
            discard();
            return;
        }
        if (espera > 0) espera--;
        ServerPlayer player = alvo(64);
        if (player == null) {
            freeze();
            return;
        }

        getLookControl().setLookAt(player, 60, 60);

        if (tickCount % 30 == 0 && distanceTo(player) < 24) {
            play(player, SoundEvents.WARDEN_HEARTBEAT, 1.0F);
        }

        if (isSeenByAnyone()) {
            freeze();
            // encarar por 5 segundos faz ele desaparecer
            if (++stareTicks > 100 && !chefe) {
                play(player, SoundEvents.ENDERMAN_TELEPORT, 0.5F);
                discard();
            }
            return;
        }

        stareTicks = 0;
        getNavigation().moveTo(player, 1.0);

        if (distanceTo(player) < 1.8F && espera == 0) {
            espera = 60;
            doHurtTarget(player);
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
            play(player, SoundEvents.WARDEN_ROAR, 1.4F);
            if (!chefe) discard();
        }
    }

    private void freeze() {
        getNavigation().stop();
        getMoveControl().setWantedPosition(getX(), getY(), getZ(), 0);
        setZza(0);
        setDeltaMovement(0, getDeltaMovement().y, 0);
    }

    private boolean isSeenByAnyone() {
        for (var player : level().players()) {
            if (player.isSpectator() || distanceTo(player) > 64
                    || (so != null && !so.equals(player.getUUID()))) continue;
            Vec3 toMe = getEyePosition().subtract(player.getEyePosition()).normalize();
            if (player.getViewVector(1.0F).dot(toMe) > 0.5 && player.hasLineOfSight(this)) {
                return true;
            }
        }
        return false;
    }

    private void play(ServerPlayer player, SoundEvent sound, float pitch) {
        player.playNotifySound(sound, SoundSource.HOSTILE, 1.0F, pitch);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Natural", natural);
        tag.putBoolean("Chefe", chefe);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        natural = tag.getBoolean("Natural");
        chefe = tag.getBoolean("Chefe");
    }
}
