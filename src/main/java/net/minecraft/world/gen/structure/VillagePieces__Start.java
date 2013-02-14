package net.minecraft.world.gen.structure;

import java.util.ArrayList;
import java.util.Random;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;

public class VillagePieces__Start extends VillagePieces__Well {
    public final BiomeSource biomeSource;
    public final boolean isDesertVillage;
    public final int size;
    public VillagePieces__VillagePieceWeight previous;
    public ArrayList<VillagePieces__VillagePieceWeight> weights;
    public ArrayList<StructurePiece> buildingPieces = new ArrayList<>();
    public ArrayList<StructurePiece> roadPieces = new ArrayList<>();

    public VillagePieces__Start(BiomeSource var1, int var2, Random var3, int var4, int var5, ArrayList<VillagePieces__VillagePieceWeight> var6, int var7) {
        super(null, 0, var3, var4, var5);
        this.biomeSource = var1;
        this.weights = var6;
        this.size = var7;
        Biome var8 = var1.getBiome(var4, var5);
        this.isDesertVillage = var8 == Biome.DESERT || var8 == Biome.DESERT_HILLS;
        this.start = this;
    }

    public BiomeSource getBiomeSource() {
        return this.biomeSource;
    }
}

