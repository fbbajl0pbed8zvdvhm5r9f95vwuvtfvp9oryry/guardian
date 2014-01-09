package net.minecraft.block.spawner;

import net.minecraft.entity.vehicle.MinecartEntity__Type;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WeightedPicker__Entry;

public class MobSpawner__Entry extends WeightedPicker__Entry {
    private final NbtCompound properties;
    private final String type;

    public MobSpawner__Entry(MobSpawner var1, NbtCompound var2) {
        this(var1, var2.getCompound("Properties"), var2.getString("Type"), var2.getInt("Weight"));
    }

    public MobSpawner__Entry(MobSpawner var1, NbtCompound var2, String var3) {
        this(var1, var2, var3, 1);
    }

    private MobSpawner__Entry(MobSpawner var1, NbtCompound var2, String var3, int var4) {
        super(var4);
        this.behavior = var1;
        if (var3.equals("Minecart")) {
            if (var2 != null) {
                var3 = MinecartEntity__Type.byIndex(var2.getInt("Type")).getName();
            } else {
                var3 = "MinecartRideable";
            }
        }

        this.properties = var2;
        this.type = var3;
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        var1.put("Properties", this.properties);
        var1.putString("Type", this.type);
        var1.putInt("Weight", this.weight);
        return var1;
    }
}

