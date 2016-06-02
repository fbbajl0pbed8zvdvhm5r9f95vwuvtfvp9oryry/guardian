package net.minecraft.block.entity;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import io.netty.buffer.ByteBuf;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.StructureBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class StructureBlockEntity extends BlockEntity {
    private String structureName = "";
    private String author = "";
    private String structureMetadata = "";
    private BlockPos structurePos = new BlockPos(0, 1, 0);
    private BlockPos size = BlockPos.ORIGIN;
    private BlockMirror mirror = BlockMirror.NONE;
    private BlockRotation rotation = BlockRotation.NONE;
    private StructureBlockEntity.Mode mode = StructureBlockEntity.Mode.DATA;
    private boolean ignoreEntities = true;
    private boolean powered;
    private boolean showAir;
    private boolean showBoundingBox = true;
    private float integrity = 1.0F;
    private long seed = 0L;

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putString("name", this.structureName);
        nbtCompound.putString("author", this.author);
        nbtCompound.putString("metadata", this.structureMetadata);
        nbtCompound.putInt("posX", this.structurePos.getX());
        nbtCompound.putInt("posY", this.structurePos.getY());
        nbtCompound.putInt("posZ", this.structurePos.getZ());
        nbtCompound.putInt("sizeX", this.size.getX());
        nbtCompound.putInt("sizeY", this.size.getY());
        nbtCompound.putInt("sizeZ", this.size.getZ());
        nbtCompound.putString("rotation", this.rotation.toString());
        nbtCompound.putString("mirror", this.mirror.toString());
        nbtCompound.putString("mode", this.mode.toString());
        nbtCompound.putBoolean("ignoreEntities", this.ignoreEntities);
        nbtCompound.putBoolean("powered", this.powered);
        nbtCompound.putBoolean("showair", this.showAir);
        nbtCompound.putBoolean("showboundingbox", this.showBoundingBox);
        nbtCompound.putFloat("integrity", this.integrity);
        nbtCompound.putLong("seed", this.seed);
        return nbtCompound;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.setStructureName(nbtCompound.getString("name"));
        this.author = nbtCompound.getString("author");
        this.structureMetadata = nbtCompound.getString("metadata");
        int i = MathHelper.clamp(nbtCompound.getInt("posX"), -32, 32);
        int j = MathHelper.clamp(nbtCompound.getInt("posY"), -32, 32);
        int k = MathHelper.clamp(nbtCompound.getInt("posZ"), -32, 32);
        this.structurePos = new BlockPos(i, j, k);
        int l = MathHelper.clamp(nbtCompound.getInt("sizeX"), 0, 32);
        int m = MathHelper.clamp(nbtCompound.getInt("sizeY"), 0, 32);
        int n = MathHelper.clamp(nbtCompound.getInt("sizeZ"), 0, 32);
        this.size = new BlockPos(l, m, n);

        try {
            this.rotation = BlockRotation.valueOf(nbtCompound.getString("rotation"));
        } catch (IllegalArgumentException illegalArgumentException) {
            this.rotation = BlockRotation.NONE;
        }

        try {
            this.mirror = BlockMirror.valueOf(nbtCompound.getString("mirror"));
        } catch (IllegalArgumentException illegalArgumentException2) {
            this.mirror = BlockMirror.NONE;
        }

        try {
            this.mode = StructureBlockEntity.Mode.valueOf(nbtCompound.getString("mode"));
        } catch (IllegalArgumentException illegalArgumentException3) {
            this.mode = StructureBlockEntity.Mode.DATA;
        }

        this.ignoreEntities = nbtCompound.getBoolean("ignoreEntities");
        this.powered = nbtCompound.getBoolean("powered");
        this.showAir = nbtCompound.getBoolean("showair");
        this.showBoundingBox = nbtCompound.getBoolean("showboundingbox");
        if (nbtCompound.contains("integrity")) {
            this.integrity = nbtCompound.getFloat("integrity");
        } else {
            this.integrity = 1.0F;
        }

        this.seed = nbtCompound.getLong("seed");
        this.updateState();
    }

    private void updateState() {
        if (this.world != null) {
            BlockPos blockPos = this.getPos();
            BlockState blockState = this.world.getBlockState(blockPos);
            if (blockState.getBlock() == Blocks.STRUCTURE_BLOCK) {
                this.world.setBlockState(blockPos, blockState.set(StructureBlock.MODE, this.mode), 2);
            }
        }
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return new BlockEntityUpdateS2CPacket(this.pos, 7, this.toNbt());
    }

    @Override
    public NbtCompound toNbt() {
        return this.writeNbt(new NbtCompound());
    }

    public boolean use(PlayerEntity playerEntity) {
        if (!playerEntity.canUseMasterBlocks()) {
            return false;
        }

        if (playerEntity.getCommandSourceWorld().isClient) {
            playerEntity.openStructureBlockMenu(this);
        }

        return true;
    }

    public String getName() {
        return this.structureName;
    }

    public void setStructureName(String string) {
        String string2 = string;

        for (char c : SharedConstants.INVALID_STRUCTURE_FILE_CHARS) {
            string2 = string2.replace(c, '_');
        }

        this.structureName = string2;
    }

    public void setAuthor(LivingEntity livingEntity) {
        if (!StringUtils.isStringEmpty(livingEntity.getName())) {
            this.author = livingEntity.getName();
        }
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getStructurePos() {
        return this.structurePos;
    }

    public void setStructurePos(BlockPos blockPos) {
        this.structurePos = blockPos;
    }

    public void setSize(BlockPos blockPos) {
        this.size = blockPos;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getSize() {
        return this.size;
    }

    @Environment(EnvType.CLIENT)
    public BlockMirror getMirror() {
        return this.mirror;
    }

    public void setMirror(BlockMirror blockMirror) {
        this.mirror = blockMirror;
    }

    public void setRotation(BlockRotation blockRotation) {
        this.rotation = blockRotation;
    }

    @Environment(EnvType.CLIENT)
    public BlockRotation getRotation() {
        return this.rotation;
    }

    @Environment(EnvType.CLIENT)
    public String getStructureMetadata() {
        return this.structureMetadata;
    }

    public void setStructureMetadata(String string) {
        this.structureMetadata = string;
    }

    public StructureBlockEntity.Mode getMode() {
        return this.mode;
    }

    public void setMode(StructureBlockEntity.Mode mode) {
        this.mode = mode;
        BlockState blockState = this.world.getBlockState(this.getPos());
        if (blockState.getBlock() == Blocks.STRUCTURE_BLOCK) {
            this.world.setBlockState(this.getPos(), blockState.set(StructureBlock.MODE, mode), 2);
        }
    }

    public void setIgnoreEntities(boolean bl) {
        this.ignoreEntities = bl;
    }

    @Environment(EnvType.CLIENT)
    public void cycleMode() {
        switch (this.getMode()) {
            case SAVE:
                this.setMode(StructureBlockEntity.Mode.LOAD);
                break;
            case LOAD:
                this.setMode(StructureBlockEntity.Mode.CORNER);
                break;
            case CORNER:
                this.setMode(StructureBlockEntity.Mode.DATA);
                break;
            case DATA:
                this.setMode(StructureBlockEntity.Mode.SAVE);
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean ignoreEntities() {
        return this.ignoreEntities;
    }

    @Environment(EnvType.CLIENT)
    public float getIntegrity() {
        return this.integrity;
    }

    public void setIntegrity(float f) {
        this.integrity = f;
    }

    public void setSeed(long l) {
        this.seed = l;
    }

    @Environment(EnvType.CLIENT)
    public long getSeed() {
        return this.seed;
    }

    public boolean findSize() {
        if (this.mode != StructureBlockEntity.Mode.SAVE) {
            return false;
        } else {
            BlockPos blockPos = this.getPos();
            int i = 80;
            BlockPos blockPos2 = new BlockPos(blockPos.getX() - 80, 0, blockPos.getZ() - 80);
            BlockPos blockPos3 = new BlockPos(blockPos.getX() + 80, 255, blockPos.getZ() + 80);
            List<StructureBlockEntity> list = this.findCorners(blockPos2, blockPos3);
            List<StructureBlockEntity> list2 = this.filterCorners(list);
            if (list2.size() < 1) {
                return false;
            } else {
                StructureBox structureBox = this.findStructureBox(blockPos, list2);
                if (structureBox.maxX - structureBox.minX > 1 && structureBox.maxY - structureBox.minY > 1 && structureBox.maxZ - structureBox.minZ > 1) {
                    this.structurePos = new BlockPos(
                        structureBox.minX - blockPos.getX() + 1, structureBox.minY - blockPos.getY() + 1, structureBox.minZ - blockPos.getZ() + 1
                    );
                    this.size = new BlockPos(
                        structureBox.maxX - structureBox.minX - 1, structureBox.maxY - structureBox.minY - 1, structureBox.maxZ - structureBox.minZ - 1
                    );
                    this.markDirty();
                    BlockState blockState = this.world.getBlockState(blockPos);
                    this.world.notifyBlockChanged(blockPos, blockState, blockState, 3);
                    return true;
                } else {
                    return false;
                }
            }
        }
    }

    private List<StructureBlockEntity> filterCorners(List<StructureBlockEntity> list) {
        Iterable<StructureBlockEntity> iterable = Iterables.filter(
            list,
            new Predicate<StructureBlockEntity>() {
                public boolean apply(@Nullable StructureBlockEntity structureBlockEntity) {
                    return structureBlockEntity.mode == StructureBlockEntity.Mode.CORNER
                        && StructureBlockEntity.this.structureName.equals(structureBlockEntity.structureName);
                }
            }
        );
        return Lists.newArrayList(iterable);
    }

    private List<StructureBlockEntity> findCorners(BlockPos blockPos, BlockPos blockPos2) {
        List<StructureBlockEntity> list = Lists.newArrayList();

        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos, blockPos2)) {
            BlockState blockState = this.world.getBlockState(mutable);
            if (blockState.getBlock() == Blocks.STRUCTURE_BLOCK) {
                BlockEntity blockEntity = this.world.getBlockEntity(mutable);
                if (blockEntity != null && blockEntity instanceof StructureBlockEntity) {
                    list.add((StructureBlockEntity)blockEntity);
                }
            }
        }

        return list;
    }

    private StructureBox findStructureBox(BlockPos blockPos, List<StructureBlockEntity> list) {
        StructureBox structureBox;
        if (list.size() > 1) {
            BlockPos blockPos2 = list.get(0).getPos();
            structureBox = new StructureBox(blockPos2, blockPos2);
        } else {
            structureBox = new StructureBox(blockPos, blockPos);
        }

        for (StructureBlockEntity structureBlockEntity : list) {
            BlockPos blockPos3 = structureBlockEntity.getPos();
            if (blockPos3.getX() < structureBox.minX) {
                structureBox.minX = blockPos3.getX();
            } else if (blockPos3.getX() > structureBox.maxX) {
                structureBox.maxX = blockPos3.getX();
            }

            if (blockPos3.getY() < structureBox.minY) {
                structureBox.minY = blockPos3.getY();
            } else if (blockPos3.getY() > structureBox.maxY) {
                structureBox.maxY = blockPos3.getY();
            }

            if (blockPos3.getZ() < structureBox.minZ) {
                structureBox.minZ = blockPos3.getZ();
            } else if (blockPos3.getZ() > structureBox.maxZ) {
                structureBox.maxZ = blockPos3.getZ();
            }
        }

        return structureBox;
    }

    @Environment(EnvType.CLIENT)
    public void serialize(ByteBuf byteBuf) {
        byteBuf.writeInt(this.pos.getX());
        byteBuf.writeInt(this.pos.getY());
        byteBuf.writeInt(this.pos.getZ());
    }

    public boolean saveStructure() {
        return this.saveStructure(true);
    }

    public boolean saveStructure(boolean bl) {
        if (this.mode == StructureBlockEntity.Mode.SAVE && !this.world.isClient && !StringUtils.isStringEmpty(this.structureName)) {
            BlockPos blockPos = this.getPos().add(this.structurePos);
            ServerWorld serverWorld = (ServerWorld)this.world;
            MinecraftServer minecraftServer = this.world.getServer();
            StructureManager structureManager = serverWorld.getStructureManager();
            StructureTemplate structureTemplate = structureManager.getOrCreate(minecraftServer, new Identifier(this.structureName));
            structureTemplate.fill(this.world, blockPos, this.size, !this.ignoreEntities, Blocks.STRUCTURE_VOID);
            structureTemplate.setAuthor(this.author);
            return !bl || structureManager.save(minecraftServer, new Identifier(this.structureName));
        } else {
            return false;
        }
    }

    public boolean loadStructure() {
        return this.loadStructure(true);
    }

    public boolean loadStructure(boolean bl) {
        if (this.mode == StructureBlockEntity.Mode.LOAD && !this.world.isClient && !StringUtils.isStringEmpty(this.structureName)) {
            BlockPos blockPos = this.getPos();
            BlockPos blockPos2 = blockPos.add(this.structurePos);
            ServerWorld serverWorld = (ServerWorld)this.world;
            MinecraftServer minecraftServer = this.world.getServer();
            StructureManager structureManager = serverWorld.getStructureManager();
            StructureTemplate structureTemplate = structureManager.getStructure(minecraftServer, new Identifier(this.structureName));
            if (structureTemplate == null) {
                return false;
            }

            if (!StringUtils.isStringEmpty(structureTemplate.getAuthor())) {
                this.author = structureTemplate.getAuthor();
            }

            BlockPos blockPos3 = structureTemplate.getSize();
            boolean bl2 = this.size.equals(blockPos3);
            if (!bl2) {
                this.size = blockPos3;
                this.markDirty();
                BlockState blockState = this.world.getBlockState(blockPos);
                this.world.notifyBlockChanged(blockPos, blockState, blockState, 3);
            }

            if (bl && !bl2) {
                return false;
            }

            StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings()
                .setMirror(this.mirror)
                .setRotation(this.rotation)
                .setIgnoreEntities(this.ignoreEntities)
                .setPos(null)
                .setIgnoredBlock(null)
                .setKeepLiquids(false);
            if (this.integrity < 1.0F) {
                structurePlaceSettings.setIntegrity(MathHelper.clamp(this.integrity, 0.0F, 1.0F)).setSeed(this.seed);
            }

            structureTemplate.placeInChunk(this.world, blockPos2, structurePlaceSettings);
            return true;
        } else {
            return false;
        }
    }

    public void unloadStructure() {
        ServerWorld serverWorld = (ServerWorld)this.world;
        StructureManager structureManager = serverWorld.getStructureManager();
        structureManager.remove(new Identifier(this.structureName));
    }

    public boolean isStructureAvailable() {
        if (this.mode == StructureBlockEntity.Mode.LOAD && !this.world.isClient) {
            ServerWorld serverWorld = (ServerWorld)this.world;
            MinecraftServer minecraftServer = this.world.getServer();
            StructureManager structureManager = serverWorld.getStructureManager();
            return structureManager.getStructure(minecraftServer, new Identifier(this.structureName)) != null;
        } else {
            return false;
        }
    }

    public boolean isPowered() {
        return this.powered;
    }

    public void setPowered(boolean bl) {
        this.powered = bl;
    }

    @Environment(EnvType.CLIENT)
    public boolean showAir() {
        return this.showAir;
    }

    public void setShowAir(boolean bl) {
        this.showAir = bl;
    }

    public void setShowBoundingBox(boolean bl) {
        this.showBoundingBox = bl;
    }

    @Environment(EnvType.CLIENT)
    public boolean showBoundingBox() {
        return this.showBoundingBox;
    }

    @Nullable
    @Override
    public Text getDisplayName() {
        return new TranslatableText(
            "structure_block.hover." + this.mode.name, this.mode == StructureBlockEntity.Mode.DATA ? this.structureMetadata : this.structureName
        );
    }

    public enum Mode implements StringSerializable {
        SAVE("save", 0),
        LOAD("load", 1),
        CORNER("corner", 2),
        DATA("data", 3);

        private static final StructureBlockEntity.Mode[] BY_ID = new StructureBlockEntity.Mode[values().length];
        private final String name;
        private final int id;

        Mode(String string, int i) {
            this.name = string;
            this.id = i;
        }

        @Override
        public String serializeToString() {
            return this.name;
        }

        public int getId() {
            return this.id;
        }

        public static StructureBlockEntity.Mode byId(int i) {
            return i >= 0 && i < BY_ID.length ? BY_ID[i] : BY_ID[0];
        }

        static {
            for (StructureBlockEntity.Mode mode : values()) {
                BY_ID[mode.getId()] = mode;
            }
        }
    }
}

