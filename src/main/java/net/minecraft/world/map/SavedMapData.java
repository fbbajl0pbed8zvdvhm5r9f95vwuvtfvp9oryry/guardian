package net.minecraft.world.map;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.saveddata.SavedData;

public class SavedMapData extends SavedData {
    public int centerX;
    public int centerZ;
    public byte dimension;
    public byte scale;
    public byte[] colors = new byte[16384];
    public List holders = Lists.newArrayList();
    private Map holdersByPlayer = Maps.newHashMap();
    public Map decorations = Maps.newLinkedHashMap();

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

        if (!var1.inventory.contains(var2)) {
            this.decorations.remove(var1.getName());
        }

        for (int var6 = 0; var6 < this.holders.size(); var6++) {
            SavedMapData__Holder var4 = (SavedMapData__Holder)this.holders.get(var6);
            if (!var4.player.removed && (var4.player.inventory.contains(var2) || var2.isInItemFrame())) {
                if (!var2.isInItemFrame() && var4.player.dimension == this.dimension) {
                    this.addDecoration(0, var4.player.world, var4.player.getName(), var4.player.x, var4.player.z, var4.player.yaw);
                }
            } else {
                this.holdersByPlayer.remove(var4.player);
                this.holders.remove(var4);
            }
        }

        if (var2.isInItemFrame()) {
            ItemFrameEntity var7 = var2.getItemFrame();
            BlockPos var9 = var7.getBlockPos();
            this.addDecoration(1, var1.world, "frame-" + var7.getNetworkId(), var9.getX(), var9.getZ(), var7.dir.getIdHorizontal() * 90);
        }

        if (var2.hasNbt() && var2.getNbt().contains("Decorations", 9)) {
            NbtList var8 = var2.getNbt().getList("Decorations", 10);

            for (int var10 = 0; var10 < var8.size(); var10++) {
                NbtCompound var5 = var8.getCompound(var10);
                if (!this.decorations.containsKey(var5.getString("id"))) {
                    this.addDecoration(var5.getByte("type"), var1.world, var5.getString("id"), var5.getDouble("x"), var5.getDouble("z"), var5.getDouble("rot"));
                }
            }
        }
    }

    private void addDecoration(int var1, World var2, String var3, double var4, double var6, double var8) {
        int var10 = 1 << this.scale;
        float var11 = (float)(var4 - this.centerX) / var10;
        float var12 = (float)(var6 - this.centerZ) / var10;
        byte var13 = (byte)(var11 * 2.0F + 0.5);
        byte var14 = (byte)(var12 * 2.0F + 0.5);
        byte var16 = 63;
        byte var15;
        if (var11 >= -var16 && var12 >= -var16 && var11 <= var16 && var12 <= var16) {
            var8 += var8 < 0.0 ? -8.0 : 8.0;
            var15 = (byte)(var8 * 16.0 / 360.0);
            if (this.dimension < 0) {
                int var17 = (int)(var2.getData().getTimeOfDay() / 10L);
                var15 = (byte)(var17 * var17 * 34187121 + var17 * 121 >> 15 & 15);
            }
        } else {
            if (!(Math.abs(var11) < 320.0F) || !(Math.abs(var12) < 320.0F)) {
                this.decorations.remove(var3);
                return;
            }

            var1 = 6;
            var15 = 0;
            if (var11 <= -var16) {
                var13 = (byte)(var16 * 2 + 2.5);
            }

            if (var12 <= -var16) {
                var14 = (byte)(var16 * 2 + 2.5);
            }

            if (var11 >= var16) {
                var13 = (byte)(var16 * 2 + 1);
            }

            if (var12 >= var16) {
                var14 = (byte)(var16 * 2 + 1);
            }
        }

        this.decorations.put(var3, new SavedMapData__Decoration(this, (byte)var1, var13, var14, var15));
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
                byte var8 = (byte)(var1[var7 * 3 + 1] >> 4);
                byte var9 = var1[var7 * 3 + 2];
                byte var5 = var1[var7 * 3 + 3];
                byte var6 = (byte)(var1[var7 * 3 + 1] & 15);
                this.decorations.put("icon-" + var7, new SavedMapData__Decoration(this, var8, var9, var5, var6));
            }
        } else if (var1[0] == 2) {
            this.scale = var1[1];
        }
    }

    public SavedMapData__Holder addHolder(PlayerEntity var1) {
        SavedMapData__Holder var2 = (SavedMapData__Holder)this.holdersByPlayer.get(var1);
        if (var2 == null) {
            var2 = new SavedMapData__Holder(this, var1);
            this.holdersByPlayer.put(var1, var2);
            this.holders.add(var2);
        }

        return var2;
    }
}

