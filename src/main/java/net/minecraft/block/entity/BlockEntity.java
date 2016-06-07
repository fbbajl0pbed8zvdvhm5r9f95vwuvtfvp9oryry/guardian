package net.minecraft.block.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class BlockEntity {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<String, Class<? extends BlockEntity>> ID_TO_TYPE = Maps.newHashMap();
    private static final Map<Class<? extends BlockEntity>, String> TYPE_TO_ID = Maps.newHashMap();
    protected World world;
    protected BlockPos pos = BlockPos.ORIGIN;
    protected boolean removed;
    private int metadata = -1;
    protected Block block;

    private static void register(Class<? extends BlockEntity> class_, String string) {
        if (ID_TO_TYPE.containsKey(string)) {
            throw new IllegalArgumentException("Duplicate id: " + string);
        }

        ID_TO_TYPE.put(string, class_);
        TYPE_TO_ID.put(class_, string);
    }

    public World getWorld() {
        return this.world;
    }

    public void setWorld(World world) {
        this.world = world;
    }

    public boolean hasWorld() {
        return this.world != null;
    }

    public void readNbt(NbtCompound nbtCompound) {
        this.pos = new BlockPos(nbtCompound.getInt("x"), nbtCompound.getInt("y"), nbtCompound.getInt("z"));
    }

    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        return this.writeMetadata(nbtCompound);
    }

    private NbtCompound writeMetadata(NbtCompound nbtCompound) {
        String string = TYPE_TO_ID.get(this.getClass());
        if (string == null) {
            throw new RuntimeException(this.getClass() + " is missing a mapping! This is a bug!");
        }

        nbtCompound.putString("id", string);
        nbtCompound.putInt("x", this.pos.getX());
        nbtCompound.putInt("y", this.pos.getY());
        nbtCompound.putInt("z", this.pos.getZ());
        return nbtCompound;
    }

    public static BlockEntity fromNbt(World world, NbtCompound nbtCompound) {
        BlockEntity blockEntity = null;
        String string = nbtCompound.getString("id");

        try {
            Class<? extends BlockEntity> class_ = ID_TO_TYPE.get(string);
            if (class_ != null) {
                blockEntity = class_.newInstance();
            }
        } catch (Throwable throwable) {
            LOGGER.error("Failed to create block entity {}", string, throwable);
        }

        if (blockEntity != null) {
            try {
                blockEntity.load(world);
                blockEntity.readNbt(nbtCompound);
            } catch (Throwable throwable2) {
                LOGGER.error("Failed to load data for block entity {}", string, throwable2);
                blockEntity = null;
            }
        } else {
            LOGGER.warn("Skipping BlockEntity with id {}", new Object[]{string});
        }

        return blockEntity;
    }

    protected void load(World world) {
    }

    public int getBlockMetadata() {
        if (this.metadata == -1) {
            BlockState blockState = this.world.getBlockState(this.pos);
            this.metadata = blockState.getBlock().getMetadataFromState(blockState);
        }

        return this.metadata;
    }

    public void markDirty() {
        if (this.world != null) {
            BlockState blockState = this.world.getBlockState(this.pos);
            this.metadata = blockState.getBlock().getMetadataFromState(blockState);
            this.world.notifyBlockEntityChanged(this.pos, this);
            if (this.getBlock() != Blocks.AIR) {
                this.world.updateNeighborComparators(this.pos, this.getBlock());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public double squaredDistanceTo(double d, double e, double f) {
        double g = this.pos.getX() + 0.5 - d;
        double h = this.pos.getY() + 0.5 - e;
        double i = this.pos.getZ() + 0.5 - f;
        return g * g + h * h + i * i;
    }

    @Environment(EnvType.CLIENT)
    public double getSquaredViewDistance() {
        return 4096.0;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Block getBlock() {
        if (this.block == null && this.world != null) {
            this.block = this.world.getBlockState(this.pos).getBlock();
        }

        return this.block;
    }

    @Nullable
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return null;
    }

    public NbtCompound toNbt() {
        return this.writeMetadata(new NbtCompound());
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

    public boolean doEvent(int i, int j) {
        return false;
    }

    public void clearBlockCache() {
        this.block = null;
        this.metadata = -1;
    }

    public void populateCrashReport(CrashReportCategory crashReportCategory) {
        crashReportCategory.add("Name", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return BlockEntity.TYPE_TO_ID.get(BlockEntity.this.getClass()) + " // " + BlockEntity.this.getClass().getCanonicalName();
            }
        });
        if (this.world != null) {
            CrashReportCategory.addBlockDetails(crashReportCategory, this.pos, this.getBlock(), this.getBlockMetadata());
            crashReportCategory.add("Actual block type", new CrashReportDetail<String>() {
                public String call() throws Exception {
                    int i = Block.getId(BlockEntity.this.world.getBlockState(BlockEntity.this.pos).getBlock());

                    try {
                        return String.format("ID #%d (%s // %s)", i, Block.byId(i).getTranslationKey(), Block.byId(i).getClass().getCanonicalName());
                    } catch (Throwable throwable) {
                        return "ID #" + i;
                    }
                }
            });
            crashReportCategory.add("Actual block data value", new CrashReportDetail<String>() {
                public String call() throws Exception {
                    BlockState blockState = BlockEntity.this.world.getBlockState(BlockEntity.this.pos);
                    int i = blockState.getBlock().getMetadataFromState(blockState);
                    if (i < 0) {
                        return "Unknown? (Got " + i + ")";
                    }

                    String string = String.format("%4s", Integer.toBinaryString(i)).replace(" ", "0");
                    return String.format("%1$d / 0x%1$X / 0b%2$s", i, string);
                }
            });
        }
    }

    public void setPos(BlockPos blockPos) {
        if (blockPos instanceof BlockPos.Mutable || blockPos instanceof BlockPos.PooledMutable) {
            LOGGER.warn("Tried to assign a mutable BlockPos to a block entity...", new Error(blockPos.getClass().toString()));
            blockPos = new BlockPos(blockPos);
        }

        this.pos = blockPos;
    }

    public boolean requireOpForPlacingWithNbt() {
        return false;
    }

    @Nullable
    public Text getDisplayName() {
        return null;
    }

    public void rotate(BlockRotation blockRotation) {
    }

    public void mirror(BlockMirror blockMirror) {
    }

    static {
        register(FurnaceBlockEntity.class, "Furnace");
        register(ChestBlockEntity.class, "Chest");
        register(EnderChestBlockEntity.class, "EnderChest");
        register(JukeboxBlock.JukeboxBlockEntity.class, "RecordPlayer");
        register(DispenserBlockEntity.class, "Trap");
        register(DropperBlockEntity.class, "Dropper");
        register(SignBlockEntity.class, "Sign");
        register(MobSpawnerBlockEntity.class, "MobSpawner");
        register(NoteBlockBlockEntity.class, "Music");
        register(MovingBlockEntity.class, "Piston");
        register(BrewingStandBlockEntity.class, "Cauldron");
        register(EnchantingTableBlockEntity.class, "EnchantTable");
        register(EndPortalBlockEntity.class, "Airportal");
        register(BeaconBlockEntity.class, "Beacon");
        register(SkullBlockEntity.class, "Skull");
        register(DaylightDetectorBlockEntity.class, "DLDetector");
        register(HopperBlockEntity.class, "Hopper");
        register(ComparatorBlockEntity.class, "Comparator");
        register(FlowerPotBlockEntity.class, "FlowerPot");
        register(BannerBlockEntity.class, "Banner");
        register(StructureBlockEntity.class, "Structure");
        register(EndGatewayBlockEntity.class, "EndGateway");
        register(CommandBlockBlockEntity.class, "Control");
    }
}

