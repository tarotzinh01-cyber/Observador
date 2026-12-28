package com.reliquias;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.RegistryObject;

/** Bônus do conjunto, armas vinculadas e comandos. */
public class Jogo {
    @SubscribeEvent
    public void conjunto(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide
                || event.player.tickCount % 40 != 0) return;
        for (ItemStack s : event.player.getArmorSlots()) {
            if (!(s.getItem() instanceof ArmorItem a) || !(a.getMaterial() instanceof ArmaduraAncestral)) return;
        }
        event.player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, false, false));
        event.player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0, false, false));
    }

    @SubscribeEvent
    public void dono(LivingHurtEvent event) {
        if (event.getSource().getDirectEntity() instanceof Player p
                && !ArmaItem.podeUsar(p.getMainHandItem(), p)
                && p.getMainHandItem().getItem() instanceof ArmaItem) {
            event.setAmount(1F);
        }
    }

    @SubscribeEvent
    public void comandos(RegisterCommandsEvent event) {
        var dar = Commands.literal("dar");
        for (RegistryObject<ArmaItem> arma : Reliquias.EXCLUSIVAS) {
            String nome = arma.getId().getPath().substring("reliquia_".length());
            dar.then(Commands.literal(nome)
                    .then(Commands.argument("jogador", EntityArgument.player())
                            .executes(c -> entregar(c, arma))));
        }
        var construir = Commands.literal("construir");
        for (Arena.Tipo tipo : Arena.Tipo.values()) {
            construir.then(Commands.literal(tipo.name().toLowerCase(Locale.ROOT)).executes(c -> {
                var level = c.getSource().getLevel();
                BlockPos aqui = BlockPos.containing(c.getSource().getPosition());
                Arena.construir(level, aqui.offset(3, -1, 3), tipo);
                return 1;
            }));
        }
        event.getDispatcher().register(Commands.literal("reliquias")
                .requires(s -> s.hasPermission(2)).then(dar).then(construir));
    }

    private static int entregar(CommandContext<CommandSourceStack> c, RegistryObject<ArmaItem> arma)
            throws CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "jogador");
        ItemStack stack = new ItemStack(arma.get());
        ArmaItem.vincular(stack, p);
        if (!p.getInventory().add(stack)) p.drop(stack, false);
        return 1;
    }
}
