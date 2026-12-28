package com.observador;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Uma estrutura por região de 12x12 chunks, para nunca amontoar. */
public class Sitios extends Feature<NoneFeatureConfiguration> {
    public static final int REGIAO = 12;

    public record Sitio(ChunkPos chunk, Estrutura.Tipo tipo) {}

    public Sitios() {
        super(NoneFeatureConfiguration.CODEC);
    }

    public static Sitio sitio(long semente, int rx, int rz) {
        Random r = new Random(semente ^ (rx * 341873128712L + rz * 132897987541L));
        r.nextLong();
        ChunkPos c = new ChunkPos(rx * REGIAO + 2 + r.nextInt(8), rz * REGIAO + 2 + r.nextInt(8));
        int n = r.nextInt(9);
        Estrutura.Tipo tipo = n == 0 ? Estrutura.Tipo.HOSPITAL
                : n == 1 ? Estrutura.Tipo.VILA
                : n <= 3 ? Estrutura.Tipo.CAPELA
                : n <= 5 ? Estrutura.Tipo.MINA
                : Estrutura.Tipo.CABANA;
        return new Sitio(c, tipo);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        ChunkPos c = new ChunkPos(ctx.origin());
        Sitio s = sitio(ctx.level().getSeed(), Math.floorDiv(c.x, REGIAO), Math.floorDiv(c.z, REGIAO));
        if (!s.chunk().equals(c)) return false;
        BlockPos canto = new BlockPos(c.getMinBlockX(), 0, c.getMinBlockZ());
        return Estrutura.construir(ctx.level(), canto, s.tipo(), ctx.random());
    }
}
