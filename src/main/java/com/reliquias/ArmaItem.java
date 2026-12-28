package com.reliquias;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ArmaItem extends SwordItem {
    private final Poder poder; // pode ser null
    private final String apelido; // null = arma comum
    private final String lore;

    public ArmaItem(int bonus, float velocidade, Poder poder, String apelido, String lore, Properties props) {
        super(Tiers.NETHERITE, bonus, velocidade, props);
        this.poder = poder;
        this.apelido = apelido;
        this.lore = lore;
    }

    public boolean exclusiva() {
        return apelido != null;
    }

    public static void vincular(ItemStack stack, Player p) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putUUID("dono", p.getUUID());
        tag.putString("donoNome", p.getGameProfile().getName());
    }

    public static boolean podeUsar(ItemStack stack, Player p) {
        CompoundTag tag = stack.getTag();
        return tag == null || !tag.hasUUID("dono") || tag.getUUID("dono").equals(p.getUUID());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (poder == null) return InteractionResultHolder.pass(stack);
        if (player instanceof ServerPlayer p) {
            if (!podeUsar(stack, p)) {
                p.displayClientMessage(Component.literal("Esta relíquia não reconhece você."), true);
                return InteractionResultHolder.fail(stack);
            }
            if (exclusiva() && !stack.getOrCreateTag().hasUUID("dono")) vincular(stack, p);
            poder.usar(p);
            p.getCooldowns().addCooldown(this, poder.recarga * 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> linhas, TooltipFlag flag) {
        if (exclusiva()) {
            linhas.add(Component.literal("Relíquia de " + apelido).withStyle(ChatFormatting.GOLD));
        }
        linhas.add(Component.literal(lore).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        if (poder != null) {
            linhas.add(Component.literal("Botão direito: " + poder.descricao
                    + " (" + poder.recarga + "s)").withStyle(ChatFormatting.AQUA));
        }
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.hasUUID("dono")) {
            linhas.add(Component.literal("Vinculada a " + tag.getString("donoNome"))
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
    }
}
