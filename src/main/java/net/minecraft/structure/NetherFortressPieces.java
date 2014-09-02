package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.util.math.Direction;

public class NetherFortressPieces {
    private static final class_1275[] field_4919 = new class_1275[]{
        new class_1275(class_1264.class, 30, 0, true),
        new class_1275(class_1262.class, 10, 4),
        new class_1275(class_1276.class, 10, 4),
        new class_1275(class_1277.class, 10, 3),
        new class_1275(class_1273.class, 5, 2),
        new class_1275(class_1267.class, 5, 1)
    };
    private static final class_1275[] field_4920 = new class_1275[]{
        new class_1275(class_1270.class, 25, 0, true),
        new class_1275(class_1268.class, 15, 5),
        new class_1275(class_1271.class, 5, 10),
        new class_1275(class_1269.class, 5, 10),
        new class_1275(class_1265.class, 10, 3, true),
        new class_1275(class_1266.class, 7, 2),
        new class_1275(class_1272.class, 5, 2)
    };

    public static void registerPieces() {
        StructurePieceManager.registerPiece(class_1262.class, "NeBCr");
        StructurePieceManager.registerPiece(class_1263.class, "NeBEF");
        StructurePieceManager.registerPiece(class_1264.class, "NeBS");
        StructurePieceManager.registerPiece(class_1265.class, "NeCCS");
        StructurePieceManager.registerPiece(class_1266.class, "NeCTB");
        StructurePieceManager.registerPiece(class_1267.class, "NeCE");
        StructurePieceManager.registerPiece(class_1268.class, "NeSCSC");
        StructurePieceManager.registerPiece(class_1269.class, "NeSCLT");
        StructurePieceManager.registerPiece(class_1270.class, "NeSC");
        StructurePieceManager.registerPiece(class_1271.class, "NeSCRT");
        StructurePieceManager.registerPiece(class_1272.class, "NeCSR");
        StructurePieceManager.registerPiece(class_1273.class, "NeMT");
        StructurePieceManager.registerPiece(class_1276.class, "NeRC");
        StructurePieceManager.registerPiece(class_1277.class, "NeSR");
        StructurePieceManager.registerPiece(class_1278.class, "NeStart");
    }

    private static class_1274 method_4058(class_1275 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        Class var8 = var0.field_4923;
        class_1274 var9 = null;
        if (var8 == class_1264.class) {
            var9 = class_1264.method_4061(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == class_1262.class) {
            var9 = class_1262.method_4059(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == class_1276.class) {
            var9 = class_1276.method_4080(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == class_1277.class) {
            var9 = class_1277.method_4081(var1, var2, var3, var4, var5, var7, var6);
        } else if (var8 == class_1273.class) {
            var9 = class_1273.method_4070(var1, var2, var3, var4, var5, var7, var6);
        } else if (var8 == class_1267.class) {
            var9 = class_1267.method_4064(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == class_1270.class) {
            var9 = class_1270.method_4067(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == class_1271.class) {
            var9 = class_1271.method_4068(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == class_1269.class) {
            var9 = class_1269.method_4066(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == class_1265.class) {
            var9 = class_1265.method_4062(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == class_1266.class) {
            var9 = class_1266.method_4063(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == class_1268.class) {
            var9 = class_1268.method_4065(var1, var2, var3, var4, var5, var6, var7);
        } else if (var8 == class_1272.class) {
            var9 = class_1272.method_4069(var1, var2, var3, var4, var5, var6, var7);
        }

        return var9;
    }
}

