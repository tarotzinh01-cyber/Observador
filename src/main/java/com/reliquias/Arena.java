package com.reliquias;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Arenas dos chefes: no máximo uma por região de 24x24 chunks. */
public class Arena extends Feature<NoneFeatureConfiguration> {
    public enum Tipo { PEDRA, GELO, CINZAS }

    public Arena() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        ChunkPos c = new ChunkPos(ctx.origin());
        int rx = Math.floorDiv(c.x, 24);
        int rz = Math.floorDiv(c.z, 24);
        Random r = new Random(ctx.level().getSeed() ^ (rx * 918273645L + rz * 564738291L) ^ 7777L);
        if (c.x != rx * 24 + 4 + r.nextInt(16) || c.z != rz * 24 + 4 + r.nextInt(16)) return false;
        Tipo tipo = Tipo.values()[r.nextInt(3)];
        int x = c.getMinBlockX();
        int z = c.getMinBlockZ();
        int y = ctx.level().getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x + 10, z + 10) - 1;
        construir(ctx.level(), new BlockPos(x, y, z), tipo);
        return true;
    }

    private static void set(WorldGenLevel level, BlockPos p, Block b) {
        level.setBlock(p, b.defaultBlockState(), 2);
    }

    public static void construir(WorldGenLevel level, BlockPos o, Tipo tipo) {
        Block piso = tipo == Tipo.PEDRA ? Blocks.STONE_BRICKS
                : tipo == Tipo.GELO ? Blocks.PACKED_ICE : Blocks.POLISHED_BLACKSTONE_BRICKS;
        Block borda = tipo == Tipo.PEDRA ? Blocks.MOSSY_STONE_BRICKS
                : tipo == Tipo.GELO ? Blocks.BLUE_ICE : Blocks.GILDED_BLACKSTONE;
        Block coluna = tipo == Tipo.PEDRA ? Blocks.CHISELED_STONE_BRICKS
                : tipo == Tipo.GELO ? Blocks.QUARTZ_PILLAR : Blocks.POLISHED_BASALT;
        Block luz = tipo == Tipo.PEDRA ? Blocks.LANTERN
                : tipo == Tipo.GELO ? Blocks.SEA_LANTERN : Blocks.SHROOMLIGHT;
        for (int x = 0; x <= 20; x++) {
            for (int z = 0; z <= 20; z++) {
                double d = Math.hypot(x - 10, z - 10);
                if (d > 10.4) continue;
                for (int y = -5; y < 0; y++) set(level, o.offset(x, y, z), Blocks.COBBLESTONE);
                set(level, o.offset(x, 0, z), d > 8.5 || (int) d == 4 ? borda : piso);
                for (int y = 1; y <= 10; y++) set(level, o.offset(x, y, z), Blocks.AIR);
            }
        }
        // oito colunas
        for (int i = 0; i < 8; i++) {
            int x = 10 + (int) Math.round(Math.cos(i * Math.PI / 4) * 9);
            int z = 10 + (int) Math.round(Math.sin(i * Math.PI / 4) * 9);
            for (int y = 1; y <= (i % 2 == 0 ? 7 : 4); y++) set(level, o.offset(x, y, z), coluna);
            set(level, o.offset(x, i % 2 == 0 ? 8 : 5, z), luz);
        }
        set(level, o.offset(10, 0, 10), Blocks.CRYING_OBSIDIAN);
        BlockPos bau = o.offset(10, 1, 3);
        set(level, bau, Blocks.CHEST);
        if (level.getBlockEntity(bau) instanceof ChestBlockEntity chest) {
            chest.setItem(11, new ItemStack(Items.NETHERITE_SCRAP, 2));
            chest.setItem(13, new ItemStack(Items.ENDER_EYE, 3));
            chest.setItem(15, new ItemStack(Items.GOLDEN_APPLE, 3));
        }
    }
}
