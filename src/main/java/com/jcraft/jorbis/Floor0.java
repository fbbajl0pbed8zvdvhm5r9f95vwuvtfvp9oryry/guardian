package com.jcraft.jorbis;

import com.jcraft.jogg.Buffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Floor0 extends FuncFloor {
    float[] lsp = null;

    @Override
    void pack(Object var1, Buffer var2) {
        Floor0$class_676 var3 = (Floor0$class_676)var1;
        var2.write(var3.order, 8);
        var2.write(var3.rate, 16);
        var2.write(var3.barkmap, 16);
        var2.write(var3.ampbits, 6);
        var2.write(var3.ampdB, 8);
        var2.write(var3.numbooks - 1, 4);

        for (int var4 = 0; var4 < var3.numbooks; var4++) {
            var2.write(var3.books[var4], 8);
        }
    }

    @Override
    Object unpack(Info var1, Buffer var2) {
        Floor0$class_676 var3 = new Floor0$class_676(this);
        var3.order = var2.read(8);
        var3.rate = var2.read(16);
        var3.barkmap = var2.read(16);
        var3.ampbits = var2.read(6);
        var3.ampdB = var2.read(8);
        var3.numbooks = var2.read(4) + 1;
        if (var3.order >= 1 && var3.rate >= 1 && var3.barkmap >= 1 && var3.numbooks >= 1) {
            for (int var4 = 0; var4 < var3.numbooks; var4++) {
                var3.books[var4] = var2.read(8);
                if (var3.books[var4] < 0 || var3.books[var4] >= var1.books) {
                    return null;
                }
            }

            return var3;
        } else {
            return null;
        }
    }

    @Override
    Object look(DspState var1, InfoMode var2, Object var3) {
        Info var5 = var1.field_2501;
        Floor0$class_676 var6 = (Floor0$class_676)var3;
        Floor0$class_677 var7 = new Floor0$class_677(this);
        var7.field_2503 = var6.order;
        var7.field_2504 = var5.blocksizes[var2.blockflag] / 2;
        var7.field_2502 = var6.barkmap;
        var7.field_2505 = var6;
        var7.lpclook.init(var7.field_2502, var7.field_2503);
        float var4 = var7.field_2502 / toBARK((float)(var6.rate / 2.0));
        var7.linearmap = new int[var7.field_2504];

        for (int var8 = 0; var8 < var7.field_2504; var8++) {
            int var9 = (int)Math.floor(toBARK((float)(var6.rate / 2.0 / var7.field_2504 * var8)) * var4);
            if (var9 >= var7.field_2502) {
                var9 = var7.field_2502;
            }

            var7.linearmap[var8] = var9;
        }

        return var7;
    }

    static float toBARK(float var0) {
        return (float)(13.1 * Math.atan(7.4E-4 * var0) + 2.24 * Math.atan(var0 * var0 * 1.85E-8) + 1.0E-4 * var0);
    }

    Object state(Object var1) {
        Floor0$class_675 var2 = new Floor0$class_675(this);
        Floor0$class_676 var3 = (Floor0$class_676)var1;
        var2.codewords = new int[var3.order];
        var2.curve = new float[var3.barkmap];
        var2.frameno = -1L;
        return var2;
    }

    @Override
    void free_info(Object var1) {
    }

    @Override
    void free_look(Object var1) {
    }

    @Override
    void free_state(Object var1) {
    }

    @Override
    int forward(Block var1, Object var2, float[] var3, float[] var4, Object var5) {
        return 0;
    }

    int inverse(Block var1, Object var2, float[] var3) {
        Floor0$class_677 var4 = (Floor0$class_677)var2;
        Floor0$class_676 var5 = var4.field_2505;
        int var6 = var1.opb.read(var5.ampbits);
        if (var6 > 0) {
            int var7 = (1 << var5.ampbits) - 1;
            float var8 = (float)var6 / var7 * var5.ampdB;
            int var9 = var1.opb.read(Util.ilog(var5.numbooks));
            if (var9 != -1 && var9 < var5.numbooks) {
                synchronized (this) {
                    if (this.lsp != null && this.lsp.length >= var4.field_2503) {
                        for (int var11 = 0; var11 < var4.field_2503; var11++) {
                            this.lsp[var11] = 0.0F;
                        }
                    } else {
                        this.lsp = new float[var4.field_2503];
                    }

                    CodeBook var17 = var1.field_2494.fullbooks[var5.books[var9]];
                    float var12 = 0.0F;

                    for (int var13 = 0; var13 < var4.field_2503; var13++) {
                        var3[var13] = 0.0F;
                    }

                    for (int var18 = 0; var18 < var4.field_2503; var18 += var17.dim) {
                        if (var17.decodevs(this.lsp, var18, var1.opb, 1, -1) == -1) {
                            for (int var14 = 0; var14 < var4.field_2504; var14++) {
                                var3[var14] = 0.0F;
                            }

                            return 0;
                        }
                    }

                    for (int var19 = 0; var19 < var4.field_2503; var12 = this.lsp[var19 - 1]) {
                        for (int var20 = 0; var20 < var17.dim; var19++) {
                            this.lsp[var19] = this.lsp[var19] + var12;
                            var20++;
                        }
                    }

                    Lsp.lsp_to_curve(var3, var4.linearmap, var4.field_2504, var4.field_2502, this.lsp, var4.field_2503, var8, var5.ampdB);
                    return 1;
                }
            }
        }

        return 0;
    }

    @Override
    Object inverse1(Block var1, Object var2, Object var3) {
        Floor0$class_677 var4 = (Floor0$class_677)var2;
        Floor0$class_676 var5 = var4.field_2505;
        float[] var6 = null;
        if (var3 instanceof float[]) {
            var6 = (float[])var3;
        }

        int var7 = var1.opb.read(var5.ampbits);
        if (var7 > 0) {
            int var8 = (1 << var5.ampbits) - 1;
            float var9 = (float)var7 / var8 * var5.ampdB;
            int var10 = var1.opb.read(Util.ilog(var5.numbooks));
            if (var10 != -1 && var10 < var5.numbooks) {
                CodeBook var11 = var1.field_2494.fullbooks[var5.books[var10]];
                float var12 = 0.0F;
                if (var6 != null && var6.length >= var4.field_2503 + 1) {
                    for (int var13 = 0; var13 < var6.length; var13++) {
                        var6[var13] = 0.0F;
                    }
                } else {
                    var6 = new float[var4.field_2503 + 1];
                }

                for (int var15 = 0; var15 < var4.field_2503; var15 += var11.dim) {
                    if (var11.decodev_set(var6, var15, var1.opb, var11.dim) == -1) {
                        return null;
                    }
                }

                for (int var16 = 0; var16 < var4.field_2503; var12 = var6[var16 - 1]) {
                    for (int var14 = 0; var14 < var11.dim; var16++) {
                        var6[var16] += var12;
                        var14++;
                    }
                }

                var6[var4.field_2503] = var9;
                return var6;
            }
        }

        return null;
    }

    @Override
    int inverse2(Block var1, Object var2, Object var3, float[] var4) {
        Floor0$class_677 var5 = (Floor0$class_677)var2;
        Floor0$class_676 var6 = var5.field_2505;
        if (var3 != null) {
            float[] var9 = (float[])var3;
            float var8 = var9[var5.field_2503];
            Lsp.lsp_to_curve(var4, var5.linearmap, var5.field_2504, var5.field_2502, var9, var5.field_2503, var8, var6.ampdB);
            return 1;
        }

        for (int var7 = 0; var7 < var5.field_2504; var7++) {
            var4[var7] = 0.0F;
        }

        return 0;
    }

    static float fromdB(float var0) {
        return (float)Math.exp(var0 * 0.11512925);
    }

    static void lsp_to_lpc(float[] var0, float[] var1, int var2) {
        int var5 = var2 / 2;
        float[] var6 = new float[var5];
        float[] var7 = new float[var5];
        float[] var9 = new float[var5 + 1];
        float[] var10 = new float[var5 + 1];
        float[] var12 = new float[var5];
        float[] var13 = new float[var5];

        for (int var3 = 0; var3 < var5; var3++) {
            var6[var3] = (float)(-2.0 * Math.cos(var0[var3 * 2]));
            var7[var3] = (float)(-2.0 * Math.cos(var0[var3 * 2 + 1]));
        }

        int var4;
        for (var4 = 0; var4 < var5; var4++) {
            var9[var4] = 0.0F;
            var10[var4] = 1.0F;
            var12[var4] = 0.0F;
            var13[var4] = 1.0F;
        }

        var10[var4] = 1.0F;
        var9[var4] = 1.0F;

        for (int var15 = 1; var15 < var2 + 1; var15++) {
            float var11 = 0.0F;
            float var8 = 0.0F;

            for (var4 = 0; var4 < var5; var4++) {
                float var14 = var6[var4] * var10[var4] + var9[var4];
                var9[var4] = var10[var4];
                var10[var4] = var8;
                var8 += var14;
                var14 = var7[var4] * var13[var4] + var12[var4];
                var12[var4] = var13[var4];
                var13[var4] = var11;
                var11 += var14;
            }

            var1[var15 - 1] = (var8 + var10[var4] + var11 - var9[var4]) / 2.0F;
            var10[var4] = var8;
            var9[var4] = var11;
        }
    }

    static void lpc_to_curve(float[] var0, float[] var1, float var2, Floor0$class_677 var3, String var4, int var5) {
        float[] var6 = new float[Math.max(var3.field_2502 * 2, var3.field_2503 * 2 + 2)];
        if (var2 == 0.0F) {
            for (int var8 = 0; var8 < var3.field_2504; var8++) {
                var0[var8] = 0.0F;
            }
        } else {
            var3.lpclook.lpc_to_curve(var6, var1, var2);

            for (int var7 = 0; var7 < var3.field_2504; var7++) {
                var0[var7] = var6[var3.linearmap[var7]];
            }
        }
    }
}

