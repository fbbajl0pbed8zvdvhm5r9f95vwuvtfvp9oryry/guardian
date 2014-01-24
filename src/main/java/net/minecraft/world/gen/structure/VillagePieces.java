package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

public class VillagePieces {
    public static void register() {
        StructureRegistry.registerPiece(VillagePieces__LibrarianHouse.class, "ViBH");
        StructureRegistry.registerPiece(VillagePieces__DoubleFarm.class, "ViDF");
        StructureRegistry.registerPiece(VillagePieces__Farm.class, "ViF");
        StructureRegistry.registerPiece(VillagePieces__LampPost.class, "ViL");
        StructureRegistry.registerPiece(VillagePieces__ButcherHouse.class, "ViPH");
        StructureRegistry.registerPiece(VillagePieces__SmallHouse.class, "ViSH");
        StructureRegistry.registerPiece(VillagePieces__FarmerHouse.class, "ViSmH");
        StructureRegistry.registerPiece(VillagePieces__PriestHouse.class, "ViST");
        StructureRegistry.registerPiece(VillagePieces__BlacksmithHouse.class, "ViS");
        StructureRegistry.registerPiece(VillagePieces__Start.class, "ViStart");
        StructureRegistry.registerPiece(VillagePieces__Road.class, "ViSR");
        StructureRegistry.registerPiece(VillagePieces__LargeHouse.class, "ViTRH");
        StructureRegistry.registerPiece(VillagePieces__Well.class, "ViW");
    }

    public static List getPieceWeights(Random var0, int var1) {
        ArrayList var2 = Lists.newArrayList();
        var2.add(new VillagePieces__VillagePieceWeight(VillagePieces__SmallHouse.class, 4, MathHelper.nextInt(var0, 2 + var1, 4 + var1 * 2)));
        var2.add(new VillagePieces__VillagePieceWeight(VillagePieces__PriestHouse.class, 20, MathHelper.nextInt(var0, 0 + var1, 1 + var1)));
        var2.add(new VillagePieces__VillagePieceWeight(VillagePieces__LibrarianHouse.class, 20, MathHelper.nextInt(var0, 0 + var1, 2 + var1)));
        var2.add(new VillagePieces__VillagePieceWeight(VillagePieces__FarmerHouse.class, 3, MathHelper.nextInt(var0, 2 + var1, 5 + var1 * 3)));
        var2.add(new VillagePieces__VillagePieceWeight(VillagePieces__ButcherHouse.class, 15, MathHelper.nextInt(var0, 0 + var1, 2 + var1)));
        var2.add(new VillagePieces__VillagePieceWeight(VillagePieces__DoubleFarm.class, 3, MathHelper.nextInt(var0, 1 + var1, 4 + var1)));
        var2.add(new VillagePieces__VillagePieceWeight(VillagePieces__Farm.class, 3, MathHelper.nextInt(var0, 2 + var1, 4 + var1 * 2)));
        var2.add(new VillagePieces__VillagePieceWeight(VillagePieces__BlacksmithHouse.class, 15, MathHelper.nextInt(var0, 0, 1 + var1)));
        var2.add(new VillagePieces__VillagePieceWeight(VillagePieces__LargeHouse.class, 8, MathHelper.nextInt(var0, 0 + var1, 3 + var1 * 2)));
        Iterator var3 = var2.iterator();

        while (var3.hasNext()) {
            if (((VillagePieces__VillagePieceWeight)var3.next()).maxAmount == 0) {
                var3.remove();
            }
        }

        return var2;
    }

    private static int updateTotalWeight(List var0) {
        boolean var1 = false;
        int var2 = 0;

        for (VillagePieces__VillagePieceWeight var4 : var0) {
            if (var4.maxAmount > 0 && var4.amountGenerated < var4.maxAmount) {
                var1 = true;
            }

            var2 += var4.weight;
        }

        return var1 ? var2 : -1;
    }

