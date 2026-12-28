package com.reliquias;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** Invoca um chefe no bloco clicado. */
public class SeloItem extends Item {
    private final Supplier<EntityType<Chefe>> chefe;

    public SeloItem(Supplier<EntityType<Chefe>> chefe, Properties props) {
        super(props);
        this.chefe = chefe;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (!(ctx.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (level.getDifficulty() == Difficulty.PEACEFUL) return InteractionResult.FAIL;
        BlockPos pos = ctx.getClickedPos().above();
        Chefe c = chefe.get().create(level);
        if (c == null) return InteractionResult.FAIL;
        c.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        if (!level.noCollision(c)) {
            if (ctx.getPlayer() != null) {
                ctx.getPlayer().displayClientMessage(Component.literal("Precisa de mais espaço."), true);
            }
            return InteractionResult.FAIL;
        }
        c.escalar();
        level.addFreshEntity(c);
        ctx.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
}
