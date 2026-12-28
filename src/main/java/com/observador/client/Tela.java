package com.observador.client;

import com.observador.Observador;
import com.observador.Rede;
import com.observador.Sanidade;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Observador.ID, value = Dist.CLIENT)
public class Tela {
    private static final ResourceLocation TURVO =
            new ResourceLocation(Observador.ID, "shaders/post/turvo.json");

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null) return;
        boolean ligado = mc.gameRenderer.currentEffect() != null
                && mc.gameRenderer.currentEffect().getName().equals(TURVO.toString());
        boolean deveLigar = Rede.sanidadeCliente >= Sanidade.ALTA
                && !mc.player.isCreative() && !mc.player.isSpectator();
        if (deveLigar && !ligado) mc.gameRenderer.loadEffect(TURVO);
        else if (!deveLigar && ligado) mc.gameRenderer.shutdownEffect();
    }

    @SubscribeEvent
    public static void sair(ClientPlayerNetworkEvent.LoggingOut event) {
        Rede.sanidadeCliente = 0;
    }
}
