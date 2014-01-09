package net.minecraft.world.village;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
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
            boolean var3 = false;

            for (Village var5 : this.villages) {
                int var6 = (int)var5.getCenter().squaredDistanceTo(var2.pos);
                int var7 = 32 + var5.getRadius();
                if (var6 <= var7 * var7) {
                    var5.addDoor(var2);
                    var3 = true;
                    break;
                }
            }

            if (!var3) {
                Village var8 = new Village(this.world);
                var8.addDoor(var2);
                this.villages.add(var8);
                this.markDirty();
            }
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
                    BlockPos var8 = new BlockPos(var5, var6, var7);
                    BlockPos var9 = var1.add(var8);
                    if (this.isWoodenDoor(var9)) {
                        VillageDoor var10 = this.getDoor(var8);
                        if (var10 == null) {
                            this.addDoor(var9);
                        } else {
                            var10.lastUpdateTick = this.ticks;
                        }
                    }
                }
            }
        }
    }

    private VillageDoor getDoor(BlockPos var1) {
        for (VillageDoor var3 : this.pendingDoors) {
            if (var3.pos.getX() == var1.getX() && var3.pos.getZ() == var1.getZ() && Math.abs(var3.pos.getY() - var1.getY()) <= 1) {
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
        int var2 = ((DoorBlock)Blocks.WOODEN_DOOR).getFacing(this.world, var1);
        if (var2 != 0 && var2 != 2) {
            int var5 = 0;

            for (int var7 = 1; var7 <= 5; var7++) {
                if (this.world.hasSkyAccess(var1.north(var7))) {
                    var5--;
                }
            }

            for (int var8 = 1; var8 <= 5; var8++) {
                if (this.world.hasSkyAccess(var1.south(var8))) {
                    var5++;
                }
            }

            if (var5 != 0) {
                this.pendingDoors.add(new VillageDoor(var1, 0, var5 > 0 ? -2 : 2, this.ticks));
            }
        } else {
            int var3 = 0;

            for (int var4 = 1; var4 <= 5; var4++) {
                if (this.world.hasSkyAccess(var1.west(var4))) {
                    var3--;
                }
            }

            for (int var6 = 1; var6 <= 5; var6++) {
                if (this.world.hasSkyAccess(var1.east(var6))) {
                    var3++;
                }
            }

            if (var3 != 0) {
                this.pendingDoors.add(new VillageDoor(var1, var3 > 0 ? -2 : 2, 0, this.ticks));
            }
        }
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
        return this.world.getBlock(var1) == Blocks.WOODEN_DOOR;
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

