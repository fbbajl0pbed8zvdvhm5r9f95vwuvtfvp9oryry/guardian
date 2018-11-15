package net.minecraft.world.gen.structure.template;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.structure.StructureBox;

public class StructurePlaceSettings {
    private BlockMirror mirror = BlockMirror.NONE;
    private BlockRotation rotation = BlockRotation.NONE;
    private BlockPos pivot = new BlockPos(0, 0, 0);
    private boolean ignoreEntities;
    @Nullable
    private Block ignoredBlock;
    @Nullable
    private ChunkPos pos;
    @Nullable
    private StructureBox box;
    private boolean removeStructureBlocks = true;
    private boolean keepLiquids = true;
    @Nullable
    private Random random;
    @Nullable
    private Long seed;
    @Nullable
    private Integer preferredPalette;
    private int palette;
    private List<StructureProcessor> f_67107768 = Lists.newArrayList();
    private boolean f_69797843;

    public StructurePlaceSettings copy() {
        StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings();
        structurePlaceSettings.mirror = this.mirror;
        structurePlaceSettings.rotation = this.rotation;
        structurePlaceSettings.pivot = this.pivot;
        structurePlaceSettings.ignoreEntities = this.ignoreEntities;
        structurePlaceSettings.ignoredBlock = this.ignoredBlock;
        structurePlaceSettings.pos = this.pos;
        structurePlaceSettings.box = this.box;
        structurePlaceSettings.removeStructureBlocks = this.removeStructureBlocks;
        structurePlaceSettings.keepLiquids = this.keepLiquids;
        structurePlaceSettings.random = this.random;
        structurePlaceSettings.seed = this.seed;
        structurePlaceSettings.preferredPalette = this.preferredPalette;
        structurePlaceSettings.palette = this.palette;
        structurePlaceSettings.f_67107768 = this.f_67107768;
        structurePlaceSettings.f_69797843 = this.f_69797843;
        return structurePlaceSettings;
    }

    public StructurePlaceSettings setMirror(BlockMirror blockMirror) {
        this.mirror = blockMirror;
        return this;
    }

    public StructurePlaceSettings setRotation(BlockRotation blockRotation) {
        this.rotation = blockRotation;
        return this;
    }

    public StructurePlaceSettings setPivot(BlockPos blockPos) {
        this.pivot = blockPos;
        return this;
    }

    public StructurePlaceSettings setIgnoreEntities(boolean bl) {
        this.ignoreEntities = bl;
        return this;
    }

    public StructurePlaceSettings setIgnoredBlock(Block block) {
        this.ignoredBlock = block;
        return this;
    }

    public StructurePlaceSettings setPos(ChunkPos chunkPos) {
        this.pos = chunkPos;
        return this;
    }

    public StructurePlaceSettings setBox(StructureBox structureBox) {
        this.box = structureBox;
        return this;
    }

    public StructurePlaceSettings setSeed(@Nullable Long long_) {
        this.seed = long_;
        return this;
    }

    public StructurePlaceSettings setRandom(@Nullable Random random) {
        this.random = random;
        return this;
    }

    public StructurePlaceSettings m_48218271() {
        this.f_67107768.clear();
        return this;
    }

    public StructurePlaceSettings m_70285938(StructureProcessor structureProcessor) {
        this.f_67107768.add(structureProcessor);
        return this;
    }

    public BlockMirror getMirror() {
        return this.mirror;
    }

    public StructurePlaceSettings setKeepLiquids(boolean bl) {
        this.removeStructureBlocks = bl;
        return this;
    }

    public BlockRotation getRotation() {
        return this.rotation;
    }

    public BlockPos getPivot() {
        return this.pivot;
    }

    public Random getRandom(@Nullable BlockPos blockPos) {
        if (this.random != null) {
            return this.random;
        } else if (this.seed != null) {
            return this.seed == 0L ? new Random(Utils.getTimeMillis()) : new Random(this.seed);
        } else {
            return blockPos == null ? new Random(Utils.getTimeMillis()) : WorldGenRandom.seedSlimeChunk(blockPos.getX(), blockPos.getZ(), 0L, 987234911L);
        }
    }

    public boolean ignoreEntities() {
        return this.ignoreEntities;
    }

    @Nullable
    public Block getIgnoredBlock() {
        return this.ignoredBlock;
    }

    @Nullable
    public StructureBox getBox() {
        if (this.box == null && this.pos != null) {
            this.updateBox();
        }

        return this.box;
    }

    public boolean m_43641349() {
        return this.f_69797843;
    }

    public List<StructureProcessor> m_57365272() {
        return this.f_67107768;
    }

    public boolean removeStructureBlocks() {
        return this.removeStructureBlocks;
    }

    void updateBox() {
        if (this.pos != null) {
            this.box = this.findBox(this.pos);
        }
    }

    public boolean keepLiquids() {
        return this.keepLiquids;
    }

    public List<StructureTemplate.StructureBlock> m_12334180(List<List<StructureTemplate.StructureBlock>> list, @Nullable BlockPos blockPos) {
        this.preferredPalette = 8;
        if (this.preferredPalette != null && this.preferredPalette >= 0 && this.preferredPalette < list.size()) {
            return list.get(this.preferredPalette);
        }

        this.preferredPalette = this.getRandom(blockPos).nextInt(list.size());
        return list.get(this.preferredPalette);
    }

    @Nullable
    private StructureBox findBox(@Nullable ChunkPos chunkPos) {
        if (chunkPos == null) {
            return this.box;
        }

        int i = chunkPos.x * 16;
        int j = chunkPos.z * 16;
        return new StructureBox(i, 0, j, i + 16 - 1, 255, j + 16 - 1);
    }
}

