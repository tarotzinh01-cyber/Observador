package com.reliquias.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reliquias.Chefe;
import com.reliquias.Reliquias;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Reliquias.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class Cliente {
    private static ModelLayerLocation camada(String nome) {
        return new ModelLayerLocation(new ResourceLocation(Reliquias.ID, nome), "main");
    }

    @SubscribeEvent
    public static void camadas(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(camada("colosso"), ModeloChefe::colosso);
        event.registerLayerDefinition(camada("rainha"), ModeloChefe::rainha);
        event.registerLayerDefinition(camada("rei"), ModeloChefe::rei);
    }

    @SubscribeEvent
    public static void desenhos(EntityRenderersEvent.RegisterRenderers event) {
        registrar(event, Reliquias.COLOSSO.get(), "colosso", 1.8F);
        registrar(event, Reliquias.RAINHA.get(), "rainha", 1.7F);
        registrar(event, Reliquias.REI.get(), "rei", 2.1F);
    }

    private static void registrar(EntityRenderersEvent.RegisterRenderers event, EntityType<Chefe> tipo,
                                  String nome, float escala) {
        ResourceLocation textura = new ResourceLocation(Reliquias.ID, "textures/entity/" + nome + ".png");
        event.registerEntityRenderer(tipo, ctx -> new MobRenderer<Chefe, ModeloChefe>(
                ctx, new ModeloChefe(ctx.bakeLayer(camada(nome))), escala * 0.6F) {
            @Override
            public ResourceLocation getTextureLocation(Chefe chefe) {
                return textura;
            }

            @Override
            protected void scale(Chefe chefe, PoseStack pose, float parcial) {
                pose.scale(escala, escala, escala);
            }
        });
    }
}
