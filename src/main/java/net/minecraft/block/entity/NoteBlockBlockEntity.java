package net.minecraft.block.entity;

import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class NoteBlockBlockEntity extends BlockEntity {
    public byte note;
    public boolean powered;

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putByte("note", this.note);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.note = var1.getByte("note");
        this.note = (byte)MathHelper.clamp(this.note, 0, 24);
    }

    public void tunePitch() {
        this.note = (byte)((this.note + 1) % 25);
        this.markDirty();
    }

    public void playNote(World var1, BlockPos var2) {
        if (var1.getBlockState(var2.up()).getBlock().getMaterial() == Material.AIR) {
            Material var3 = var1.getBlockState(var2.down()).getBlock().getMaterial();
            byte var4 = 0;
            if (var3 == Material.STONE) {
                var4 = 1;
            }

            if (var3 == Material.SAND) {
                var4 = 2;
            }

            if (var3 == Material.GLASS) {
                var4 = 3;
            }

            if (var3 == Material.WOOD) {
                var4 = 4;
            }

            var1.addBlockEvent(var2, Blocks.NOTEBLOCK, var4, this.note);
        }
    }
}

