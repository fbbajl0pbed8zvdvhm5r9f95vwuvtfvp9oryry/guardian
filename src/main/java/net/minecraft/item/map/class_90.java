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

    public class_90(MapState var1, PlayerEntity var2) {
        this.mapState = var1;
        this.field_211 = new int[128];
        this.field_212 = new int[128];
        this.field_214 = 0;
        this.field_215 = 0;
        this.playerEntity = var2;

        for (int var3 = 0; var3 < this.field_211.length; var3++) {
            this.field_211[var3] = 0;
            this.field_212[var3] = 127;
        }
    }

    public byte[] method_186(ItemStack var1) {
        if (--this.field_215 < 0) {
            this.field_215 = 4;
            byte[] var2 = new byte[this.mapState.field_208.size() * 3 + 1];
            var2[0] = 1;

            for (int var3 = 0; var3 < this.mapState.field_208.size(); var3++) {
                class_91 var4 = (class_91)this.mapState.field_208.get(var3);
                var2[var3 * 3 + 1] = (byte)(var4.field_217 + (var4.field_220 & 15) * 16);
                var2[var3 * 3 + 2] = var4.field_218;
                var2[var3 * 3 + 3] = var4.field_219;
            }

            boolean var9 = true;
            if (this.field_216 != null && this.field_216.length == var2.length) {
                for (int var11 = 0; var11 < var2.length; var11++) {
                    if (var2[var11] != this.field_216[var11]) {
                        var9 = false;
                        break;
                    }
                }
            } else {
                var9 = false;
            }

            if (!var9) {
                this.field_216 = var2;
                return var2;
            }
        }

        for (int var8 = 0; var8 < 10; var8++) {
            int var10 = this.field_214 * 11 % 128;
            this.field_214++;
            if (this.field_211[var10] >= 0) {
                int var12 = this.field_212[var10] - this.field_211[var10] + 1;
                int var5 = this.field_211[var10];
                byte[] var6 = new byte[var12 + 3];
                var6[0] = 0;
                var6[1] = (byte)var10;
                var6[2] = (byte)var5;

                for (int var7 = 0; var7 < var6.length - 3; var7++) {
                    var6[var7 + 3] = this.mapState.colors[(var7 + var5) * 128 + var10];
                }

                this.field_212[var10] = -1;
                this.field_211[var10] = -1;
                return var6;
            }
        }

        return null;
    }
}

