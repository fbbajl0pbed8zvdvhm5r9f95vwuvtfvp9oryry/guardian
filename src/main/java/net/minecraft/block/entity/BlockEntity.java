package net.minecraft.block.entity;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.JukeboxBlock__JukeboxBlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.world.World;

public class BlockEntity {
    private static Map<String, Class<? extends BlockEntity>> ID_TO_TYPE = new HashMap<>();
    private static Map<Class<? extends BlockEntity>, String> TYPE_TO_ID = new HashMap<>();
    protected World world;
    public int x;
    public int y;
    public int z;
    protected boolean removed;
    public int metadata = -1;
    public Block block;

    private static void register(Class<? extends BlockEntity> var0, String var1) {
        if (ID_TO_TYPE.containsKey(var1)) {
            throw new IllegalArgumentException("Duplicate id: " + var1);
        }

        ID_TO_TYPE.put(var1, var0);
        TYPE_TO_ID.put(var0, var1);
    }

    public World getWorld() {
        return this.world;
    }

    public void setWorld(World var1) {
        this.world = var1;
    }

    public boolean hasWorld() {
        return this.world != null;
    }

    public void readNbt(NbtCompound var1) {
        this.x = var1.getInt("x");
        this.y = var1.getInt("y");
        this.z = var1.getInt("z");
    }

    public void writeNbt(NbtCompound var1) {
        String var2 = TYPE_TO_ID.get(this.getClass());
        if (var2 == null) {
            throw new RuntimeException(this.getClass() + " is missing a mapping! This is a bug!");
        }

        var1.putString("id", var2);
        var1.putInt("x", this.x);
        var1.putInt("y", this.y);
        var1.putInt("z", this.z);
    }

    public void tick() {
    }

    public static BlockEntity fromNbt(NbtCompound var0) {
        BlockEntity var1 = null;

        try {
            Class var2 = ID_TO_TYPE.get(var0.getString("id"));
            if (var2 != null) {
                var1 = (BlockEntity)var2.newInstance();
            }
        } catch (Exception var3) {
            var3.printStackTrace();
        }

        if (var1 != null) {
            var1.readNbt(var0);
        } else {
            MinecraftServer.getInstance().getLogger().warning("Skipping TileEntity with id " + var0.getString("id"));
        }

        return var1;
    }

    public int getBlockMetadata() {
        if (this.metadata == -1) {
            this.metadata = this.world.getBlockMetadata(this.x, this.y, this.z);
        }

        return this.metadata;
    }

    public void markDirty() {
        if (this.world != null) {
            this.metadata = this.world.getBlockMetadata(this.x, this.y, this.z);
            this.world.notifyBlockEntityChanged(this.x, this.y, this.z, this);
            if (this.getBlock() != null) {
                this.world.updateNeighborComparators(this.x, this.y, this.z, this.getBlock().id);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public double squaredDistanceTo(double var1, double var3, double var5) {
        double var7 = this.x + 0.5 - var1;
        double var9 = this.y + 0.5 - var3;
        double var11 = this.z + 0.5 - var5;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    @Environment(EnvType.CLIENT)
    public double getSquaredViewDistance() {
        return 4096.0;
    }

    public Block getBlock() {
        if (this.block == null) {
            this.block = Block.BY_ID[this.world.getBlock(this.x, this.y, this.z)];
        }

        return this.block;
    }

    public Packet createUpdatePacket() {
        return null;
    }

    public boolean isRemoved() {
        return this.removed;
    }

    public void markRemoved() {
        this.removed = true;
    }

    public void cancelRemoval() {
        this.removed = false;
    }

    public boolean doEvent(int var1, int var2) {
        return false;
    }

    public void clearBlockCache() {
        this.block = null;
        this.metadata = -1;
    }

    public void populateCrashReport(CrashReportCategory var1) {
        var1.add("Name", new BlockEntity__76813643(this));
        CrashReportCategory.addBlockDetails(var1, this.x, this.y, this.z, this.getBlock().id, this.getBlockMetadata());
        var1.add("Actual block type", new BlockEntity__65222206(this));
        var1.add("Actual block data value", new BlockEntity__42200068(this));
    }

    static {
        register(FurnaceBlockEntity.class, "Furnace");
        register(ChestBlockEntity.class, "Chest");
        register(EnderChestBlockEntity.class, "EnderChest");
        register(JukeboxBlock__JukeboxBlockEntity.class, "RecordPlayer");
        register(DispenserBlockEntity.class, "Trap");
        register(DropperBlockEntity.class, "Dropper");
        register(SignBlockEntity.class, "Sign");
        register(MobSpawnerBlockEntity.class, "MobSpawner");
        register(NoteBlockBlockEntity.class, "Music");
        register(MovingBlockEntity.class, "Piston");
        register(BrewingStandBlockEntity.class, "Cauldron");
        register(EnchantingTableBlockEntity.class, "EnchantTable");
        register(EndPortalBlockEntity.class, "Airportal");
        register(CommandBlockBlockEntity.class, "Control");
        register(BeaconBlockEntity.class, "Beacon");
        register(SkullBlockEntity.class, "Skull");
        register(DaylightDetectorBlockEntity.class, "DLDetector");
        register(HopperBlockEntity.class, "Hopper");
        register(ComparatorBlockEntity.class, "Comparator");
    }
}

