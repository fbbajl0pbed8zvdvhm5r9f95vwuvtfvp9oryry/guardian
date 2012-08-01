package net.minecraft.world.map;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import net.minecraft.world.saveddata.SavedData;

public class SavedMapData extends SavedData {
    public int centerX;
    public int centerZ;
    public byte dimension;
    public byte scale;
    public byte[] colors = new byte[16384];
    public int ticks;
    public List holders = new ArrayList();
    private Map holdersByPlayer = new HashMap();
    public List decorations = new ArrayList();

    public SavedMapData(String var1) {
        super(var1);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        this.dimension = var1.getByte("dimension");
        this.centerX = var1.getInt("xCenter");
        this.centerZ = var1.getInt("zCenter");
        this.scale = var1.getByte("scale");
        if (this.scale < 0) {
            this.scale = 0;
        }

        if (this.scale > 4) {
            this.scale = 4;
        }

        short var2 = var1.getShort("width");
        short var3 = var1.getShort("height");
        if (var2 == 128 && var3 == 128) {
            this.colors = var1.getByteArray("colors");
        } else {
            byte[] var4 = var1.getByteArray("colors");
            this.colors = new byte[16384];
            int var5 = (128 - var2) / 2;
            int var6 = (128 - var3) / 2;

            for (int var7 = 0; var7 < var3; var7++) {
                int var8 = var7 + var6;
                if (var8 >= 0 || var8 < 128) {
                    for (int var9 = 0; var9 < var2; var9++) {
                        int var10 = var9 + var5;
                        if (var10 >= 0 || var10 < 128) {
                            this.colors[var10 + var8 * 128] = var4[var9 + var7 * var2];
                        }
                    }
                }
            }
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        var1.putByte("dimension", this.dimension);
        var1.putInt("xCenter", this.centerX);
        var1.putInt("zCenter", this.centerZ);
        var1.putByte("scale", this.scale);
        var1.putShort("width", (short)128);
        var1.putShort("height", (short)128);
        var1.putByteArray("colors", this.colors);
    }

    public void tickHolder(PlayerEntity var1, ItemStack var2) {
        if (!this.holdersByPlayer.containsKey(var1)) {
            SavedMapData__Holder var3 = new SavedMapData__Holder(this, var1);
            this.holdersByPlayer.put(var1, var3);
            this.holders.add(var3);
        }

        this.decorations.clear();

        for (int var14 = 0; var14 < this.holders.size(); var14++) {
            SavedMapData__Holder var4 = (SavedMapData__Holder)this.holders.get(var14);
            if (!var4.player.removed && var4.player.inventory.contains(var2)) {
                float var5 = (float)(var4.player.x - this.centerX) / (1 << this.scale);
                float var6 = (float)(var4.player.z - this.centerZ) / (1 << this.scale);
                byte var7 = 64;
                byte var8 = 64;
                if (var5 >= -var7 && var6 >= -var8 && var5 <= var7 && var6 <= var8) {
                    byte var9 = 0;
                    byte var10 = (byte)(var5 * 2.0F + 0.5);
                    byte var11 = (byte)(var6 * 2.0F + 0.5);
                    byte var12 = (byte)(var4.player.yaw * 16.0 / 360.0);
                    if (this.dimension < 0) {
                        int var13 = this.ticks / 10;
                        var12 = (byte)(var13 * var13 * 34187121 + var13 * 121 >> 15 & 15);
                    }

                    if (var4.player.dimension == this.dimension) {
                        this.decorations.add(new SavedMapData__Decoration(this, var9, var10, var11, var12));
                    }
                }
            } else {
                this.holdersByPlayer.remove(var4.player);
                this.holders.remove(var4);
            }
        }
    }

    public byte[] getUpdateData(ItemStack var1, World var2, PlayerEntity var3) {
        SavedMapData__Holder var4 = (SavedMapData__Holder)this.holdersByPlayer.get(var3);
        return var4 == null ? null : var4.getUpdateData(var1);
    }

    public void markDirty(int var1, int var2, int var3) {
        super.markDirty();

        for (int var4 = 0; var4 < this.holders.size(); var4++) {
            SavedMapData__Holder var5 = (SavedMapData__Holder)this.holders.get(var4);
            if (var5.dirtyMinY[var1] < 0 || var5.dirtyMinY[var1] > var2) {
                var5.dirtyMinY[var1] = var2;
            }

            if (var5.dirtyMaxY[var1] < 0 || var5.dirtyMaxY[var1] < var3) {
                var5.dirtyMaxY[var1] = var3;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public void update(byte[] var1) {
        if (var1[0] == 0) {
            int var2 = var1[1] & 255;
            int var3 = var1[2] & 255;

            for (int var4 = 0; var4 < var1.length - 3; var4++) {
                this.colors[(var4 + var3) * 128 + var2] = var1[var4 + 3];
            }

            this.markDirty();
        } else if (var1[0] == 1) {
            this.decorations.clear();

            for (int var7 = 0; var7 < (var1.length - 1) / 3; var7++) {
                byte var8 = (byte)(var1[var7 * 3 + 1] % 16);
                byte var9 = var1[var7 * 3 + 2];
                byte var5 = var1[var7 * 3 + 3];
                byte var6 = (byte)(var1[var7 * 3 + 1] / 16);
                this.decorations.add(new SavedMapData__Decoration(this, var8, var9, var5, var6));
            }
        }
    }
}

