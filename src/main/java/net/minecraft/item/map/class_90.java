package net.minecraft.item.map;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class class_90 {
    public final PlayerEntity playerEntity;
    public int[] field_211;
    public int[] field_212;
    private int field_214;
    private int field_215;
    private byte[] field_216;
    public int field_4983;
    private boolean field_4984;

    public class_90(MapState var1, PlayerEntity var2) {
        this.mapState = var1;
        this.field_211 = new int[128];
        this.field_212 = new int[128];
        this.field_214 = 0;
        this.field_215 = 0;
        this.field_4984 = false;
        this.playerEntity = var2;

        for (int var3 = 0; var3 < this.field_211.length; var3++) {
            this.field_211[var3] = 0;
            this.field_212[var3] = 127;
        }
    }

    public byte[] method_186(ItemStack var1) {
        if (!this.field_4984) {
            byte[] var9 = new byte[]{2, this.mapState.scale};
            this.field_4984 = true;
            return var9;
        }

        if (--this.field_215 < 0) {
            this.field_215 = 4;
            byte[] var2 = new byte[this.mapState.icons.size() * 3 + 1];
            var2[0] = 1;
            int var3 = 0;

            for (class_91 var5 : this.mapState.icons.values()) {
                var2[var3 * 3 + 1] = (byte)(var5.field_217 << 4 | var5.field_220 & 15);
                var2[var3 * 3 + 2] = var5.field_218;
                var2[var3 * 3 + 3] = var5.field_219;
                var3++;
            }

            boolean var11 = !var1.isInItemFrame();
            if (this.field_216 != null && this.field_216.length == var2.length) {
                for (int var13 = 0; var13 < var2.length; var13++) {
                    if (var2[var13] != this.field_216[var13]) {
                        var11 = false;
                        break;
                    }
                }
            } else {
                var11 = false;
            }

            if (!var11) {
                this.field_216 = var2;
                return var2;
            }
        }

        for (int var8 = 0; var8 < 1; var8++) {
            int var10 = this.field_214++ * 11 % 128;
            if (this.field_211[var10] >= 0) {
                int var12 = this.field_212[var10] - this.field_211[var10] + 1;
                int var14 = this.field_211[var10];
                byte[] var6 = new byte[var12 + 3];
                var6[0] = 0;
                var6[1] = (byte)var10;
                var6[2] = (byte)var14;

                for (int var7 = 0; var7 < var6.length - 3; var7++) {
                    var6[var7 + 3] = this.mapState.colors[(var7 + var14) * 128 + var10];
                }

                this.field_212[var10] = -1;
                this.field_211[var10] = -1;
                return var6;
            }
        }

        return null;
    }
}

