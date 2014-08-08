package net.minecraft.world.village;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.saveddata.SavedData;

public class SavedVillageData extends SavedData {
    private World world;
    private final List pendingUpdates = Lists.newArrayList();
    private final List pendingDoors = Lists.newArrayList();
    private final List villages = Lists.newArrayList();
    private int ticks;

    public SavedVillageData(String var1) {
        super(var1);
    }

    public SavedVillageData(World var1) {
        super(getId(var1.dimension));
        this.world = var1;
        this.markDirty();
    }

    public void setWorld(World var1) {
        this.world = var1;

        for (Village var3 : this.villages) {
            var3.setWorld(var1);
        }
    }

    public void markForUpdate(BlockPos var1) {
        if (this.pendingUpdates.size() <= 64) {
            if (!this.isMarkedForUpdate(var1)) {
                this.pendingUpdates.add(var1);
            }
        }
    }

    public void tick() {
        this.ticks++;

        for (Village var2 : this.villages) {
            var2.tick(this.ticks);
        }

        this.removeEmptyVillages();
        this.runPendingUpdate();
        this.addPendingDoors();
        if (this.ticks % 400 == 0) {
            this.markDirty();
        }
    }

    private void removeEmptyVillages() {
        Iterator var1 = this.villages.iterator();

        while (var1.hasNext()) {
            Village var2 = (Village)var1.next();
            if (var2.isEmpty()) {
                var1.remove();
                this.markDirty();
            }
        }
    }

    public List getVillages() {
        return this.villages;
    }

    public Village getNearestVillage(BlockPos var1, int var2) {
        Village var3 = null;
        double var4 = Float.MAX_VALUE;

        for (Village var7 : this.villages) {
            double var8 = var7.getCenter().squaredDistanceTo(var1);
            if (!(var8 >= var4)) {
                float var10 = var2 + var7.getRadius();
                if (!(var8 > var10 * var10)) {
                    var3 = var7;
                    var4 = var8;
                }
            }
        }

        return var3;
    }

    private void runPendingUpdate() {
        if (!this.pendingUpdates.isEmpty()) {
            this.addOrUpdateDoorsAround((BlockPos)this.pendingUpdates.remove(0));
        }
    }

    private void addPendingDoors() {
        for (int var1 = 0; var1 < this.pendingDoors.size(); var1++) {
            VillageDoor var2 = (VillageDoor)this.pendingDoors.get(var1);
            Village var3 = this.getNearestVillage(var2.getPos(), 32);
            if (var3 == null) {
                var3 = new Village(this.world);
                this.villages.add(var3);
                this.markDirty();
            }

            var3.addDoor(var2);
        }

        this.pendingDoors.clear();
    }

    private void addOrUpdateDoorsAround(BlockPos var1) {
        byte var2 = 16;
        byte var3 = 4;
        byte var4 = 16;

        for (int var5 = -var2; var5 < var2; var5++) {
            for (int var6 = -var3; var6 < var3; var6++) {
                for (int var7 = -var4; var7 < var4; var7++) {
                    BlockPos var8 = var1.add(var5, var6, var7);
                    if (this.isWoodenDoor(var8)) {
                        VillageDoor var9 = this.getDoor(var8);
                        if (var9 == null) {
                            this.addDoor(var8);
                        } else {
                            var9.setLastUpdateTick(this.ticks);
                        }
                    }
                }
            }
        }
    }

    private VillageDoor getDoor(BlockPos var1) {
        for (VillageDoor var3 : this.pendingDoors) {
            if (var3.getPos().getX() == var1.getX() && var3.getPos().getZ() == var1.getZ() && Math.abs(var3.getPos().getY() - var1.getY()) <= 1) {
                return var3;
            }
        }

        for (Village var6 : this.villages) {
            VillageDoor var4 = var6.getDoor(var1);
            if (var4 != null) {
                return var4;
            }
        }

        return null;
    }

    private void addDoor(BlockPos var1) {
        Direction var2 = DoorBlock.getFacing(this.world, var1);
        Direction var3 = var2.getOpposite();
        int var4 = this.getDistanceToSkyAccess(var1, var2, 5);
        int var5 = this.getDistanceToSkyAccess(var1, var3, var4 + 1);
        if (var4 != var5) {
            this.pendingDoors.add(new VillageDoor(var1, var4 < var5 ? var2 : var3, this.ticks));
        }
    }

    private int getDistanceToSkyAccess(BlockPos var1, Direction var2, int var3) {
        int var4 = 0;

        for (int var5 = 1; var5 <= 5; var5++) {
            if (this.world.hasSkyAccess(var1.offset(var2, var5)) && ++var4 >= var3) {
                return var4;
            }
        }

        return var4;
    }

    private boolean isMarkedForUpdate(BlockPos var1) {
        for (BlockPos var3 : this.pendingUpdates) {
            if (var3.equals(var1)) {
                return true;
            }
        }

        return false;
    }

    private boolean isWoodenDoor(BlockPos var1) {
        Block var2 = this.world.getBlockState(var1).getBlock();
        return var2 instanceof DoorBlock ? var2.getMaterial() == Material.WOOD : false;
    }

    @Override
    public void readNbt(NbtCompound var1) {
        this.ticks = var1.getInt("Tick");
        NbtList var2 = var1.getList("Villages", 10);

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            Village var5 = new Village();
            var5.readNbt(var4);
            this.villages.add(var5);
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        var1.putInt("Tick", this.ticks);
        NbtList var2 = new NbtList();

        for (Village var4 : this.villages) {
            NbtCompound var5 = new NbtCompound();
            var4.writeNbt(var5);
            var2.addElement(var5);
        }

        var1.put("Villages", var2);
    }

    public static String getId(Dimension var0) {
        return "villages" + var0.getDataSuffix();
    }
}

