package net.minecraft.block.entity;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.StructureBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.StringUtils;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class StructureBlockEntity extends BlockEntity {
    private String structureName = "";
    private String author = "";
    private String structureMetadata = "";
    private BlockPos structurePos = new BlockPos(1, 1, 1);
    private BlockPos size = BlockPos.ORIGIN;
    private BlockMirror mirror = BlockMirror.NONE;
    private BlockRotation rotation = BlockRotation.NONE;
    private StructureBlockEntity.Mode mode = StructureBlockEntity.Mode.DATA;
    private boolean ignoreEntities;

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
        return nbtCompound;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.structureName = nbtCompound.getString("name");
        this.author = nbtCompound.getString("author");
        this.structureMetadata = nbtCompound.getString("metadata");
        this.structurePos = new BlockPos(nbtCompound.getInt("posX"), nbtCompound.getInt("posY"), nbtCompound.getInt("posZ"));
        this.size = new BlockPos(nbtCompound.getInt("sizeX"), nbtCompound.getInt("sizeY"), nbtCompound.getInt("sizeZ"));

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

    public void setStructureName(String string) {
        this.structureName = string;
    }

    public void setStructurePos(BlockPos blockPos) {
        this.structurePos = blockPos;
    }

    public void setSize(BlockPos blockPos) {
        this.size = blockPos;
    }

    public void setMirror(BlockMirror blockMirror) {
        this.mirror = blockMirror;
    }

    public void setRotation(BlockRotation blockRotation) {
        this.rotation = blockRotation;
    }

    public void setStructureMetadata(String string) {
        this.structureMetadata = string;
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

    public boolean findSize() {
        if (this.mode != StructureBlockEntity.Mode.SAVE) {
            return false;
        } else {
            BlockPos blockPos = this.getPos();
            int i = 128;
            BlockPos blockPos2 = new BlockPos(blockPos.getX() - 128, 0, blockPos.getZ() - 128);
            BlockPos blockPos3 = new BlockPos(blockPos.getX() + 128, 255, blockPos.getZ() + 128);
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

    public boolean isStructureAvailable() {
        if (this.mode == StructureBlockEntity.Mode.SAVE && !this.world.isClient) {
            BlockPos blockPos = this.getPos().add(this.structurePos);
            ServerWorld serverWorld = (ServerWorld)this.world;
            MinecraftServer minecraftServer = this.world.getServer();
            StructureManager structureManager = serverWorld.getStructureManager();
            StructureTemplate structureTemplate = structureManager.getStructure(minecraftServer, new Identifier(this.structureName));
            structureTemplate.fill(this.world, blockPos, this.size, !this.ignoreEntities, Blocks.BARRIER);
            structureTemplate.setAuthor(this.author);
            structureManager.save(minecraftServer, new Identifier(this.structureName));
            return true;
        } else {
            return false;
        }
    }

    public boolean loadStructure() {
        if (this.mode == StructureBlockEntity.Mode.LOAD && !this.world.isClient) {
            BlockPos blockPos = this.getPos().add(this.structurePos);
            ServerWorld serverWorld = (ServerWorld)this.world;
            MinecraftServer minecraftServer = this.world.getServer();
            StructureManager structureManager = serverWorld.getStructureManager();
            StructureTemplate structureTemplate = structureManager.getStructure(minecraftServer, new Identifier(this.structureName));
            if (!StringUtils.isStringEmpty(structureTemplate.getAuthor())) {
                this.author = structureTemplate.getAuthor();
            }

            if (!this.size.equals(structureTemplate.getSize())) {
                this.size = structureTemplate.getSize();
                return false;
            }

            BlockPos blockPos2 = structureTemplate.getSize(this.rotation);

            for (Entity entity : this.world.getEntities(null, new Box(blockPos, blockPos2.add(blockPos).add(-1, -1, -1)))) {
                this.world.removeEntityNow(entity);
            }

            StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings()
                .setMirror(this.mirror)
                .setRotation(this.rotation)
                .setIgnoreEntities(this.ignoreEntities)
                .setPos(null)
                .setIgnoredBlock(null)
                .setKeepLiquids(false);
            structureTemplate.placeInChunk(this.world, blockPos, structurePlaceSettings);
            return true;
        } else {
            return false;
        }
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
            if (i < 0 || i >= BY_ID.length) {
                i = 0;
            }

            return BY_ID[i];
        }

        static {
            for (StructureBlockEntity.Mode mode : values()) {
                BY_ID[mode.getId()] = mode;
            }
        }
    }
}