    private static VillagePieces__VillagePiece createBuildingPiece(
        VillagePieces__Start var0, VillagePieces__VillagePieceWeight var1, List var2, Random var3, int var4, int var5, int var6, Direction var7, int var8
    ) {
        Class var9 = var1.type;
        VillagePieces__VillagePiece var10 = null;
        if (var9 == VillagePieces__SmallHouse.class) {
            var10 = VillagePieces__SmallHouse.of(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == VillagePieces__PriestHouse.class) {
            var10 = VillagePieces__PriestHouse.of(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == VillagePieces__LibrarianHouse.class) {
            var10 = VillagePieces__LibrarianHouse.of(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == VillagePieces__FarmerHouse.class) {
            var10 = VillagePieces__FarmerHouse.of(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == VillagePieces__ButcherHouse.class) {
            var10 = VillagePieces__ButcherHouse.of(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == VillagePieces__DoubleFarm.class) {
            var10 = VillagePieces__DoubleFarm.of(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == VillagePieces__Farm.class) {
            var10 = VillagePieces__Farm.create(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == VillagePieces__BlacksmithHouse.class) {
            var10 = VillagePieces__BlacksmithHouse.of(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == VillagePieces__LargeHouse.class) {
            var10 = VillagePieces__LargeHouse.of(var0, var2, var3, var4, var5, var6, var7, var8);
        }

        return var10;
    }

    private static VillagePieces__VillagePiece generateNextBuildingPiece(
        VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7
    ) {
        int var8 = updateTotalWeight(var0.weights);
        if (var8 <= 0) {
            return null;
        }

        int var9 = 0;

        while (var9 < 5) {
            var9++;
            int var10 = var2.nextInt(var8);

            for (VillagePieces__VillagePieceWeight var12 : var0.weights) {
                var10 -= var12.weight;
                if (var10 < 0) {
                    if (!var12.isValid(var7) || var12 == var0.previous && var0.weights.size() > 1) {
                        break;
                    }

                    VillagePieces__VillagePiece var13 = createBuildingPiece(var0, var12, var1, var2, var3, var4, var5, var6, var7);
                    if (var13 != null) {
                        var12.amountGenerated++;
                        var0.previous = var12;
                        if (!var12.isValid()) {
                            var0.weights.remove(var12);
                        }

                        return var13;
                    }
                }
            }
        }

        StructureBox var14 = VillagePieces__LampPost.findSize(var0, var1, var2, var3, var4, var5, var6);
        return var14 != null ? new VillagePieces__LampPost(var0, var7, var2, var14, var6) : null;
    }

    private static StructurePiece generateBuildingPiece(
        VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7
    ) {
        if (var7 > 50) {
            return null;
        }

        if (Math.abs(var3 - var0.getBounds().minX) <= 112 && Math.abs(var5 - var0.getBounds().minZ) <= 112) {
            VillagePieces__VillagePiece var8 = generateNextBuildingPiece(var0, var1, var2, var3, var4, var5, var6, var7 + 1);
            if (var8 != null) {
                int var9 = (var8.bounds.minX + var8.bounds.maxX) / 2;
                int var10 = (var8.bounds.minZ + var8.bounds.maxZ) / 2;
                int var11 = var8.bounds.maxX - var8.bounds.minX;
                int var12 = var8.bounds.maxZ - var8.bounds.minZ;
                int var13 = var11 > var12 ? var11 : var12;
                if (var0.getBiomeSource().isBiomeWithin(var9, var10, var13 / 2 + 4, VillageStructure.VALID_BIOMES)) {
                    var1.add(var8);
                    var0.buildingPieces.add(var8);
                    return var8;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private static StructurePiece generateRoadPiece(VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        if (var7 > 3 + var0.size) {
            return null;
        }

        if (Math.abs(var3 - var0.getBounds().minX) <= 112 && Math.abs(var5 - var0.getBounds().minZ) <= 112) {
            StructureBox var8 = VillagePieces__Road.findSize(var0, var1, var2, var3, var4, var5, var6);
            if (var8 != null && var8.minY > 10) {
                VillagePieces__Road var9 = new VillagePieces__Road(var0, var7, var2, var8, var6);
                int var10 = (var9.bounds.minX + var9.bounds.maxX) / 2;
                int var11 = (var9.bounds.minZ + var9.bounds.maxZ) / 2;
                int var12 = var9.bounds.maxX - var9.bounds.minX;
                int var13 = var9.bounds.maxZ - var9.bounds.minZ;
                int var14 = var12 > var13 ? var12 : var13;
                if (var0.getBiomeSource().isBiomeWithin(var10, var11, var14 / 2 + 4, VillageStructure.VALID_BIOMES)) {
                    var1.add(var9);
                    var0.roadPieces.add(var9);
                    return var9;
                }
            }

            return null;
        } else {
            return null;
        }
    }
}

