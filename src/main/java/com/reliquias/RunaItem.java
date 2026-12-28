package com.reliquias;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class RunaItem extends Item {
    private final Poder poder;

    public RunaItem(Poder poder, Properties props) {
        super(props);
        this.poder = poder;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) {
            poder.usar(p);
            p.getCooldowns().addCooldown(this, poder.recarga * 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.literal(poder.descricao + " (" + poder.recarga + "s)")
                .withStyle(ChatFormatting.AQUA));
    }
}
