package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class TempleStructure__Start extends StructureStart {
    public TempleStructure__Start() {
    }

    public TempleStructure__Start(World var1, Random var2, int var3, int var4) {
        super(var3, var4);
        Biome var5 = var1.getBiome(new BlockPos(var3 * 16 + 8, 0, var4 * 16 + 8));
        if (var5 == Biome.JUNGLE || var5 == Biome.JUNGLE_HILLS) {
            TemplePieces__JungleTemple var8 = new TemplePieces__JungleTemple(var2, var3 * 16, var4 * 16);
            this.pieces.add(var8);
        } else if (var5 == Biome.SWAMPLAND) {
            TemplePieces__WitchHut var6 = new TemplePieces__WitchHut(var2, var3 * 16, var4 * 16);
            this.pieces.add(var6);
        } else if (var5 == Biome.DESERT || var5 == Biome.DESERT_HILLS) {
            TemplePieces__DesertPyramid var7 = new TemplePieces__DesertPyramid(var2, var3 * 16, var4 * 16);
            this.pieces.add(var7);
        }

        this.findBounds();
    }
}

