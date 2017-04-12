package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BedBlock;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;

public class BedBlockEntity extends BlockEntity {
    private DyeColor color = DyeColor.RED;

    public void setColor(ItemStack itemStack) {
        this.setColor(DyeColor.byId(itemStack.getMetadata()));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        if (nbtCompound.contains("color")) {
            this.color = DyeColor.byId(nbtCompound.getInt("color"));
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putInt("color", this.color.getId());
        return nbtCompound;
    }

    @Override
    public NbtCompound toNbt() {
        return this.writeNbt(new NbtCompound());
    }

    @Override
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return new BlockEntityUpdateS2CPacket(this.pos, 11, this.toNbt());
    }

    public DyeColor getColor() {
        return this.color;
    }

    public void setColor(DyeColor dyeColor) {
        this.color = dyeColor;
        this.markDirty();
    }

    @Environment(EnvType.CLIENT)
    public boolean isHead() {
        return BedBlock.isHead(this.getBlockMetadata());
    }

    public ItemStack getDropItem() {
        return new ItemStack(Items.BED, 1, this.color.getId());
    }
}

