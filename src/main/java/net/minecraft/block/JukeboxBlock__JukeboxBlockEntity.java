package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;

public class JukeboxBlock__JukeboxBlockEntity extends BlockEntity {
    public int record;

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.record = var1.getInt("Record");
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        if (this.record > 0) {
            var1.putInt("Record", this.record);
        }
    }
}

