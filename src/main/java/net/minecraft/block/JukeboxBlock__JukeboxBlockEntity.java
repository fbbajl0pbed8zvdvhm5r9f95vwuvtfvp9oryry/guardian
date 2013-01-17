package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public class JukeboxBlock__JukeboxBlockEntity extends BlockEntity {
    public ItemStack record;

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        if (var1.contains("RecordItem")) {
            this.record = ItemStack.fromNbt(var1.getCompound("RecordItem"));
        } else if (var1.getInt("Record") > 0) {
            this.record = new ItemStack(var1.getInt("Record"), 1, 0);
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        if (this.record != null) {
            var1.putCompound("RecordItem", this.record.writeNbt(new NbtCompound()));
            var1.putInt("Record", this.record.id);
        }
    }
}

