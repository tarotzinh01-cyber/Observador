package com.observador;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(Observador.ID)
public class Observador {
    public static final String ID = "observador";

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ID);

    public static final RegistryObject<EntityType<WatcherEntity>> WATCHER =
            ENTITIES.register("observador", () -> EntityType.Builder
                    .of(WatcherEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(ID + ":observador"));

    public static final RegistryObject<Item> EGG = ITEMS.register("observador_spawn_egg",
            () -> new ForgeSpawnEggItem(WATCHER, 0x050505, 0xEEEEEE, new Item.Properties()));

    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, ID);

    public static final RegistryObject<Item> REMEDIO = ITEMS.register("remedio",
            () -> new RemedioItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<SoundEvent> SUSSURRO = SOUNDS.register("sussurro",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, "sussurro")));

    static {
        FEATURES.register("cabana", () -> new Estrutura(false));
        FEATURES.register("capela", () -> new Estrutura(true));
    }

    public Observador() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        SOUNDS.register(bus);
        FEATURES.register(bus);
        Rede.registrar();
        MinecraftForge.EVENT_BUS.register(new Sanidade());
        bus.addListener(this::attributes);
        bus.addListener(this::creativeTab);
        MinecraftForge.EVENT_BUS.register(new Haunting());
    }

    private void attributes(EntityAttributeCreationEvent event) {
        event.put(WATCHER.get(), WatcherEntity.attributes().build());
    }

    private void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) event.accept(EGG);
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) event.accept(REMEDIO);
    }
}
