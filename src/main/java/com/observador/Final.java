package com.observador;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Com as 4 páginas, clique no altar da capela. */
public class Final {
    @SubscribeEvent
    public void altar(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer p)
                || !(event.getLevel() instanceof ServerLevel level)
                || event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND
                || !level.getBlockState(event.getPos()).is(Blocks.CRYING_OBSIDIAN)) return;

        List<Item> paginas = List.of(Observador.PAGINA_1.get(), Observador.PAGINA_2.get(),
                Observador.PAGINA_3.get(), Observador.PAGINA_4.get());
        long tem = paginas.stream()
                .filter(i -> p.getInventory().items.stream().anyMatch(s -> s.is(i))).count();
        if (tem < 4) {
            p.displayClientMessage(Component.literal("Faltam páginas: " + tem + "/4"), true);
            return;
        }
        if (!level.getEntitiesOfClass(WatcherEntity.class, p.getBoundingBox().inflate(64),
                WatcherEntity::isChefe).isEmpty()) return;
        WatcherEntity chefe = Observador.WATCHER.get().create(level);
        if (chefe == null) return;
        chefe.moveTo(event.getPos().getX() + 0.5, event.getPos().getY(), event.getPos().getZ() - 4.5, 180, 0);
        chefe.tornarChefe();
        if (!level.addFreshEntity(chefe)) return;
        for (Item i : paginas) {
            for (var s : p.getInventory().items) {
                if (s.is(i)) {
                    s.shrink(1);
                    break;
                }
            }
        }
        level.playSound(null, event.getPos(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 0.7F);
    }
}
