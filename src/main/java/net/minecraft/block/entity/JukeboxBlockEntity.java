package net.minecraft.block.entity;

import net.minecraft.nbt.NbtCompound;

public class JukeboxBlockEntity extends BlockEntity {
    public int field_5001;

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.field_5001 = var1.getInt("Record");
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        if (this.field_5001 > 0) {
            var1.putInt("Record", this.field_5001);
        }
    }
}

