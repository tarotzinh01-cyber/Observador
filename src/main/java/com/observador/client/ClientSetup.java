package com.observador.client;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.systems.RenderSystem;
import com.observador.Imitador;

import com.observador.Observador;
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
    private static final ResourceLocation CEREBRO =
            new ResourceLocation(Observador.ID, "textures/gui/cerebro_anim.png");
    private static float mostrado;
    private static long ultimo;

    @SubscribeEvent
    public static void hud(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("sanidade", (gui, g, partial, w, h) -> {
            if (Minecraft.getInstance().options.hideGui) return;
            long agora = System.currentTimeMillis();
            float passo = Math.min(1F, (agora - ultimo) / 400F);
            ultimo = agora;
            mostrado += (Rede.sanidadeCliente - mostrado) * passo;
            float f = mostrado / 100F;

            // pulsa mais rápido e treme quanto maior o valor
            double fase = (agora % 100000L) / 1000.0 * (1.5 + f * 9);
            float pulso = mostrado < 1 ? 0F : (float) Math.max(0, Math.sin(fase)) * (0.03F + f * 0.09F);
            float escala = 1.0F + f * 0.5F + pulso;
            float tremor = f > 0.6F ? (float) Math.sin(agora / 23.0) * (f - 0.6F) * 4F : 0F;

            g.pose().pushPose();
            g.pose().translate(30 + tremor, 30, 0);
            g.pose().scale(escala, escala, 1F);
            RenderSystem.enableBlend();
            quadro(g, 0, 1F);                       // cérebro escuro
            quadro(g, 1, Math.min(1F, f * 1.3F));   // ganha cor
            quadro(g, 2, Math.max(0F, (f - 0.3F) * 1.6F) * (0.75F + pulso * 2F)); // veias
            if (f >= 0.9F && agora % 3000 > 250) quadro(g, 3, 1F); // olho
            g.setColor(1F, 1F, 1F, 1F);
            g.pose().popPose();
            g.drawCenteredString(gui.getFont(), Math.round(mostrado) + "%", 30, 56,
                    f >= 0.6F ? 0xFF5555 : 0xFFFFFF);
        });
    }

    private static void quadro(GuiGraphics g, int indice, float alfa) {
        g.setColor(1F, 1F, 1F, Math.min(1F, alfa));
        g.blit(CEREBRO, -16, -16, indice * 32, 0, 32, 32, 128, 32);
    }

    private static <T extends Mob> void humano(EntityRenderersEvent.RegisterRenderers event,
                                               EntityType<T> tipo, String nome) {
        ResourceLocation tex = new ResourceLocation(Observador.ID, "textures/entity/" + nome + ".png");
        event.registerEntityRenderer(tipo, context -> new HumanoidMobRenderer<T, HumanoidModel<T>>(
                context, new HumanoidModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F) {
            @Override
            public ResourceLocation getTextureLocation(T entity) {
                return tex;
            }
        });
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        humano(event, Observador.WATCHER.get(), "observador");
        humano(event, Observador.SUSSURRADOR.get(), "sussurrador");
        humano(event, Observador.MINEIRO.get(), "mineiro");
        humano(event, Observador.VULTO.get(), "vulto");
        event.registerEntityRenderer(Observador.IMITADOR.get(), context ->
                new HumanoidMobRenderer<Imitador, PlayerModel<Imitador>>(
                        context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F) {
                    @Override
                    public ResourceLocation getTextureLocation(Imitador entity) {
                        var conexao = Minecraft.getInstance().getConnection();
                        var info = conexao == null ? null : conexao.getPlayerInfo(entity.copiado());
                        return info != null ? info.getSkinLocation()
                                : DefaultPlayerSkin.getDefaultSkin(entity.copiado());
                    }
                });
    }
}
