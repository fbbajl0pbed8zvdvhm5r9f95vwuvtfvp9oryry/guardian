package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class TempleStructure__Start extends StructureStart {
    public TempleStructure__Start(World var1, Random var2, int var3, int var4) {
        if (var1.getBiome(var3 * 16 + 8, var4 * 16 + 8) == Biome.JUNGLE) {
            TemplePieces__JungleTemple var5 = new TemplePieces__JungleTemple(var2, var3 * 16, var4 * 16);
            this.pieces.add(var5);
        } else {
            TemplePieces__DesertPyramid var6 = new TemplePieces__DesertPyramid(var2, var3 * 16, var4 * 16);
            this.pieces.add(var6);
        }

        this.findBounds();
    }
}

