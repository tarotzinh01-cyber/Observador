package com.reliquias;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Habilidades de runas e armas. Não ferem outros jogadores e não quebram blocos. */
public enum Poder {
    TERRA("Lança os inimigos para o alto", 20),
    GELO("Congela tudo ao redor", 25),
    FOGO("Explosão de chamas", 25),
    INVESTIDA("Avanço cortante", 8),
    ECLIPSE("Escuridão que enfraquece", 25),
    TROVAO("Chama raios nos inimigos", 30),
    TRIPLO("Três ondas seguidas de dano", 20),
    FENIX("Cura você e aliados e queima inimigos", 45),
    DESTINO("Poder sorteado pelo destino", 20);

    public final String descricao;
    public final int recarga; // segundos

    Poder(String descricao, int recarga) {
        this.descricao = descricao;
        this.recarga = recarga;
    }

    public void usar(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        Poder poder = this == DESTINO ? values()[p.getRandom().nextInt(8)] : this;
        if (poder == INVESTIDA) {
            Vec3 v = p.getViewVector(1F).scale(2.2);
            p.setDeltaMovement(v.x, 0.3, v.z);
            p.hurtMarked = true;
        }
        for (LivingEntity alvo : level.getEntitiesOfClass(LivingEntity.class,
                p.getBoundingBox().inflate(7), e -> e != p && !(e instanceof Player) && e.isAlive())) {
            switch (poder) {
                case TERRA -> {
                    dano(p, alvo, 14);
                    alvo.setDeltaMovement(0, 1.1, 0);
                    alvo.hurtMarked = true;
                }
                case GELO -> {
                    dano(p, alvo, 10);
                    alvo.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3));
                    alvo.setTicksFrozen(300);
                }
                case FOGO -> {
                    dano(p, alvo, 16);
                    alvo.setSecondsOnFire(8);
                }
                case INVESTIDA -> dano(p, alvo, 15);
                case ECLIPSE -> {
                    dano(p, alvo, 12);
                    alvo.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1));
                    alvo.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
                }
                case TROVAO -> {
                    var raio = EntityType.LIGHTNING_BOLT.create(level);
                    if (raio != null) {
                        raio.moveTo(alvo.position());
                        raio.setVisualOnly(true);
                        level.addFreshEntity(raio);
                    }
                    dano(p, alvo, 18);
                }
                case TRIPLO -> {
                    for (int i = 0; i < 3; i++) {
                        alvo.invulnerableTime = 0;
                        dano(p, alvo, 7);
                    }
                }
                case FENIX -> {
                    dano(p, alvo, 10);
                    alvo.setSecondsOnFire(6);
                }
                default -> {}
            }
        }
        if (poder == FENIX) {
            for (Player aliado : level.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(7))) {
                aliado.heal(12);
                aliado.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
            }
        }
        SimpleParticleType particula = switch (poder) {
            case GELO -> ParticleTypes.SNOWFLAKE;
            case FOGO, FENIX -> ParticleTypes.FLAME;
            case ECLIPSE -> ParticleTypes.SOUL_FIRE_FLAME;
            case TROVAO -> ParticleTypes.ELECTRIC_SPARK;
            case TERRA -> ParticleTypes.EXPLOSION;
            default -> ParticleTypes.SWEEP_ATTACK;
        };
        level.sendParticles(particula, p.getX(), p.getY() + 1, p.getZ(), 60, 3, 0.8, 3, 0.05);
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1F, 0.6F);
    }

    private static void dano(ServerPlayer p, LivingEntity alvo, float valor) {
        alvo.hurt(p.damageSources().indirectMagic(p, p), valor);
    }
}
