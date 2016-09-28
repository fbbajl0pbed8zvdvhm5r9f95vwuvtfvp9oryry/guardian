package net.minecraft.block.entity;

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
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.IdRegistry;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class BlockEntity {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final IdRegistry<Identifier, Class<? extends BlockEntity>> REGISTRY = new IdRegistry<>();
    protected World world;
    protected BlockPos pos = BlockPos.ORIGIN;
    protected boolean removed;
    private int metadata = -1;
    protected Block block;

    private static void register(String string, Class<? extends BlockEntity> class_) {
        REGISTRY.put(new Identifier(string), class_);
    }

    @Nullable
    public static Identifier getKey(Class<? extends BlockEntity> class_) {
        return REGISTRY.getKey(class_);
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
        Identifier identifier = REGISTRY.getKey((Class<? extends BlockEntity>)this.getClass());
        if (identifier == null) {
            throw new RuntimeException(this.getClass() + " is missing a mapping! This is a bug!");
        }

        nbtCompound.putString("id", identifier.toString());
        nbtCompound.putInt("x", this.pos.getX());
        nbtCompound.putInt("y", this.pos.getY());
        nbtCompound.putInt("z", this.pos.getZ());
        return nbtCompound;
    }

    @Nullable
    public static BlockEntity fromNbt(World world, NbtCompound nbtCompound) {
        BlockEntity blockEntity = null;
        String string = nbtCompound.getString("id");

        try {
            Class<? extends BlockEntity> class_ = REGISTRY.get(new Identifier(string));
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
        crashReportCategory.add(
            "Name",
            new CrashReportDetail<String>() {
                public String call() throws Exception {
                    return BlockEntity.REGISTRY.getKey((Class<? extends BlockEntity>)BlockEntity.this.getClass())
                        + " // "
                        + BlockEntity.this.getClass().getCanonicalName();
                }
            }
        );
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
        register("furnace", FurnaceBlockEntity.class);
        register("chest", ChestBlockEntity.class);
        register("ender_chest", EnderChestBlockEntity.class);
        register("jukebox", JukeboxBlock.JukeboxBlockEntity.class);
        register("dispenser", DispenserBlockEntity.class);
        register("dropper", DropperBlockEntity.class);
        register("sign", SignBlockEntity.class);
        register("mob_spawner", MobSpawnerBlockEntity.class);
        register("noteblock", NoteBlockBlockEntity.class);
        register("piston", MovingBlockEntity.class);
        register("brewing_stand", BrewingStandBlockEntity.class);
        register("enchanting_table", EnchantingTableBlockEntity.class);
        register("end_portal", EndPortalBlockEntity.class);
        register("beacon", BeaconBlockEntity.class);
        register("skull", SkullBlockEntity.class);
        register("daylight_detector", DaylightDetectorBlockEntity.class);
        register("hopper", HopperBlockEntity.class);
        register("comparator", ComparatorBlockEntity.class);
        register("flower_pot", FlowerPotBlockEntity.class);
        register("banner", BannerBlockEntity.class);
        register("structure_block", StructureBlockEntity.class);
        register("end_gateway", EndGatewayBlockEntity.class);
        register("command_block", CommandBlockBlockEntity.class);
        register("shulker_box", ShulkerBoxBlockEntity.class);
    }
}

