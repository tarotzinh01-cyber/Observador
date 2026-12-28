package com.reliquias;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(Reliquias.ID)
public class Reliquias {
    public static final String ID = "reliquias";

    private static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<EntityType<?>> ENTIDADES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, ID);
    private static final DeferredRegister<CreativeModeTab> ABAS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    private static final List<RegistryObject<Item>> TODOS = new ArrayList<>();
    public static final List<RegistryObject<ArmaItem>> EXCLUSIVAS = new ArrayList<>();
    private static final ArmorMaterial MATERIAL = new ArmaduraAncestral();

    public static final RegistryObject<ArmaItem> MARTELO = arma("martelo_sismico", 7, -3.0F, Poder.TERRA, null, "O coração do Colosso ainda bate dentro dele.");
    public static final RegistryObject<ArmaItem> LANCA = arma("lanca_glacial", 6, -2.4F, Poder.GELO, null, "Fria como o trono da Rainha.");
    public static final RegistryObject<ArmaItem> ESPADA = arma("espada_infernal", 8, -2.4F, Poder.FOGO, null, "Forjada nas cinzas de um reino.");
    public static final RegistryObject<ArmaItem> ADAGA = arma("adaga_sombria", 3, -1.4F, null, null, "Rápida e silenciosa.");
    public static final RegistryObject<ArmaItem> FOICE = arma("foice_lunar", 6, -2.6F, Poder.INVESTIDA, null, "Corta como a lua minguante.");
    public static final RegistryObject<ArmaItem> MACHADO = arma("machado_titanico", 10, -3.2F, null, null, "Pesado demais para mãos comuns.");
    public static final RegistryObject<ArmaItem> JAPA = arma("reliquia_japa", 9, -2.0F, Poder.INVESTIDA, "Japa",
            "Katana do Sol Nascente: um corte antes de o inimigo piscar.");
    public static final RegistryObject<ArmaItem> ECLIPSE = arma("reliquia_eclipse", 10, -2.4F, Poder.ECLIPSE, "Eclipse",
            "Ceifadora do Eclipse: nasceu no dia em que o sol se apagou.");
    public static final RegistryObject<ArmaItem> WIGUEL = arma("reliquia_wiguel", 11, -2.8F, Poder.TROVAO, "Wiguel",
            "Marreta do Trovão: o céu responde quando ela desce.");
    public static final RegistryObject<ArmaItem> DORITOS = arma("reliquia_doritos", 9, -2.0F, Poder.TRIPLO, "Doritos",
            "Lâmina Triangular: três pontas, três golpes, nenhuma migalha.");
    public static final RegistryObject<ArmaItem> RENE = arma("reliquia_rene", 9, -2.4F, Poder.FENIX, "Rene",
            "Lança da Fênix: quem a carrega não deixa amigo para trás.");
    public static final RegistryObject<ArmaItem> TAROT = arma("reliquia_tarot", 9, -1.8F, Poder.DESTINO, "Tarot",
            "Adaga do Destino: nem o dono sabe a próxima carta.");
    public static final RegistryObject<Item> RUNA_TERRA = item("runa_terra",
            () -> new RunaItem(Poder.TERRA, new Item.Properties().stacksTo(1).fireResistant()));
    public static final RegistryObject<Item> RUNA_GELO = item("runa_gelo",
            () -> new RunaItem(Poder.GELO, new Item.Properties().stacksTo(1).fireResistant()));
    public static final RegistryObject<Item> RUNA_FOGO = item("runa_fogo",
            () -> new RunaItem(Poder.FOGO, new Item.Properties().stacksTo(1).fireResistant()));
    public static final RegistryObject<Item> NUCLEO_COLOSSO = item("nucleo_colosso",
            () -> new Item(new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> NUCLEO_RAINHA = item("nucleo_rainha",
            () -> new Item(new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> NUCLEO_REI = item("nucleo_rei",
            () -> new Item(new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> LIGA = item("liga",
            () -> new Item(new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> ELMO_ANCESTRAL = item("elmo_ancestral",
            () -> new ArmorItem(MATERIAL, ArmorItem.Type.HELMET, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> PEITORAL_ANCESTRAL = item("peitoral_ancestral",
            () -> new ArmorItem(MATERIAL, ArmorItem.Type.CHESTPLATE, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> CALCAS_ANCESTRAL = item("calcas_ancestral",
            () -> new ArmorItem(MATERIAL, ArmorItem.Type.LEGGINGS, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> BOTAS_ANCESTRAL = item("botas_ancestral",
            () -> new ArmorItem(MATERIAL, ArmorItem.Type.BOOTS, new Item.Properties().fireResistant()));
    public static final RegistryObject<EntityType<Chefe>> COLOSSO = ENTIDADES.register("colosso",
            () -> EntityType.Builder.<Chefe>of((t, l) -> new Chefe(t, l, Chefe.Tipo.COLOSSO), MobCategory.MONSTER)
                    .sized(1.6F, 3.6F).fireImmune().clientTrackingRange(10).build("reliquias:colosso"));
    public static final RegistryObject<Item> SELO_COLOSSO = item("selo_colosso",
            () -> new SeloItem(COLOSSO, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<EntityType<Chefe>> RAINHA = ENTIDADES.register("rainha",
            () -> EntityType.Builder.<Chefe>of((t, l) -> new Chefe(t, l, Chefe.Tipo.RAINHA), MobCategory.MONSTER)
                    .sized(1.1F, 3.2F).fireImmune().clientTrackingRange(10).build("reliquias:rainha"));
    public static final RegistryObject<Item> SELO_RAINHA = item("selo_rainha",
            () -> new SeloItem(RAINHA, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<EntityType<Chefe>> REI = ENTIDADES.register("rei",
            () -> EntityType.Builder.<Chefe>of((t, l) -> new Chefe(t, l, Chefe.Tipo.REI), MobCategory.MONSTER)
                    .sized(1.5F, 4.0F).fireImmune().clientTrackingRange(10).build("reliquias:rei"));
    public static final RegistryObject<Item> SELO_REI = item("selo_rei",
            () -> new SeloItem(REI, new Item.Properties().stacksTo(1)));

    static {
        FEATURES.register("arena", Arena::new);
        ABAS.register("reliquias", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.reliquias"))
                .icon(() -> new ItemStack(ESPADA.get()))
                .displayItems((parametros, saida) -> {
                    TODOS.forEach(i -> saida.accept(i.get()));
                    EXCLUSIVAS.forEach(i -> saida.accept(i.get()));
                }).build());
    }

    private static RegistryObject<Item> item(String nome, Supplier<Item> fabrica) {
        RegistryObject<Item> r = ITENS.register(nome, fabrica);
        TODOS.add(r);
        return r;
    }

    private static RegistryObject<ArmaItem> arma(String nome, int bonus, float velocidade, Poder poder,
                                                String apelido, String lore) {
        RegistryObject<ArmaItem> r = ITENS.register(nome, () -> new ArmaItem(bonus, velocidade, poder,
                apelido, lore, new Item.Properties().fireResistant()));
        if (apelido != null) EXCLUSIVAS.add(r);
        else TODOS.add((RegistryObject) r);
        return r;
    }

    public Reliquias() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITENS.register(bus);
        ENTIDADES.register(bus);
        FEATURES.register(bus);
        ABAS.register(bus);
        bus.addListener(this::atributos);
        MinecraftForge.EVENT_BUS.register(new Jogo());
    }

    private void atributos(EntityAttributeCreationEvent event) {
        event.put(COLOSSO.get(), Chefe.atributos(600, 18, 0.27));
        event.put(RAINHA.get(), Chefe.atributos(800, 20, 0.32));
        event.put(REI.get(), Chefe.atributos(1000, 26, 0.31));
    }
}
