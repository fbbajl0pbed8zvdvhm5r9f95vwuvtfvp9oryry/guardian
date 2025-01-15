package net.minecraft.world.level.block.entity;

import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ResourceLocationException;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StructureBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockRotProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class StructureBlockEntity extends BlockEntity implements BoundingBoxRenderable {
    private static final int SCAN_CORNER_BLOCKS_RANGE = 5;
    public static final int MAX_OFFSET_PER_AXIS = 48;
    public static final int MAX_SIZE_PER_AXIS = 48;
    public static final String AUTHOR_TAG = "author";
    @Nullable
    private ResourceLocation structureName;
    private String author = "";
    private String metaData = "";
    private BlockPos structurePos = new BlockPos(0, 1, 0);
    private Vec3i structureSize = Vec3i.ZERO;
    private Mirror mirror = Mirror.NONE;
    private Rotation rotation = Rotation.NONE;
    private StructureMode mode;
    private boolean ignoreEntities = true;
    private boolean strict = false;
    private boolean powered;
    private boolean showAir;
    private boolean showBoundingBox = true;
    private float integrity = 1.0F;
    private long seed;

    public StructureBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.STRUCTURE_BLOCK, blockPos, blockState);
        this.mode = blockState.getValue(StructureBlock.MODE);
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.saveAdditional(compoundTag, provider);
        compoundTag.putString("name", this.getStructureName());
        compoundTag.putString("author", this.author);
        compoundTag.putString("metadata", this.metaData);
        compoundTag.putInt("posX", this.structurePos.getX());
        compoundTag.putInt("posY", this.structurePos.getY());
        compoundTag.putInt("posZ", this.structurePos.getZ());
        compoundTag.putInt("sizeX", this.structureSize.getX());
        compoundTag.putInt("sizeY", this.structureSize.getY());
        compoundTag.putInt("sizeZ", this.structureSize.getZ());
        compoundTag.putString("rotation", this.rotation.toString());
        compoundTag.putString("mirror", this.mirror.toString());
        compoundTag.putString("mode", this.mode.toString());
        compoundTag.putBoolean("ignoreEntities", this.ignoreEntities);
        compoundTag.putBoolean("strict", this.strict);
        compoundTag.putBoolean("powered", this.powered);
        compoundTag.putBoolean("showair", this.showAir);
        compoundTag.putBoolean("showboundingbox", this.showBoundingBox);
        compoundTag.putFloat("integrity", this.integrity);
        compoundTag.putLong("seed", this.seed);
    }

    @Override
    protected void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.loadAdditional(compoundTag, provider);
        this.setStructureName(compoundTag.getString("name"));
        this.author = compoundTag.getString("author");
        this.metaData = compoundTag.getString("metadata");
        int i = Mth.clamp(compoundTag.getInt("posX"), -48, 48);
        int j = Mth.clamp(compoundTag.getInt("posY"), -48, 48);
        int k = Mth.clamp(compoundTag.getInt("posZ"), -48, 48);
        this.structurePos = new BlockPos(i, j, k);
        int l = Mth.clamp(compoundTag.getInt("sizeX"), 0, 48);
        int m = Mth.clamp(compoundTag.getInt("sizeY"), 0, 48);
        int n = Mth.clamp(compoundTag.getInt("sizeZ"), 0, 48);
        this.structureSize = new Vec3i(l, m, n);

        try {
            this.rotation = Rotation.valueOf(compoundTag.getString("rotation"));
        } catch (IllegalArgumentException illegalArgumentException) {
            this.rotation = Rotation.NONE;
        }

        try {
            this.mirror = Mirror.valueOf(compoundTag.getString("mirror"));
        } catch (IllegalArgumentException illegalArgumentException2) {
            this.mirror = Mirror.NONE;
        }

        try {
            this.mode = StructureMode.valueOf(compoundTag.getString("mode"));
        } catch (IllegalArgumentException illegalArgumentException3) {
            this.mode = StructureMode.DATA;
        }

        this.ignoreEntities = compoundTag.getBoolean("ignoreEntities");
        this.strict = compoundTag.getBoolean("strict");
        this.powered = compoundTag.getBoolean("powered");
        this.showAir = compoundTag.getBoolean("showair");
        this.showBoundingBox = compoundTag.getBoolean("showboundingbox");
        if (compoundTag.contains("integrity")) {
            this.integrity = compoundTag.getFloat("integrity");
        } else {
            this.integrity = 1.0F;
        }

        this.seed = compoundTag.getLong("seed");
        this.updateBlockState();
    }

    private void updateBlockState() {
        if (this.level != null) {
            BlockPos blockPos = this.getBlockPos();
            BlockState blockState = this.level.getBlockState(blockPos);
            if (blockState.is(Blocks.STRUCTURE_BLOCK)) {
                this.level.setBlock(blockPos, blockState.setValue(StructureBlock.MODE, this.mode), 2);
            }
        }
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveCustomOnly(provider);
    }

    public boolean usedBy(Player player) {
        if (!player.canUseGameMasterBlocks()) {
            return false;
        }

        if (player.getCommandSenderWorld().isClientSide) {
            player.openStructureBlock(this);
        }

        return true;
    }

    public String getStructureName() {
        return this.structureName == null ? "" : this.structureName.toString();
    }

    public boolean hasStructureName() {
        return this.structureName != null;
    }

    public void setStructureName(@Nullable String string) {
        this.setStructureName(StringUtil.isNullOrEmpty(string) ? null : ResourceLocation.tryParse(string));
    }

    public void setStructureName(@Nullable ResourceLocation resourceLocation) {
        this.structureName = resourceLocation;
    }

    public void createdBy(LivingEntity livingEntity) {
        this.author = livingEntity.getName().getString();
    }

    public BlockPos getStructurePos() {
        return this.structurePos;
    }

    public void setStructurePos(BlockPos blockPos) {
        this.structurePos = blockPos;
    }

    public Vec3i getStructureSize() {
        return this.structureSize;
    }

    public void setStructureSize(Vec3i vec3i) {
        this.structureSize = vec3i;
    }

    public Mirror getMirror() {
        return this.mirror;
    }

    public void setMirror(Mirror mirror) {
        this.mirror = mirror;
    }

    public Rotation getRotation() {
        return this.rotation;
    }

    public void setRotation(Rotation rotation) {
        this.rotation = rotation;
    }

    public String getMetaData() {
        return this.metaData;
    }

    public void setMetaData(String string) {
        this.metaData = string;
    }

    public StructureMode getMode() {
        return this.mode;
    }

    public void setMode(StructureMode structureMode) {
        this.mode = structureMode;
        BlockState blockState = this.level.getBlockState(this.getBlockPos());
        if (blockState.is(Blocks.STRUCTURE_BLOCK)) {
            this.level.setBlock(this.getBlockPos(), blockState.setValue(StructureBlock.MODE, structureMode), 2);
        }
    }

    public boolean isIgnoreEntities() {
        return this.ignoreEntities;
    }

    public boolean isStrict() {
        return this.strict;
    }

    public void setIgnoreEntities(boolean bl) {
        this.ignoreEntities = bl;
    }

    public void setStrict(boolean bl) {
        this.strict = bl;
    }

    public float getIntegrity() {
        return this.integrity;
    }

    public void setIntegrity(float f) {
        this.integrity = f;
    }

    public long getSeed() {
        return this.seed;
    }

    public void setSeed(long l) {
        this.seed = l;
    }

    public boolean detectSize() {
        if (this.mode != StructureMode.SAVE) {
            return false;
        }

        BlockPos blockPos = this.getBlockPos();
        int i = 80;
        BlockPos blockPos2 = new BlockPos(blockPos.getX() - 80, this.level.getMinY(), blockPos.getZ() - 80);
        BlockPos blockPos3 = new BlockPos(blockPos.getX() + 80, this.level.getMaxY(), blockPos.getZ() + 80);
        Stream<BlockPos> stream = this.getRelatedCorners(blockPos2, blockPos3);
        return calculateEnclosingBoundingBox(blockPos, stream)
            .filter(
                boundingBox -> {
                    int ix = boundingBox.maxX() - boundingBox.minX();
                    int j = boundingBox.maxY() - boundingBox.minY();
                    int k = boundingBox.maxZ() - boundingBox.minZ();
                    if (ix > 1 && j > 1 && k > 1) {
                        this.structurePos = new BlockPos(
                            boundingBox.minX() - blockPos.getX() + 1, boundingBox.minY() - blockPos.getY() + 1, boundingBox.minZ() - blockPos.getZ() + 1
                        );
                        this.structureSize = new Vec3i(ix - 1, j - 1, k - 1);
                        this.setChanged();
                        BlockState blockState = this.level.getBlockState(blockPos);
                        this.level.sendBlockUpdated(blockPos, blockState, blockState, 3);
                        return true;
                    } else {
                        return false;
                    }
                }
            )
            .isPresent();
    }

    private Stream<BlockPos> getRelatedCorners(BlockPos blockPos, BlockPos blockPos2) {
        return BlockPos.betweenClosedStream(blockPos, blockPos2)
            .filter(blockPosx -> this.level.getBlockState(blockPosx).is(Blocks.STRUCTURE_BLOCK))
            .map(this.level::getBlockEntity)
            .filter(blockEntity -> blockEntity instanceof StructureBlockEntity)
            .map(blockEntity -> (StructureBlockEntity)blockEntity)
            .filter(
                structureBlockEntity -> structureBlockEntity.mode == StructureMode.CORNER
                    && Objects.equals(this.structureName, structureBlockEntity.structureName)
            )
            .map(BlockEntity::getBlockPos);
    }

    private static Optional<BoundingBox> calculateEnclosingBoundingBox(BlockPos blockPos, Stream<BlockPos> stream) {
        Iterator<BlockPos> iterator = stream.iterator();
        if (!iterator.hasNext()) {
            return Optional.empty();
        }

        BlockPos blockPos2 = iterator.next();
        BoundingBox boundingBox = new BoundingBox(blockPos2);
        if (iterator.hasNext()) {
            iterator.forEachRemaining(boundingBox::encapsulate);
        } else {
            boundingBox.encapsulate(blockPos);
        }

        return Optional.of(boundingBox);
    }

    public boolean saveStructure() {
        return this.mode != StructureMode.SAVE ? false : this.saveStructure(true);
    }

    public boolean saveStructure(boolean bl) {
        if (this.structureName != null && this.level instanceof ServerLevel serverLevel) {
            BlockPos blockPos = this.getBlockPos().offset(this.structurePos);
            return saveStructure(serverLevel, this.structureName, blockPos, this.structureSize, this.ignoreEntities, this.author, bl);
        } else {
            return false;
        }
    }

    public static boolean saveStructure(
        ServerLevel serverLevel, ResourceLocation resourceLocation, BlockPos blockPos, Vec3i vec3i, boolean bl, String string, boolean bl2
    ) {
        StructureTemplateManager structureTemplateManager = serverLevel.getStructureManager();

        StructureTemplate structureTemplate;
        try {
            structureTemplate = structureTemplateManager.getOrCreate(resourceLocation);
        } catch (ResourceLocationException resourceLocationException) {
            return false;
        }

        structureTemplate.fillFromWorld(serverLevel, blockPos, vec3i, !bl, Blocks.STRUCTURE_VOID);
        structureTemplate.setAuthor(string);
        if (bl2) {
            try {
                return structureTemplateManager.save(resourceLocation);
            } catch (ResourceLocationException resourceLocationException2) {
                return false;
            }
        } else {
            return true;
        }
    }

    public static RandomSource createRandom(long l) {
        return l == 0L ? RandomSource.create(Util.getMillis()) : RandomSource.create(l);
    }

    public boolean placeStructureIfSameSize(ServerLevel serverLevel) {
        if (this.mode == StructureMode.LOAD && this.structureName != null) {
            StructureTemplate structureTemplate = serverLevel.getStructureManager().get(this.structureName).orElse(null);
            if (structureTemplate == null) {
                return false;
            } else if (structureTemplate.getSize().equals(this.structureSize)) {
                this.placeStructure(serverLevel, structureTemplate);
                return true;
            } else {
                this.loadStructureInfo(structureTemplate);
                return false;
            }
        } else {
            return false;
        }
    }

    public boolean loadStructureInfo(ServerLevel serverLevel) {
        StructureTemplate structureTemplate = this.getStructureTemplate(serverLevel);
        if (structureTemplate == null) {
            return false;
        }

        this.loadStructureInfo(structureTemplate);
        return true;
    }

    private void loadStructureInfo(StructureTemplate structureTemplate) {
        this.author = !StringUtil.isNullOrEmpty(structureTemplate.getAuthor()) ? structureTemplate.getAuthor() : "";
        this.structureSize = structureTemplate.getSize();
        this.setChanged();
    }

    public void placeStructure(ServerLevel serverLevel) {
        StructureTemplate structureTemplate = this.getStructureTemplate(serverLevel);
        if (structureTemplate != null) {
            this.placeStructure(serverLevel, structureTemplate);
        }
    }

    @Nullable
    private StructureTemplate getStructureTemplate(ServerLevel serverLevel) {
        return this.structureName == null ? null : serverLevel.getStructureManager().get(this.structureName).orElse(null);
    }

    private void placeStructure(ServerLevel serverLevel, StructureTemplate structureTemplate) {
        this.loadStructureInfo(structureTemplate);
        StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings()
            .setMirror(this.mirror)
            .setRotation(this.rotation)
            .setIgnoreEntities(this.ignoreEntities)
            .setKnownShape(this.strict);
        if (this.integrity < 1.0F) {
            structurePlaceSettings.clearProcessors()
                .addProcessor(new BlockRotProcessor(Mth.clamp(this.integrity, 0.0F, 1.0F)))
                .setRandom(createRandom(this.seed));
        }

        BlockPos blockPos = this.getBlockPos().offset(this.structurePos);
        structureTemplate.placeInWorld(serverLevel, blockPos, blockPos, structurePlaceSettings, createRandom(this.seed), 2 | (this.strict ? 304 : 0));
    }

    public void unloadStructure() {
        if (this.structureName != null) {
            ServerLevel serverLevel = (ServerLevel)this.level;
            StructureTemplateManager structureTemplateManager = serverLevel.getStructureManager();
            structureTemplateManager.remove(this.structureName);
        }
    }

    public boolean isStructureLoadable() {
        if (this.mode == StructureMode.LOAD && !this.level.isClientSide && this.structureName != null) {
            ServerLevel serverLevel = (ServerLevel)this.level;
            StructureTemplateManager structureTemplateManager = serverLevel.getStructureManager();

            try {
                return structureTemplateManager.get(this.structureName).isPresent();
            } catch (ResourceLocationException resourceLocationException) {
                return false;
            }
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

    public boolean getShowAir() {
        return this.showAir;
    }

    public void setShowAir(boolean bl) {
        this.showAir = bl;
    }

    public boolean getShowBoundingBox() {
        return this.showBoundingBox;
    }

    public void setShowBoundingBox(boolean bl) {
        this.showBoundingBox = bl;
    }

    @Override
    public BoundingBoxRenderable.Mode renderMode() {
        if (this.mode != StructureMode.SAVE && this.mode != StructureMode.LOAD) {
            return BoundingBoxRenderable.Mode.NONE;
        } else if (this.mode == StructureMode.SAVE && this.showAir) {
            return BoundingBoxRenderable.Mode.BOX_AND_INVISIBLE_BLOCKS;
        } else {
            return this.mode != StructureMode.SAVE && !this.showBoundingBox ? BoundingBoxRenderable.Mode.NONE : BoundingBoxRenderable.Mode.BOX;
        }
    }

    @Override
    public BoundingBoxRenderable.RenderableBox getRenderableBox() {
        BlockPos blockPos = this.getStructurePos();
        Vec3i vec3i = this.getStructureSize();
        int i = blockPos.getX();
        int j = blockPos.getZ();
        int k = blockPos.getY();
        int l = k + vec3i.getY();
        int m;
        int n;
        switch (this.mirror) {
            case LEFT_RIGHT:
                m = vec3i.getX();
                n = -vec3i.getZ();
                break;
            case FRONT_BACK:
                m = -vec3i.getX();
                n = vec3i.getZ();
                break;
            default:
                m = vec3i.getX();
                n = vec3i.getZ();
        }

        int eb;
        int fb;
        int gb;
        int hb;
        switch (this.rotation) {
            case CLOCKWISE_90:
                eb = n < 0 ? i : i + 1;
                fb = m < 0 ? j + 1 : j;
                gb = eb - n;
                hb = fb + m;
                break;
            case CLOCKWISE_180:
                eb = m < 0 ? i : i + 1;
                fb = n < 0 ? j : j + 1;
                gb = eb - m;
                hb = fb - n;
                break;
            case COUNTERCLOCKWISE_90:
                eb = n < 0 ? i + 1 : i;
                fb = m < 0 ? j : j + 1;
                gb = eb + n;
                hb = fb - m;
                break;
            default:
                eb = m < 0 ? i + 1 : i;
                fb = n < 0 ? j + 1 : j;
                gb = eb + m;
                hb = fb + n;
        }

        return BoundingBoxRenderable.RenderableBox.fromCorners(eb, k, fb, gb, l, hb);
    }

    public enum UpdateType {
        UPDATE_DATA,
        SAVE_AREA,
        LOAD_AREA,
        SCAN_AREA;
    }
}

