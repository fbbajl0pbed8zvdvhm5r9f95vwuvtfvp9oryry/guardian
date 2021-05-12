package net.minecraft.world.level.saveddata.maps;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;

public class MapFrame {
    private final BlockPos pos;
    private final int rotation;
    private final int entityId;

    public MapFrame(BlockPos blockPos, int i, int j) {
        this.pos = blockPos;
        this.rotation = i;
        this.entityId = j;
    }

    public static MapFrame load(CompoundTag compoundTag) {
        BlockPos blockPos = NbtUtils.readBlockPos(compoundTag.getCompound("Pos"));
        int i = compoundTag.getInt("Rotation");
        int j = compoundTag.getInt("EntityId");
        return new MapFrame(blockPos, i, j);
    }

    public CompoundTag save() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.put("Pos", NbtUtils.writeBlockPos(this.pos));
        compoundTag.putInt("Rotation", this.rotation);
        compoundTag.putInt("EntityId", this.entityId);
        return compoundTag;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public int getRotation() {
        return this.rotation;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public String getId() {
        return frameId(this.pos);
    }

    public static String frameId(BlockPos blockPos) {
        int var10000 = blockPos.getX();
        return "frame-" + var10000 + "," + blockPos.getY() + "," + blockPos.getZ();
    }
}

