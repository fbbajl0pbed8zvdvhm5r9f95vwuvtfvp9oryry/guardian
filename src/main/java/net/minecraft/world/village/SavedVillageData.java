package net.minecraft.world.village;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.saveddata.SavedData;

public class SavedVillageData extends SavedData {
    private World world;
    private final List<Vec3i> pendingUpdates = new ArrayList<>();
    private final List<VillageDoor> pendingDoors = new ArrayList<>();
    private final List<Village> villages = new ArrayList<>();
    private int ticks = 0;

    public SavedVillageData(String var1) {
        super(var1);
    }

    public SavedVillageData(World var1) {
        super("villages");
        this.world = var1;
        this.markDirty();
    }

    public void setWorld(World var1) {
        this.world = var1;

        for (Village var3 : this.villages) {
            var3.setWorld(var1);
        }
    }

    public void markForUpdate(int var1, int var2, int var3) {
        if (this.pendingUpdates.size() <= 64) {
            if (!this.isMarkedForUpdate(var1, var2, var3)) {
                this.pendingUpdates.add(new Vec3i(var1, var2, var3));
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

    public List<Village> getVillages() {
        return this.villages;
    }

    public Village getNearestVillage(int var1, int var2, int var3, int var4) {
        Village var5 = null;
        float var6 = Float.MAX_VALUE;

        for (Village var8 : this.villages) {
            float var9 = var8.getCenter().squaredDistanceTo(var1, var2, var3);
            if (!(var9 >= var6)) {
                int var10 = var4 + var8.getRadius();
                if (!(var9 > var10 * var10)) {
                    var5 = var8;
                    var6 = var9;
                }
            }
        }

        return var5;
    }

    private void runPendingUpdate() {
        if (!this.pendingUpdates.isEmpty()) {
            this.addOrUpdateDoorsAround(this.pendingUpdates.remove(0));
        }
    }

    private void addPendingDoors() {
        for (int var1 = 0; var1 < this.pendingDoors.size(); var1++) {
            VillageDoor var2 = this.pendingDoors.get(var1);
            boolean var3 = false;

            for (Village var5 : this.villages) {
                int var6 = (int)var5.getCenter().squaredDistanceTo(var2.x, var2.y, var2.z);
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

    private void addOrUpdateDoorsAround(Vec3i var1) {
        byte var2 = 16;
        byte var3 = 4;
        byte var4 = 16;

        for (int var5 = var1.x - var2; var5 < var1.x + var2; var5++) {
            for (int var6 = var1.y - var3; var6 < var1.y + var3; var6++) {
                for (int var7 = var1.z - var4; var7 < var1.z + var4; var7++) {
                    if (this.isWoodenDoor(var5, var6, var7)) {
                        VillageDoor var8 = this.getDoor(var5, var6, var7);
                        if (var8 == null) {
                            this.addDoor(var5, var6, var7);
                        } else {
                            var8.lastUpdateTick = this.ticks;
                        }
                    }
                }
            }
        }
    }

    private VillageDoor getDoor(int var1, int var2, int var3) {
        for (VillageDoor var5 : this.pendingDoors) {
            if (var5.x == var1 && var5.z == var3 && Math.abs(var5.y - var2) <= 1) {
                return var5;
            }
        }

        for (Village var8 : this.villages) {
            VillageDoor var6 = var8.getDoor(var1, var2, var3);
            if (var6 != null) {
                return var6;
            }
        }

        return null;
    }

    private void addDoor(int var1, int var2, int var3) {
        int var4 = ((DoorBlock)Block.WOODEN_DOOR).getFacing(this.world, var1, var2, var3);
        if (var4 != 0 && var4 != 2) {
            int var7 = 0;

            for (int var9 = -5; var9 < 0; var9++) {
                if (this.world.hasSkyAccess(var1, var2, var3 + var9)) {
                    var7--;
                }
            }

            for (int var10 = 1; var10 <= 5; var10++) {
                if (this.world.hasSkyAccess(var1, var2, var3 + var10)) {
                    var7++;
                }
            }

            if (var7 != 0) {
                this.pendingDoors.add(new VillageDoor(var1, var2, var3, 0, var7 > 0 ? -2 : 2, this.ticks));
            }
        } else {
            int var5 = 0;

            for (int var6 = -5; var6 < 0; var6++) {
                if (this.world.hasSkyAccess(var1 + var6, var2, var3)) {
                    var5--;
                }
            }

            for (int var8 = 1; var8 <= 5; var8++) {
                if (this.world.hasSkyAccess(var1 + var8, var2, var3)) {
                    var5++;
                }
            }

            if (var5 != 0) {
                this.pendingDoors.add(new VillageDoor(var1, var2, var3, var5 > 0 ? -2 : 2, 0, this.ticks));
            }
        }
    }

    private boolean isMarkedForUpdate(int var1, int var2, int var3) {
        for (Vec3i var5 : this.pendingUpdates) {
            if (var5.x == var1 && var5.y == var2 && var5.z == var3) {
                return true;
            }
        }

        return false;
    }

    private boolean isWoodenDoor(int var1, int var2, int var3) {
        int var4 = this.world.getBlock(var1, var2, var3);
        return var4 == Block.WOODEN_DOOR.id;
    }

    @Override
    public void readNbt(NbtCompound var1) {
        this.ticks = var1.getInt("Tick");
        NbtList var2 = var1.getList("Villages");

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = (NbtCompound)var2.get(var3);
            Village var5 = new Village();
            var5.readNbt(var4);
            this.villages.add(var5);
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        var1.putInt("Tick", this.ticks);
        NbtList var2 = new NbtList("Villages");

        for (Village var4 : this.villages) {
            NbtCompound var5 = new NbtCompound("Village");
            var4.writeNbt(var5);
            var2.addElement(var5);
        }

        var1.put("Villages", var2);
    }
}

