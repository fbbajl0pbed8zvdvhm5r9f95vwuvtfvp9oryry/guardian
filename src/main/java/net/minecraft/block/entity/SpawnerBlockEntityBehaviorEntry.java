package net.minecraft.block.entity;

import net.minecraft.class_2638;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.collection.Weight;

public class SpawnerBlockEntityBehaviorEntry extends Weight {
    private final NbtCompound field_6224;
    private final String field_6225;

    public SpawnerBlockEntityBehaviorEntry(SpawnerBlockEntityBehavior var1, NbtCompound var2) {
        this(var1, var2.getCompound("Properties"), var2.getString("Type"), var2.getInt("Weight"));
    }

    public SpawnerBlockEntityBehaviorEntry(SpawnerBlockEntityBehavior var1, NbtCompound var2, String var3) {
        this(var1, var2, var3, 1);
    }

    private SpawnerBlockEntityBehaviorEntry(SpawnerBlockEntityBehavior var1, NbtCompound var2, String var3, int var4) {
        super(var4);
        this.field_6226 = var1;
        if (var3.equals("Minecart")) {
            if (var2 != null) {
                var3 = class_2638.method_11173(var2.getInt("Type")).method_11174();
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

