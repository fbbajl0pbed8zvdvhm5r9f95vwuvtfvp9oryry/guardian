package net.minecraft.block.entity;

import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class NoteBlockBlockEntity extends BlockEntity {
    public byte note;
    public boolean powered;

    @Override
    public void writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putByte("note", this.note);
        nbtCompound.putBoolean("powered", this.powered);
    }

    @Override
    public void readNbt(MinecraftServer minecraftServer, NbtCompound nbtCompound) {
        super.readNbt(minecraftServer, nbtCompound);
        this.note = nbtCompound.getByte("note");
        this.note = (byte)MathHelper.clamp(this.note, 0, 24);
        this.powered = nbtCompound.getBoolean("powered");
    }

    public void tunePitch() {
        this.note = (byte)((this.note + 1) % 25);
        this.markDirty();
    }

    public void playNote(World world, BlockPos blockPos) {
        if (world.getBlockState(blockPos.up()).getMaterial() == Material.AIR) {
            Material material = world.getBlockState(blockPos.down()).getMaterial();
            int i = 0;
            if (material == Material.STONE) {
                i = 1;
            }

            if (material == Material.SAND) {
                i = 2;
            }

            if (material == Material.GLASS) {
                i = 3;
            }

            if (material == Material.WOOD) {
                i = 4;
            }

            world.addBlockEvent(blockPos, Blocks.NOTEBLOCK, i, this.note);
        }
    }
}

