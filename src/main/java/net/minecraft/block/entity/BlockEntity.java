package net.minecraft.block.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.JukeboxBlock__JukeboxBlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BlockEntity {
    private static final Logger LOGGER = LogManager.getLogger();
    private static Map ID_TO_TYPE = Maps.newHashMap();
    private static Map TYPE_TO_ID = Maps.newHashMap();
    protected World world;
    protected BlockPos pos = BlockPos.ORIGIN;
    protected boolean removed;
    private int metadata = -1;
    protected Block block;

    private static void register(Class var0, String var1) {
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
        this.pos = new BlockPos(var1.getInt("x"), var1.getInt("y"), var1.getInt("z"));
        if (var1.contains("data", 99)) {
            this.setMetadata(var1.getInt("data"), 3);
        }
    }

    public void writeNbt(NbtCompound var1) {
        String var2 = (String)TYPE_TO_ID.get(this.getClass());
        if (var2 == null) {
            throw new RuntimeException(this.getClass() + " is missing a mapping! This is a bug!");
        }

        var1.putString("id", var2);
        var1.putInt("x", this.pos.getX());
        var1.putInt("y", this.pos.getY());
        var1.putInt("z", this.pos.getZ());
    }

    public void tick() {
    }

    public static BlockEntity fromNbt(NbtCompound var0) {
        BlockEntity var1 = null;

        try {
            Class var2 = (Class)ID_TO_TYPE.get(var0.getString("id"));
            if (var2 != null) {
                var1 = (BlockEntity)var2.newInstance();
            }
        } catch (Exception var3) {
            var3.printStackTrace();
        }

        if (var1 != null) {
            var1.readNbt(var0);
        } else {
            LOGGER.warn("Skipping BlockEntity with id " + var0.getString("id"));
        }

        return var1;
    }

    public int getBlockMetadata() {
        if (this.metadata == -1) {
            this.metadata = this.world.getBlockMetadata(this.pos);
        }

        return this.metadata;
    }

    public void setMetadataCache(int var1) {
        this.metadata = var1;
    }

    public void setMetadata(int var1, int var2) {
        this.metadata = var1;
        this.world.setBlockMetadata(this.pos, var1, var2);
    }

    public void markDirty() {
        if (this.world != null) {
            this.metadata = this.world.getBlockMetadata(this.pos);
            this.world.notifyBlockEntityChanged(this.pos, this);
            if (this.getBlock() != Blocks.AIR) {
                this.world.updateNeighborComparators(this.pos, this.getBlock());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public double squaredDistanceTo(double var1, double var3, double var5) {
        double var7 = this.pos.getX() + 0.5 - var1;
        double var9 = this.pos.getY() + 0.5 - var3;
        double var11 = this.pos.getZ() + 0.5 - var5;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    @Environment(EnvType.CLIENT)
    public double getSquaredViewDistance() {
        return 4096.0;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Block getBlock() {
        if (this.block == null) {
            this.block = this.world.getBlock(this.pos);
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
        CrashReportCategory.addBlockDetails(var1, this.pos, this.getBlock(), this.getBlockMetadata());
        var1.add("Actual block type", new BlockEntity__65222206(this));
        var1.add("Actual block data value", new BlockEntity__42200068(this));
    }

    public void setPos(BlockPos var1) {
        this.pos = var1;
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
        register(FlowerPotBlockEntity.class, "FlowerPot");
    }
}

