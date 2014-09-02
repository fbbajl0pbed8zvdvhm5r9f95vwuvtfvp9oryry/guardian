package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

public class VillagePieces {
    public static void registerPieces() {
        StructurePieceManager.registerPiece(class_40.class, "ViBH");
        StructurePieceManager.registerPiece(class_41.class, "ViDF");
        StructurePieceManager.registerPiece(class_42.class, "ViF");
        StructurePieceManager.registerPiece(class_43.class, "ViL");
        StructurePieceManager.registerPiece(class_45.class, "ViPH");
        StructurePieceManager.registerPiece(class_46.class, "ViSH");
        StructurePieceManager.registerPiece(class_47.class, "ViSmH");
        StructurePieceManager.registerPiece(class_48.class, "ViST");
        StructurePieceManager.registerPiece(class_49.class, "ViS");
        StructurePieceManager.registerPiece(class_50.class, "ViStart");
        StructurePieceManager.registerPiece(class_51.class, "ViSR");
        StructurePieceManager.registerPiece(class_52.class, "ViTRH");
        StructurePieceManager.registerPiece(class_56.class, "ViW");
    }

    public static List getPieceData(Random var0, int var1) {
        ArrayList var2 = Lists.newArrayList();
        var2.add(new class_44(class_46.class, 4, MathHelper.nextInt(var0, 2 + var1, 4 + var1 * 2)));
        var2.add(new class_44(class_48.class, 20, MathHelper.nextInt(var0, 0 + var1, 1 + var1)));
        var2.add(new class_44(class_40.class, 20, MathHelper.nextInt(var0, 0 + var1, 2 + var1)));
        var2.add(new class_44(class_47.class, 3, MathHelper.nextInt(var0, 2 + var1, 5 + var1 * 3)));
        var2.add(new class_44(class_45.class, 15, MathHelper.nextInt(var0, 0 + var1, 2 + var1)));
        var2.add(new class_44(class_41.class, 3, MathHelper.nextInt(var0, 1 + var1, 4 + var1)));
        var2.add(new class_44(class_42.class, 3, MathHelper.nextInt(var0, 2 + var1, 4 + var1 * 2)));
        var2.add(new class_44(class_49.class, 15, MathHelper.nextInt(var0, 0, 1 + var1)));
        var2.add(new class_44(class_52.class, 8, MathHelper.nextInt(var0, 0 + var1, 3 + var1 * 2)));
        Iterator var3 = var2.iterator();

        while (var3.hasNext()) {
            if (((class_44)var3.next()).field_81 == 0) {
                var3.remove();
            }
        }

        return var2;
    }

    private static int getTotalWeight(List var0) {
        boolean var1 = false;
        int var2 = 0;

        for (class_44 var4 : var0) {
            if (var4.field_81 > 0 && var4.field_80 < var4.field_81) {
                var1 = true;
            }

            var2 += var4.field_79;
        }

        return var1 ? var2 : -1;
    }

    private static class_53 method_86(class_50 var0, class_44 var1, List var2, Random var3, int var4, int var5, int var6, Direction var7, int var8) {
        Class var9 = var1.field_78;
        class_53 var10 = null;
        if (var9 == class_46.class) {
            var10 = class_46.method_101(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == class_48.class) {
            var10 = class_48.method_103(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == class_40.class) {
            var10 = class_40.method_94(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == class_47.class) {
            var10 = class_47.method_102(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == class_45.class) {
            var10 = class_45.method_100(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == class_41.class) {
            var10 = class_41.method_95(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == class_42.class) {
            var10 = class_42.method_96(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == class_49.class) {
            var10 = class_49.method_104(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == class_52.class) {
            var10 = class_52.method_107(var0, var2, var3, var4, var5, var6, var7, var8);
        }

        return var10;
    }

    private static class_53 method_91(class_50 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        int var8 = getTotalWeight(var0.field_6245);
        if (var8 <= 0) {
            return null;
        }

        int var9 = 0;

        while (var9 < 5) {
            var9++;
            int var10 = var2.nextInt(var8);

            for (class_44 var12 : var0.field_6245) {
                var10 -= var12.field_79;
                if (var10 < 0) {
                    if (!var12.method_99(var7) || var12 == var0.field_95 && var0.field_6245.size() > 1) {
                        break;
                    }

                    class_53 var13 = method_86(var0, var12, var1, var2, var3, var4, var5, var6, var7);
                    if (var13 != null) {
                        var12.field_80++;
                        var0.field_95 = var12;
                        if (!var12.method_98()) {
                            var0.field_6245.remove(var12);
                        }

                        return var13;
                    }
                }
            }
        }

        BlockBox var14 = class_43.method_97(var0, var1, var2, var3, var4, var5, var6);
        return var14 != null ? new class_43(var0, var7, var2, var14, var6) : null;
    }

    private static StructurePiece method_92(class_50 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        if (var7 > 50) {
            return null;
        }

        if (Math.abs(var3 - var0.getBoundingBox().minX) <= 112 && Math.abs(var5 - var0.getBoundingBox().minZ) <= 112) {
            class_53 var8 = method_91(var0, var1, var2, var3, var4, var5, var6, var7 + 1);
            if (var8 != null) {
                int var9 = (var8.boundingBox.minX + var8.boundingBox.maxX) / 2;
                int var10 = (var8.boundingBox.minZ + var8.boundingBox.maxZ) / 2;
                int var11 = var8.boundingBox.maxX - var8.boundingBox.minX;
                int var12 = var8.boundingBox.maxZ - var8.boundingBox.minZ;
                int var13 = var11 > var12 ? var11 : var12;
                if (var0.method_105().isValid(var9, var10, var13 / 2 + 4, VillageStructure.BIOMES)) {
                    var1.add(var8);
                    var0.field_6246.add(var8);
                    return var8;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private static StructurePiece method_93(class_50 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        if (var7 > 3 + var0.field_94) {
            return null;
        }

        if (Math.abs(var3 - var0.getBoundingBox().minX) <= 112 && Math.abs(var5 - var0.getBoundingBox().minZ) <= 112) {
            BlockBox var8 = class_51.method_106(var0, var1, var2, var3, var4, var5, var6);
            if (var8 != null && var8.minY > 10) {
                class_51 var9 = new class_51(var0, var7, var2, var8, var6);
                int var10 = (var9.boundingBox.minX + var9.boundingBox.maxX) / 2;
                int var11 = (var9.boundingBox.minZ + var9.boundingBox.maxZ) / 2;
                int var12 = var9.boundingBox.maxX - var9.boundingBox.minX;
                int var13 = var9.boundingBox.maxZ - var9.boundingBox.minZ;
                int var14 = var12 > var13 ? var12 : var13;
                if (var0.method_105().isValid(var10, var11, var14 / 2 + 4, VillageStructure.BIOMES)) {
                    var1.add(var9);
                    var0.field_6247.add(var9);
                    return var9;
                }
            }

            return null;
        } else {
            return null;
        }
    }
}

