package net.minecraft.block.entity;

import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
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
        if (this.note < 0) {
            this.note = 0;
        }

        if (this.note > 24) {
            this.note = 24;
        }
    }

    public void tunePitch() {
        this.note = (byte)((this.note + 1) % 25);
        this.markDirty();
    }

    public void playNote(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2, var3 + 1, var4).getMaterial() == Material.AIR) {
            Material var5 = var1.getBlock(var2, var3 - 1, var4).getMaterial();
            byte var6 = 0;
            if (var5 == Material.STONE) {
                var6 = 1;
            }

            if (var5 == Material.SAND) {
                var6 = 2;
            }

            if (var5 == Material.GLASS) {
                var6 = 3;
            }

            if (var5 == Material.WOOD) {
                var6 = 4;
            }

            var1.addBlockEvent(var2, var3, var4, Blocks.NOTEBLOCK, var6, this.note);
        }
    }
}

