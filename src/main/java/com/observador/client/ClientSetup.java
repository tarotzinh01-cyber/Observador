package com.observador.client;

import com.observador.Observador;
import com.observador.WatcherEntity;
import com.observador.Rede;
import com.observador.Sanidade;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Observador.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Observador.ID, "textures/entity/observador.png");

    @SubscribeEvent
    public static void hud(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("sanidade", (gui, g, partial, w, h) -> {
            if (Minecraft.getInstance().options.hideGui) return;
            g.blit(CEREBRO, 8, 8, 0, 0, 16, 16, 16, 16);
            int v = Rede.sanidadeCliente;
            g.drawString(gui.getFont(), v + "%", 28, 12, v >= Sanidade.ALTA ? 0xFF5555 : 0xFFFFFF);
        });
    }

    private static final ResourceLocation CEREBRO =
            new ResourceLocation(Observador.ID, "textures/gui/cerebro.png");

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Observador.WATCHER.get(), context ->
                new HumanoidMobRenderer<WatcherEntity, HumanoidModel<WatcherEntity>>(
                        context, new HumanoidModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F) {
                    @Override
                    public ResourceLocation getTextureLocation(WatcherEntity entity) {
                        return TEXTURE;
                    }
                });
    }
}
