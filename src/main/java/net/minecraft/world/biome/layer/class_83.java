package net.minecraft.world.biome.layer;

import net.minecraft.util.collection.IntArrayCache;

public class class_83 extends Layer {
    public class_83(long var1, Layer var3) {
        super(var1);
        super.field_172 = var3;
    }

    @Override
    public int[] method_143(int var1, int var2, int var3, int var4) {
        var1 -= 2;
        var2 -= 2;
        byte var5 = 2;
        int var6 = 1 << var5;
        int var7 = var1 >> var5;
        int var8 = var2 >> var5;
        int var9 = (var3 >> var5) + 3;
        int var10 = (var4 >> var5) + 3;
        int[] var11 = this.field_172.method_143(var7, var8, var9, var10);
        int var12 = var9 << var5;
        int var13 = var10 << var5;
        int[] var14 = IntArrayCache.get(var12 * var13);

        for (int var15 = 0; var15 < var10 - 1; var15++) {
            int var16 = var11[0 + (var15 + 0) * var9];
            int var17 = var11[0 + (var15 + 1) * var9];

            for (int var18 = 0; var18 < var9 - 1; var18++) {
                double var19 = var6 * 0.9;
                this.method_145(var18 + var7 << var5, var15 + var8 << var5);
                double var21 = (this.nextInt(1024) / 1024.0 - 0.5) * var19;
                double var23 = (this.nextInt(1024) / 1024.0 - 0.5) * var19;
                this.method_145(var18 + var7 + 1 << var5, var15 + var8 << var5);
                double var25 = (this.nextInt(1024) / 1024.0 - 0.5) * var19 + var6;
                double var27 = (this.nextInt(1024) / 1024.0 - 0.5) * var19;
                this.method_145(var18 + var7 << var5, var15 + var8 + 1 << var5);
                double var29 = (this.nextInt(1024) / 1024.0 - 0.5) * var19;
                double var31 = (this.nextInt(1024) / 1024.0 - 0.5) * var19 + var6;
                this.method_145(var18 + var7 + 1 << var5, var15 + var8 + 1 << var5);
                double var33 = (this.nextInt(1024) / 1024.0 - 0.5) * var19 + var6;
                double var35 = (this.nextInt(1024) / 1024.0 - 0.5) * var19 + var6;
                int var37 = var11[var18 + 1 + (var15 + 0) * var9];
                int var38 = var11[var18 + 1 + (var15 + 1) * var9];

                for (int var39 = 0; var39 < var6; var39++) {
                    int var40 = ((var15 << var5) + var39) * var12 + (var18 << var5);

                    for (int var41 = 0; var41 < var6; var41++) {
                        double var42 = (var39 - var23) * (var39 - var23) + (var41 - var21) * (var41 - var21);
                        double var44 = (var39 - var27) * (var39 - var27) + (var41 - var25) * (var41 - var25);
                        double var46 = (var39 - var31) * (var39 - var31) + (var41 - var29) * (var41 - var29);
                        double var48 = (var39 - var35) * (var39 - var35) + (var41 - var33) * (var41 - var33);
                        if (var42 < var44 && var42 < var46 && var42 < var48) {
                            var14[var40++] = var16;
                        } else if (var44 < var42 && var44 < var46 && var44 < var48) {
                            var14[var40++] = var37;
                        } else if (var46 < var42 && var46 < var44 && var46 < var48) {
                            var14[var40++] = var17;
                        } else {
                            var14[var40++] = var38;
                        }
                    }
                }

                var16 = var37;
                var17 = var38;
            }
        }

        int[] var52 = IntArrayCache.get(var3 * var4);

        for (int var53 = 0; var53 < var4; var53++) {
            System.arraycopy(var14, (var53 + (var2 & var6 - 1)) * (var9 << var5) + (var1 & var6 - 1), var52, var53 * var3, var3);
        }

        return var52;
    }
}

