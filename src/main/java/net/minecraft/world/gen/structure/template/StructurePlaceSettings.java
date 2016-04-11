package net.minecraft.world.gen.structure.template;

import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.structure.StructureBox;

public class StructurePlaceSettings {
    private BlockMirror mirror;
    private BlockRotation rotation;
    private boolean ignoreEntities;
    private Block ignoredBlock;
    private ChunkPos pos;
    private StructureBox box;
    private boolean removeStructureBlocks;

    public StructurePlaceSettings() {
        this(BlockMirror.NONE, BlockRotation.NONE, false, null, null);
    }

    public StructurePlaceSettings(BlockMirror blockMirror, BlockRotation blockRotation, boolean bl, @Nullable Block block, @Nullable StructureBox structureBox) {
        this.rotation = blockRotation;
        this.mirror = blockMirror;
        this.ignoreEntities = bl;
        this.ignoredBlock = block;
        this.pos = null;
        this.box = structureBox;
        this.removeStructureBlocks = true;
    }

    public StructurePlaceSettings copy() {
        return new StructurePlaceSettings(this.mirror, this.rotation, this.ignoreEntities, this.ignoredBlock, this.box)
            .setPos(this.pos)
            .setKeepLiquids(this.removeStructureBlocks);
    }

    public StructurePlaceSettings setMirror(BlockMirror blockMirror) {
        this.mirror = blockMirror;
        return this;
    }

    public StructurePlaceSettings setRotation(BlockRotation blockRotation) {
        this.rotation = blockRotation;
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

    public boolean ignoreEntities() {
        return this.ignoreEntities;
    }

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

    public boolean removeStructureBlocks() {
        return this.removeStructureBlocks;
    }

    void updateBox() {
        this.box = this.findBox(this.pos);
    }

    @Nullable
    private StructureBox findBox(@Nullable ChunkPos chunkPos) {
        if (chunkPos == null) {
            return null;
        }

        int i = chunkPos.x * 16;
        int j = chunkPos.z * 16;
        return new StructureBox(i, 0, j, i + 16 - 1, 255, j + 16 - 1);
    }
}

