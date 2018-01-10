package net.minecraft.block.entity;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntitySlotFix;

public class JukeboxBlockEntity extends BlockEntity {
    private ItemStack record = ItemStack.EMPTY;

    public JukeboxBlockEntity() {
        super(BlockEntityType.JUKEBOX);
    }

    public static void m_68077015(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntitySlotFix("jukebox", "RecordItem"));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        if (nbtCompound.contains("RecordItem", 10)) {
            this.setRecord(ItemStack.fromNbt(nbtCompound.getCompound("RecordItem")));
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (!this.getRecord().isEmpty()) {
            nbtCompound.put("RecordItem", this.getRecord().writeNbt(new NbtCompound()));
        }

        return nbtCompound;
    }

    public ItemStack getRecord() {
        return this.record;
    }

    public void setRecord(ItemStack itemStack) {
        this.record = itemStack;
        this.markDirty();
    }
}

