package net.minecraft.world.village;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.unmapped.C_08779115;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.saveddata.SavedData;

public class SavedVillageData extends SavedData {
    private World world;
    private final List<BlockPos> pendingUpdates = Lists.newArrayList();
    private final List<VillageDoor> pendingDoors = Lists.newArrayList();
    private final List<Village> villages = Lists.newArrayList();
    private int ticks;

    public SavedVillageData(String string) {
        super(string);
    }

    public SavedVillageData(World world) {
        super(getId(world.dimension));
        this.world = world;
        this.markDirty();
    }

    public void setWorld(World world) {
        this.world = world;

        for (Village village : this.villages) {
            village.setWorld(world);
        }
    }

    public void markForUpdate(BlockPos blockPos) {
        if (this.pendingUpdates.size() <= 64) {
            if (!this.isMarkedForUpdate(blockPos)) {
                this.pendingUpdates.add(blockPos);
            }
        }
    }

    public void tick() {
        this.ticks++;

        for (Village village : this.villages) {
            village.tick(this.ticks);
            this.world.m_53677758().m_21528932(village);
        }

        this.removeEmptyVillages();
        this.runPendingUpdate();
        this.addPendingDoors();
        if (this.ticks % 400 == 0) {
            this.markDirty();
        }
    }

    private void removeEmptyVillages() {
        Iterator<Village> iterator = this.villages.iterator();

        while (iterator.hasNext()) {
            Village village = iterator.next();
            if (village.isEmpty()) {
                iterator.remove();
                this.markDirty();
            }
        }
    }

    public List<Village> getVillages() {
        return this.villages;
    }

    public Village getNearestVillage(BlockPos blockPos, int i) {
        Village village = null;
        double d = Float.MAX_VALUE;

        for (Village village2 : this.villages) {
            double e = village2.getCenter().squaredDistanceTo(blockPos);
            if (!(e >= d)) {
                float f = i + village2.getRadius();
                if (!(e > f * f)) {
                    village = village2;
                    d = e;
                }
            }
        }

        return village;
    }

    private void runPendingUpdate() {
        if (!this.pendingUpdates.isEmpty()) {
            this.addOrUpdateDoorsAround(this.pendingUpdates.remove(0));
        }
    }

    private void addPendingDoors() {
        for (int i = 0; i < this.pendingDoors.size(); i++) {
            VillageDoor villageDoor = this.pendingDoors.get(i);
            Village village = this.getNearestVillage(villageDoor.getPos(), 32);
            if (village == null) {
                village = new Village(this.world);
                this.villages.add(village);
                this.markDirty();
            }

            village.addDoor(villageDoor);
        }

        this.pendingDoors.clear();
    }

    private void addOrUpdateDoorsAround(BlockPos blockPos) {
        int i = 16;
        int j = 4;
        int k = 16;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int l = -16; l < 16; l++) {
            for (int m = -4; m < 4; m++) {
                for (int n = -16; n < 16; n++) {
                    mutable.set(blockPos).move(l, m, n);
                    BlockState blockState = this.world.getBlockState(mutable);
                    if (this.isWoodenDoor(blockState)) {
                        VillageDoor villageDoor = this.getDoor(mutable);
                        if (villageDoor == null) {
                            this.addDoor(blockState, mutable);
                        } else {
                            villageDoor.setLastUpdateTick(this.ticks);
                        }
                    }
                }
            }
        }
    }

    @Nullable
    private VillageDoor getDoor(BlockPos blockPos) {
        for (VillageDoor villageDoor : this.pendingDoors) {
            if (villageDoor.getPos().getX() == blockPos.getX()
                && villageDoor.getPos().getZ() == blockPos.getZ()
                && Math.abs(villageDoor.getPos().getY() - blockPos.getY()) <= 1) {
                return villageDoor;
            }
        }

        for (Village village : this.villages) {
            VillageDoor villageDoor2 = village.getDoor(blockPos);
            if (villageDoor2 != null) {
                return villageDoor2;
            }
        }

        return null;
    }

    private void addDoor(BlockState blockState, BlockPos blockPos) {
        Direction direction = blockState.get(DoorBlock.FACING);
        Direction direction2 = direction.getOpposite();
        int i = this.getDistanceToSkyAccess(blockPos, direction, 5);
        int j = this.getDistanceToSkyAccess(blockPos, direction2, i + 1);
        if (i != j) {
            this.pendingDoors.add(new VillageDoor(blockPos, i < j ? direction : direction2, this.ticks));
        }
    }

    private int getDistanceToSkyAccess(BlockPos blockPos, Direction direction, int i) {
        int j = 0;

        for (int k = 1; k <= 5; k++) {
            if (this.world.hasSkyAccess(blockPos.offset(direction, k)) && ++j >= i) {
                return j;
            }
        }

        return j;
    }

    private boolean isMarkedForUpdate(BlockPos blockPos) {
        for (BlockPos blockPos2 : this.pendingUpdates) {
            if (blockPos2.equals(blockPos)) {
                return true;
            }
        }

        return false;
    }

    private boolean isWoodenDoor(BlockState blockState) {
        return blockState.getBlock() instanceof DoorBlock && blockState.getMaterial() == Material.WOOD;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.ticks = nbtCompound.getInt("Tick");
        NbtList nbtList = nbtCompound.getList("Villages", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(i);
            Village village = new Village();
            village.readNbt(nbtCompound2);
            this.villages.add(village);
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("Tick", this.ticks);
        NbtList nbtList = new NbtList();

        for (Village village : this.villages) {
            NbtCompound nbtCompound2 = new NbtCompound();
            village.writeNbt(nbtCompound2);
            nbtList.add(nbtCompound2);
        }

        nbtCompound.put("Villages", nbtList);
        return nbtCompound;
    }

    public void m_39980271() {
        for (Village village : this.villages) {
            int i = village.m_63762983();
            if (i > 0) {
                C_08779115 c_08779115 = this.world.m_53677758().m_32574934(i);
                if (c_08779115 != null) {
                    c_08779115.m_70801010(village);
                } else {
                    village.m_42308774(0);
                }
            }
        }
    }

    public static String getId(Dimension dimension) {
        return "villages" + dimension.getType().getKey();
    }
}

