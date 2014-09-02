package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.class_4693;
import net.minecraft.class_4694;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;

public class StrongholdPieces {
    private static final class_20[] field_22 = new class_20[]{
        new class_20(class_29.class, 40, 0),
        new class_20(class_22.class, 5, 5),
        new class_20(class_18.class, 20, 0),
        new class_20(class_23.class, 20, 0),
        new class_20(class_24.class, 10, 6),
        new class_20(class_30.class, 5, 5),
        new class_20(class_26.class, 5, 5),
        new class_20(class_17.class, 5, 4),
        new class_20(class_15.class, 5, 4),
        new class_4693(class_19.class, 10, 2),
        new class_4694(class_21.class, 20, 1)
    };
    private static List POSSIBLE_PIECES;
    private static Class ACTIVE_PIECE_TYPE;
    static int TOTAL_WEIGHT;
    private static final class_25 field_25 = new class_25(null);

    public static void registerPieces() {
        StructurePieceManager.registerPiece(class_15.class, "SHCC");
        StructurePieceManager.registerPiece(class_16.class, "SHFC");
        StructurePieceManager.registerPiece(class_17.class, "SH5C");
        StructurePieceManager.registerPiece(class_18.class, "SHLT");
        StructurePieceManager.registerPiece(class_19.class, "SHLi");
        StructurePieceManager.registerPiece(class_21.class, "SHPR");
        StructurePieceManager.registerPiece(class_22.class, "SHPH");
        StructurePieceManager.registerPiece(class_23.class, "SHRT");
        StructurePieceManager.registerPiece(class_24.class, "SHRC");
        StructurePieceManager.registerPiece(class_26.class, "SHSD");
        StructurePieceManager.registerPiece(class_27.class, "SHStart");
        StructurePieceManager.registerPiece(class_29.class, "SHS");
        StructurePieceManager.registerPiece(class_30.class, "SHSSD");
    }

    public static void init() {
        POSSIBLE_PIECES = Lists.newArrayList();

        for (class_20 var3 : field_22) {
            var3.field_42 = 0;
            POSSIBLE_PIECES.add(var3);
        }

        ACTIVE_PIECE_TYPE = null;
    }

    private static boolean checkRemainingPieces() {
        boolean var0 = false;
        TOTAL_WEIGHT = 0;

        for (class_20 var2 : POSSIBLE_PIECES) {
            if (var2.field_43 > 0 && var2.field_42 < var2.field_43) {
                var0 = true;
            }

            TOTAL_WEIGHT = TOTAL_WEIGHT + var2.field_41;
        }

        return var0;
    }

    private static class_31 method_20(Class var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        class_31 var8 = null;
        if (var0 == class_29.class) {
            var8 = class_29.method_37(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == class_22.class) {
            var8 = class_22.method_33(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == class_18.class) {
            var8 = class_18.method_28(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == class_23.class) {
            var8 = class_23.method_28(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == class_24.class) {
            var8 = class_24.method_34(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == class_30.class) {
            var8 = class_30.method_38(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == class_26.class) {
            var8 = class_26.method_35(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == class_17.class) {
            var8 = class_17.method_27(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == class_15.class) {
            var8 = class_15.method_25(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == class_19.class) {
            var8 = class_19.method_29(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == class_21.class) {
            var8 = class_21.method_32(var1, var2, var3, var4, var5, var6, var7);
        }

        return var8;
    }

    private static class_31 method_22(class_27 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        if (!checkRemainingPieces()) {
            return null;
        }

        if (ACTIVE_PIECE_TYPE != null) {
            class_31 var8 = method_20(ACTIVE_PIECE_TYPE, var1, var2, var3, var4, var5, var6, var7);
            ACTIVE_PIECE_TYPE = null;
            if (var8 != null) {
                return var8;
            }
        }

        int var13 = 0;

        while (var13 < 5) {
            var13++;
            int var9 = var2.nextInt(TOTAL_WEIGHT);

            for (class_20 var11 : POSSIBLE_PIECES) {
                var9 -= var11.field_41;
                if (var9 < 0) {
                    if (!var11.method_31(var7) || var11 == var0.field_51) {
                        break;
                    }

                    class_31 var12 = method_20(var11.field_40, var1, var2, var3, var4, var5, var6, var7);
                    if (var12 != null) {
                        var11.field_42++;
                        var0.field_51 = var11;
                        if (!var11.method_30()) {
                            POSSIBLE_PIECES.remove(var11);
                        }

                        return var12;
                    }
                }
            }
        }

        BlockBox var14 = class_16.method_26(var1, var2, var3, var4, var5, var6);
        return var14 != null && var14.minY > 1 ? new class_16(var7, var2, var14, var6) : null;
    }

    private static StructurePiece method_24(class_27 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        if (var7 > 50) {
            return null;
        }

        if (Math.abs(var3 - var0.getBoundingBox().minX) <= 112 && Math.abs(var5 - var0.getBoundingBox().minZ) <= 112) {
            class_31 var8 = method_22(var0, var1, var2, var3, var4, var5, var6, var7 + 1);
            if (var8 != null) {
                var1.add(var8);
                var0.field_6235.add(var8);
            }

            return var8;
        } else {
            return null;
        }
    }
}

