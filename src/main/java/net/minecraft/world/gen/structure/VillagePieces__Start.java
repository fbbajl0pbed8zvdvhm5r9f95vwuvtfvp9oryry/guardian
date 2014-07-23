package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;

public class VillagePieces__Start extends VillagePieces__Well {
    public BiomeSource biomeSource;
    public boolean isDesertVillage;
    public int size;
    public VillagePieces__VillagePieceWeight previous;
    public List weights;
    public List buildingPieces = Lists.newArrayList();
    public List roadPieces = Lists.newArrayList();

    public VillagePieces__Start() {
    }

    public VillagePieces__Start(BiomeSource var1, int var2, Random var3, int var4, int var5, List var6, int var7) {
        super(null, 0, var3, var4, var5);
        this.biomeSource = var1;
        this.weights = var6;
        this.size = var7;
        Biome var8 = var1.getBiome(new BlockPos(var4, 0, var5), Biome.DEFAULT);
        this.isDesertVillage = var8 == Biome.DESERT || var8 == Biome.DESERT_HILLS;
        this.setDesert(this.isDesertVillage);
    }

    public BiomeSource getBiomeSource() {
        return this.biomeSource;
    }
}

