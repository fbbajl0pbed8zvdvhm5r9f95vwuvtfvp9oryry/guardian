package net.minecraft.item.map;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

public class MapState extends PersistentState {
    public int xCenter;
    public int zCenter;
    public byte dimensionId;
    public byte scale;
    public byte[] colors = new byte[16384];
    public List updateTrackers = new ArrayList();
    private Map updateTrackersByPlayer = new HashMap();
    public Map icons = new LinkedHashMap();

    public MapState(String var1) {
        super(var1);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        this.dimensionId = var1.getByte("dimension");
        this.xCenter = var1.getInt("xCenter");
        this.zCenter = var1.getInt("zCenter");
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
    public void toNbt(NbtCompound var1) {
        var1.putByte("dimension", this.dimensionId);
        var1.putInt("xCenter", this.xCenter);
        var1.putInt("zCenter", this.zCenter);
        var1.putByte("scale", this.scale);
        var1.putShort("width", (short)128);
        var1.putShort("height", (short)128);
        var1.putByteArray("colors", this.colors);
    }

    public void update(PlayerEntity var1, ItemStack var2) {
        if (!this.updateTrackersByPlayer.containsKey(var1)) {
            class_90 var3 = new class_90(this, var1);
            this.updateTrackersByPlayer.put(var1, var3);
            this.updateTrackers.add(var3);
        }

        if (!var1.inventory.contains(var2)) {
            this.icons.remove(var1.getTranslationKey());
        }

        for (int var5 = 0; var5 < this.updateTrackers.size(); var5++) {
            class_90 var4 = (class_90)this.updateTrackers.get(var5);
            if (!var4.playerEntity.removed && (var4.playerEntity.inventory.contains(var2) || var2.isInItemFrame())) {
                if (!var2.isInItemFrame() && var4.playerEntity.dimension == this.dimensionId) {
                    this.method_4126(
                        0, var4.playerEntity.world, var4.playerEntity.getTranslationKey(), var4.playerEntity.x, var4.playerEntity.z, var4.playerEntity.yaw
                    );
                }
            } else {
                this.updateTrackersByPlayer.remove(var4.playerEntity);
                this.updateTrackers.remove(var4);
            }
        }

        if (var2.isInItemFrame()) {
            this.method_4126(
                1,
                var1.world,
                "frame-" + var2.getItemFrame().getEntityId(),
                var2.getItemFrame().field_5329,
                var2.getItemFrame().field_5331,
                var2.getItemFrame().field_5328 * 90
            );
        }
    }

    private void method_4126(int var1, World var2, String var3, double var4, double var6, double var8) {
        int var10 = 1 << this.scale;
        float var11 = (float)(var4 - this.xCenter) / var10;
        float var12 = (float)(var6 - this.zCenter) / var10;
        byte var13 = (byte)(var11 * 2.0F + 0.5);
        byte var14 = (byte)(var12 * 2.0F + 0.5);
        byte var16 = 63;
        byte var15;
        if (var11 >= -var16 && var12 >= -var16 && var11 <= var16 && var12 <= var16) {
            var8 += var8 < 0.0 ? -8.0 : 8.0;
            var15 = (byte)(var8 * 16.0 / 360.0);
            if (this.dimensionId < 0) {
                int var17 = (int)(var2.getLevelProperties().getTimeOfDay() / 10L);
                var15 = (byte)(var17 * var17 * 34187121 + var17 * 121 >> 15 & 15);
            }
        } else {
            if (!(Math.abs(var11) < 320.0F) || !(Math.abs(var12) < 320.0F)) {
                this.icons.remove(var3);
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

        this.icons.put(var3, new class_91(this, (byte)var1, var13, var14, var15));
    }

    public byte[] method_184(ItemStack var1, World var2, PlayerEntity var3) {
        class_90 var4 = (class_90)this.updateTrackersByPlayer.get(var3);
        return var4 == null ? null : var4.method_186(var1);
    }

    public void method_182(int var1, int var2, int var3) {
        super.markDirty();

        for (int var4 = 0; var4 < this.updateTrackers.size(); var4++) {
            class_90 var5 = (class_90)this.updateTrackers.get(var4);
            if (var5.field_211[var1] < 0 || var5.field_211[var1] > var2) {
                var5.field_211[var1] = var2;
            }

            if (var5.field_212[var1] < 0 || var5.field_212[var1] < var3) {
                var5.field_212[var1] = var3;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public void method_185(byte[] var1) {
        if (var1[0] == 0) {
            int var2 = var1[1] & 255;
            int var3 = var1[2] & 255;

            for (int var4 = 0; var4 < var1.length - 3; var4++) {
                this.colors[(var4 + var3) * 128 + var2] = var1[var4 + 3];
            }

            this.markDirty();
        } else if (var1[0] == 1) {
            this.icons.clear();

            for (int var7 = 0; var7 < (var1.length - 1) / 3; var7++) {
                byte var8 = (byte)(var1[var7 * 3 + 1] >> 4);
                byte var9 = var1[var7 * 3 + 2];
                byte var5 = var1[var7 * 3 + 3];
                byte var6 = (byte)(var1[var7 * 3 + 1] & 15);
                this.icons.put("icon-" + var7, new class_91(this, var8, var9, var5, var6));
            }
        } else if (var1[0] == 2) {
            this.scale = var1[1];
        }
    }

    public class_90 method_4127(PlayerEntity var1) {
        class_90 var2 = (class_90)this.updateTrackersByPlayer.get(var1);
        if (var2 == null) {
            var2 = new class_90(this, var1);
            this.updateTrackersByPlayer.put(var1, var2);
            this.updateTrackers.add(var2);
        }

        return var2;
    }
}

