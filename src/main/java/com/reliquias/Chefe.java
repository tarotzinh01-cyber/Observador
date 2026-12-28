package com.reliquias;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class Chefe extends Monster {
    public enum Tipo { COLOSSO, RAINHA, REI }

    public final Tipo tipo;
    private final ServerBossEvent barra;
    private int jogadores = 1;

    public Chefe(EntityType<? extends Monster> type, Level level, Tipo tipo) {
        super(type, level);
        this.tipo = tipo;
        this.xpReward = 500;
        this.barra = new ServerBossEvent(Component.translatable(type.getDescriptionId()),
                tipo == Tipo.RAINHA ? BossEvent.BossBarColor.BLUE
                        : tipo == Tipo.REI ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.GREEN,
                BossEvent.BossBarOverlay.NOTCHED_10);
        setPersistenceRequired();
    }

    public static AttributeSupplier atributos(double vida, double dano, double velocidade) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, vida)
                .add(Attributes.ATTACK_DAMAGE, dano)
                .add(Attributes.MOVEMENT_SPEED, velocidade)
                .add(Attributes.ARMOR, 14)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 48)
                .build();
    }

    public void escalar() {
        jogadores = Math.max(1, level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(32)).size());
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 24));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Limite de dano por golpe e resistência extra com mais jogadores. */
    @Override
    public boolean hurt(DamageSource fonte, float valor) {
        float limitado = Math.min(valor, 30F) / (1F + 0.35F * (jogadores - 1));
        return super.hurt(fonte, limitado);
    }

    @Override
    protected void customServerAiStep() {
        barra.setProgress(getHealth() / getMaxHealth());
        boolean furia = getHealth() < getMaxHealth() / 2;
        if (tickCount % (furia ? 70 : 120) != 0 || !(getTarget() instanceof ServerPlayer alvo)) return;
        ServerLevel level = (ServerLevel) level();

        // contra quem voa ou fica longe: puxa de volta
        if (distanceTo(alvo) > 10) {
            alvo.stopFallFlying();
            alvo.setDeltaMovement(position().subtract(alvo.position()).normalize().scale(1.6));
            alvo.hurtMarked = true;
        }

        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(9),
                j -> !j.isCreative() && !j.isSpectator())) {
            switch (tipo) {
                case COLOSSO -> {
                    p.hurt(damageSources().mobAttack(this), 12);
                    p.setDeltaMovement(p.getDeltaMovement().add(0, 1.0, 0));
                    p.hurtMarked = true;
                }
                case RAINHA -> {
                    p.hurt(damageSources().indirectMagic(this, this), 10);
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
                    p.setTicksFrozen(300);
                }
                case REI -> {
                    p.hurt(damageSources().indirectMagic(this, this), 14);
                    p.setSecondsOnFire(6);
                }
            }
        }
        level.sendParticles(tipo == Tipo.COLOSSO ? ParticleTypes.EXPLOSION
                        : tipo == Tipo.RAINHA ? ParticleTypes.SNOWFLAKE : ParticleTypes.LAVA,
                getX(), getY() + 1, getZ(), 80, 4, 1, 4, 0.05);
        playSound(SoundEvents.GENERIC_EXPLODE, 1.5F, 0.6F);

        // fase 2: ajudantes
        if (furia) {
            var ajudante = (tipo == Tipo.COLOSSO ? EntityType.HUSK
                    : tipo == Tipo.RAINHA ? EntityType.STRAY : EntityType.BLAZE).create(level);
            if (ajudante != null && level.getEntitiesOfClass(Monster.class,
                    getBoundingBox().inflate(16)).size() < 6) {
                ajudante.moveTo(getX() + 2, getY(), getZ() + 2, 0, 0);
                level.addFreshEntity(ajudante);
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource fonte, int sorte, boolean porJogador) {
        super.dropCustomDeathLoot(fonte, sorte, porJogador);
        switch (tipo) {
            case COLOSSO -> {
                spawnAtLocation(Reliquias.NUCLEO_COLOSSO.get());
                spawnAtLocation(Reliquias.RUNA_TERRA.get());
                spawnAtLocation(Reliquias.MARTELO.get());
            }
            case RAINHA -> {
                spawnAtLocation(Reliquias.NUCLEO_RAINHA.get());
                spawnAtLocation(Reliquias.RUNA_GELO.get());
                spawnAtLocation(Reliquias.LANCA.get());
            }
            case REI -> {
                spawnAtLocation(Reliquias.NUCLEO_REI.get());
                spawnAtLocation(Reliquias.RUNA_FOGO.get());
                spawnAtLocation(Reliquias.ESPADA.get());
            }
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        barra.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        barra.removePlayer(p);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Jogadores", jogadores);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        jogadores = Math.max(1, tag.getInt("Jogadores"));
    }
}
