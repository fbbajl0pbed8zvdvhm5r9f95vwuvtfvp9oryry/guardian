package net.minecraft.block.entity;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.world.ActualBlockDataValueProvider;
import net.minecraft.util.crash.provider.world.ActualBlockTypeProvider;
import net.minecraft.util.crash.provider.world.BlockEntityNameProvider;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BlockEntity {
    private static final Logger LOGGER = LogManager.getLogger();
    private static Map stringClassMap = new HashMap();
    private static Map classStringMap = new HashMap();
    protected World world;
    public int x;
    public int y;
    public int z;
    protected boolean removed;
    public int dataValue = -1;
    public Block block;

    private static void registerBlockEntity(Class var0, String var1) {
        if (stringClassMap.containsKey(var1)) {
            throw new IllegalArgumentException("Duplicate id: " + var1);
        }

        stringClassMap.put(var1, var0);
        classStringMap.put(var0, var1);
    }

    public World getEntityWorld() {
        return this.world;
    }

    public void setWorld(World var1) {
        this.world = var1;
    }

    public boolean hasWorld() {
        return this.world != null;
    }

    public void fromNbt(NbtCompound var1) {
        this.x = var1.getInt("x");
        this.y = var1.getInt("y");
        this.z = var1.getInt("z");
    }

    public void toNbt(NbtCompound var1) {
        String var2 = (String)classStringMap.get(this.getClass());
        if (var2 == null) {
            throw new RuntimeException(this.getClass() + " is missing a mapping! This is a bug!");
        }

        var1.putString("id", var2);
        var1.putInt("x", this.x);
        var1.putInt("y", this.y);
        var1.putInt("z", this.z);
    }

    public void method_545() {
    }

    public static BlockEntity createFromNbt(NbtCompound var0) {
        BlockEntity var1 = null;

        try {
            Class var2 = (Class)stringClassMap.get(var0.getString("id"));
            if (var2 != null) {
                var1 = (BlockEntity)var2.newInstance();
            }
        } catch (Exception var3) {
            var3.printStackTrace();
        }

        if (var1 != null) {
            var1.fromNbt(var0);
        } else {
            LOGGER.warn("Skipping BlockEntity with id " + var0.getString("id"));
        }

        return var1;
    }

    public int getDataValue() {
        if (this.dataValue == -1) {
            this.dataValue = this.world.getBlockData(this.x, this.y, this.z);
        }

        return this.dataValue;
    }

    public void markDirty() {
        if (this.world != null) {
            this.dataValue = this.world.getBlockData(this.x, this.y, this.z);
            this.world.markDirty(this.x, this.y, this.z, this);
            if (this.getBlock() != Blocks.AIR) {
                this.world.method_4725(this.x, this.y, this.z, this.getBlock());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public double getSquaredDistance(double var1, double var3, double var5) {
        double var7 = this.x + 0.5 - var1;
        double var9 = this.y + 0.5 - var3;
        double var11 = this.z + 0.5 - var5;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    @Environment(EnvType.CLIENT)
    public double getSquaredRenderDistance() {
        return 4096.0;
    }

    public Block getBlock() {
        if (this.block == null) {
            this.block = this.world.getBlock(this.x, this.y, this.z);
        }

        return this.block;
    }

    public Packet getPacket() {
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

    public boolean onBlockAction(int var1, int var2) {
        return false;
    }

    public void resetBlock() {
        this.block = null;
        this.dataValue = -1;
    }

    public void populateCrashReport(CrashReportSection var1) {
        var1.add("Name", new BlockEntityNameProvider(this));
        CrashReportSection.method_4431(var1, this.x, this.y, this.z, this.getBlock(), this.getDataValue());
        var1.add("Actual block type", new ActualBlockTypeProvider(this));
        var1.add("Actual block data value", new ActualBlockDataValueProvider(this));
    }

    static {
        registerBlockEntity(FurnaceBlockEntity.class, "Furnace");
        registerBlockEntity(ChestBlockEntity.class, "Chest");
        registerBlockEntity(EnderChestBlockEntity.class, "EnderChest");
        registerBlockEntity(JukeboxBlockEntity.class, "RecordPlayer");
        registerBlockEntity(DispenserBlockEntity.class, "Trap");
        registerBlockEntity(DropperBlockEntity.class, "Dropper");
        registerBlockEntity(SignBlockEntity.class, "Sign");
        registerBlockEntity(MobSpawnerBlockEntity.class, "MobSpawner");
        registerBlockEntity(NoteBlockBlockEntity.class, "Music");
        registerBlockEntity(PistonBlockEntity.class, "Piston");
        registerBlockEntity(BrewingStandBlockEntity.class, "Cauldron");
        registerBlockEntity(EnchantingTableBlockEntity.class, "EnchantTable");
        registerBlockEntity(EndPortalBlockEntity.class, "Airportal");
        registerBlockEntity(CommandBlockBlockEntity.class, "Control");
        registerBlockEntity(BeaconBlockEntity.class, "Beacon");
        registerBlockEntity(SkullBlockEntity.class, "Skull");
        registerBlockEntity(DaylightDetectorBlockEntity.class, "DLDetector");
        registerBlockEntity(HopperBlockEntity.class, "Hopper");
        registerBlockEntity(ComparatorBlockEntity.class, "Comparator");
        registerBlockEntity(FlowerPotBlockEntity.class, "FlowerPot");
    }
}

