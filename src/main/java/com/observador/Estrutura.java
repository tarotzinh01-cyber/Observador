package com.observador;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class Estrutura extends Feature<NoneFeatureConfiguration> {
    private final boolean capela;

    public Estrutura(boolean capela) {
        super(NoneFeatureConfiguration.CODEC);
        this.capela = capela;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        BlockPos base = ctx.origin().below();
        if (!level.getBlockState(base).getFluidState().isEmpty()) return false;

        BlockState parede = (capela ? Blocks.MOSSY_STONE_BRICKS : Blocks.SPRUCE_PLANKS).defaultBlockState();
        BlockState canto = (capela ? Blocks.CRACKED_STONE_BRICKS : Blocks.SPRUCE_LOG).defaultBlockState();
        int altura = capela ? 6 : 4;

        for (int x = 0; x < 7; x++) {
            for (int z = 0; z < 7; z++) {
                // alicerce
                for (int y = -2; y <= 0; y++) {
                    level.setBlock(base.offset(x, y, z), Blocks.COBBLESTONE.defaultBlockState(), 2);
                }
                boolean borda = x == 0 || x == 6 || z == 0 || z == 6;
                boolean quina = (x == 0 || x == 6) && (z == 0 || z == 6);
                for (int y = 1; y <= altura; y++) {
                    BlockState estado = Blocks.AIR.defaultBlockState();
                    boolean porta = z == 0 && x == 3 && y <= 2;
                    if (quina) estado = canto;
                    else if (borda && !porta && ctx.random().nextFloat() > 0.08F) estado = parede;
                    level.setBlock(base.offset(x, y, z), estado, 2);
                }
                if (ctx.random().nextFloat() > 0.2F) {
                    level.setBlock(base.offset(x, altura + 1, z), parede, 2);
                }
            }
        }
        level.setBlock(base.offset(1, 1, 5), Blocks.COBWEB.defaultBlockState(), 2);

        BlockPos bau = base.offset(3, 1, 5);
        level.setBlock(bau, Blocks.CHEST.defaultBlockState(), 2);
        if (level.getBlockEntity(bau) instanceof ChestBlockEntity chest) {
            chest.setItem(11, capela ? Historia.confissao() : Historia.diario());
            chest.setItem(15, new ItemStack(Observador.REMEDIO.get(), 2));
        }
        return true;
    }
}
