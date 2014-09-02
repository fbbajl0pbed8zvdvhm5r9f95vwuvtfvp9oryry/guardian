package net.minecraft.block.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4667;
import net.minecraft.class_4668;
import net.minecraft.class_4669;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class BlockEntity {
    private static final Logger LOGGER = LogManager.getLogger();
    private static Map stringClassMap = Maps.newHashMap();
    private static Map classStringMap = Maps.newHashMap();
    protected World world;
    protected BlockPos pos = BlockPos.ORIGIN;
    protected boolean removed;
    private int dataValue = -1;
    protected Block block;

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
        this.pos = new BlockPos(var1.getInt("x"), var1.getInt("y"), var1.getInt("z"));
    }

    public void toNbt(NbtCompound var1) {
        String var2 = (String)classStringMap.get(this.getClass());
        if (var2 == null) {
            throw new RuntimeException(this.getClass() + " is missing a mapping! This is a bug!");
        }

        var1.putString("id", var2);
        var1.putInt("x", this.pos.getX());
        var1.putInt("y", this.pos.getY());
        var1.putInt("z", this.pos.getZ());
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
            BlockState var1 = this.world.getBlockState(this.pos);
            this.dataValue = var1.getBlock().getData(var1);
        }

        return this.dataValue;
    }

    public void markDirty() {
        if (this.world != null) {
            BlockState var1 = this.world.getBlockState(this.pos);
            this.dataValue = var1.getBlock().getData(var1);
            this.world.markDirty(this.pos, this);
            if (this.getBlock() != Blocks.AIR) {
                this.world.updateHorizontalAdjacent(this.pos, this.getBlock());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public double getSquaredDistance(double var1, double var3, double var5) {
        double var7 = this.pos.getX() + 0.5 - var1;
        double var9 = this.pos.getY() + 0.5 - var3;
        double var11 = this.pos.getZ() + 0.5 - var5;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    @Environment(EnvType.CLIENT)
    public double getSquaredRenderDistance() {
        return 4096.0;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Block getBlock() {
        if (this.block == null) {
            this.block = this.world.getBlockState(this.pos).getBlock();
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
        var1.add("Name", new class_4667(this));
        if (this.world != null) {
            CrashReportSection.addBlockData(var1, this.pos, this.getBlock(), this.getDataValue());
            var1.add("Actual block type", new class_4668(this));
            var1.add("Actual block data value", new class_4669(this));
        }
    }

    public void setPos(BlockPos var1) {
        this.pos = var1;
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
        registerBlockEntity(BannerBlockEntity.class, "Banner");
    }
}

