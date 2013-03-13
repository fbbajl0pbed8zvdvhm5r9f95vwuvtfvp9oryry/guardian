package net.minecraft.block.entity;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.collection.Weight;

public class SpawnerBlockEntityBehaviorEntry extends Weight {
    public final NbtCompound field_6224;
    public final String field_6225;

    public SpawnerBlockEntityBehaviorEntry(SpawnerBlockEntityBehavior var1, NbtCompound var2) {
        super(var2.getInt("Weight"));
        this.field_6226 = var1;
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

        this.field_6224 = var3;
        this.field_6225 = var4;
    }

    public SpawnerBlockEntityBehaviorEntry(SpawnerBlockEntityBehavior var1, NbtCompound var2, String var3) {
        super(1);
        this.field_6226 = var1;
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

        this.field_6224 = var2;
        this.field_6225 = var3;
    }

    public NbtCompound toCompoundTag() {
        NbtCompound var1 = new NbtCompound();
        var1.put("Properties", this.field_6224);
        var1.putString("Type", this.field_6225);
        var1.putInt("Weight", this.weight);
        return var1;
    }
}

