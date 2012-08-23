package net.minecraft.world.map;

import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class SavedMapData__Holder {
    public final PlayerEntity player;
    public int[] dirtyMinY;
    public int[] dirtyMaxY;
    private int nextDirtyPixel;
    private int cooldown;
    private byte[] decorations;
    public int step;
    private boolean dirty;

    public SavedMapData__Holder(SavedMapData var1, PlayerEntity var2) {
        this.mapData = var1;
        this.dirtyMinY = new int[128];
        this.dirtyMaxY = new int[128];
        this.nextDirtyPixel = 0;
        this.cooldown = 0;
        this.dirty = false;
        this.player = var2;

        for (int var3 = 0; var3 < this.dirtyMinY.length; var3++) {
            this.dirtyMinY[var3] = 0;
            this.dirtyMaxY[var3] = 127;
        }
    }

    public byte[] getUpdateData(ItemStack var1) {
        if (this.dirty && --this.cooldown < 0) {
            this.cooldown = 4;
            byte[] var2 = new byte[this.mapData.decorations.size() * 3 + 1];
            var2[0] = 1;
            int var3 = 0;

            for (SavedMapData__Decoration var5 : this.mapData.decorations.values()) {
                var2[var3 * 3 + 1] = (byte)(var5.type << 4 | var5.rotation & 15);
                var2[var3 * 3 + 2] = var5.x;
                var2[var3 * 3 + 3] = var5.z;
                var3++;
            }

            boolean var10 = !var1.isInItemFrame();
            if (this.decorations != null && this.decorations.length == var2.length) {
                for (int var12 = 0; var12 < var2.length; var12++) {
                    if (var2[var12] != this.decorations[var12]) {
                        var10 = false;
                        break;
                    }
                }
            } else {
                var10 = false;
            }

            if (!var10) {
                this.decorations = var2;
                return var2;
            }
        }

        for (int var8 = 0; var8 < 1; var8++) {
            int var9 = this.nextDirtyPixel++ * 11 % 128;
            if (this.dirtyMinY[var9] >= 0) {
                int var11 = this.dirtyMaxY[var9] - this.dirtyMinY[var9] + 1;
                int var13 = this.dirtyMinY[var9];
                byte[] var6 = new byte[var11 + 3];
                var6[0] = 0;
                var6[1] = (byte)var9;
                var6[2] = (byte)var13;

                for (int var7 = 0; var7 < var6.length - 3; var7++) {
                    var6[var7 + 3] = this.mapData.colors[(var7 + var13) * 128 + var9];
                }

                this.dirtyMaxY[var9] = -1;
                this.dirtyMinY[var9] = -1;
                return var6;
            }
        }

        this.dirty = true;
        return null;
    }
}

