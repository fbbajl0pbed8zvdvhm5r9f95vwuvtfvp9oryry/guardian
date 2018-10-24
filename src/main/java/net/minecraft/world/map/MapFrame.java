package net.minecraft.world.map;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.math.BlockPos;

public class MapFrame {
    private final BlockPos pos;
    private final int rotation;
    private final int id;

    public MapFrame(BlockPos blockPos, int i, int j) {
        this.pos = blockPos;
        this.rotation = i;
        this.id = j;
    }

    public static MapFrame fromNbt(NbtCompound nbtCompound) {
        BlockPos blockPos = NbtUtils.readBlockPos(nbtCompound.getCompound("Pos"));
        int i = nbtCompound.getInt("Rotation");
        int j = nbtCompound.getInt("EntityId");
        return new MapFrame(blockPos, i, j);
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.put("Pos", NbtUtils.writeBlockPos(this.pos));
        nbtCompound.putInt("Rotation", this.rotation);
        nbtCompound.putInt("EntityId", this.id);
        return nbtCompound;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public int getRotation() {
        return this.rotation;
    }

    public int getId() {
        return this.id;
    }

    public String getKey() {
        return getKey(this.pos);
    }

    public static String getKey(BlockPos blockPos) {
        return "frame-" + blockPos.getX() + "," + blockPos.getY() + "," + blockPos.getZ();
    }
}

