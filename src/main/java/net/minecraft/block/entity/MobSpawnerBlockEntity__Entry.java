package net.minecraft.block.entity;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WeightedPicker__Entry;

class MobSpawnerBlockEntity__Entry extends WeightedPicker__Entry {
    public final NbtCompound properties;
    public final String type;

    public MobSpawnerBlockEntity__Entry(MobSpawnerBlockEntity var1, NbtCompound var2) {
        super(var2.getInt("Weight"));
        this.behavior = var1;
        NbtCompound var3 = var2.getCompound("Properties");
        String var4 = var2.getString("Type");
        if (var4.equals("Minecart")) {
            if (var3 != null) {
                switch (var3.getInt("Type")) {
                    case 0:
                        var4 = "MinecartRideable";
                        break;
                    case 1:
                        var4 = "MinecartChest";
                        break;
                    case 2:
                        var4 = "MinecartFurnace";
                }
            } else {
                var4 = "MinecartRideable";
            }
        }

        this.properties = var3;
        this.type = var4;
    }

    public MobSpawnerBlockEntity__Entry(MobSpawnerBlockEntity var1, NbtCompound var2, String var3) {
        super(1);
        this.behavior = var1;
        if (var3.equals("Minecart")) {
            if (var2 != null) {
                switch (var2.getInt("Type")) {
                    case 0:
                        var3 = "MinecartRideable";
                        break;
                    case 1:
                        var3 = "MinecartChest";
                        break;
                    case 2:
                        var3 = "MinecartFurnace";
                }
            } else {
                var3 = "MinecartRideable";
            }
        }

        this.properties = var2;
        this.type = var3;
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        var1.putCompound("Properties", this.properties);
        var1.putString("Type", this.type);
        var1.putInt("Weight", this.weight);
        return var1;
    }
}

