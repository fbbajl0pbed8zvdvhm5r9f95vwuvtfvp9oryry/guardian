package net.minecraft.world.gen.structure.template;

import net.minecraft.block.Block;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.structure.StructureBox;

public class StructurePlaceSettings {
    private Block.Mirror mirror;
    private Block.Rotation rotation;
    private boolean ignoreEntities;
    private Block ignoredBlock;
    private ChunkPos pos;
    private StructureBox box;
    private boolean removeStructureBlocks;

    public StructurePlaceSettings() {
        this(Block.Mirror.NONE, Block.Rotation.NONE, false, null, null);
    }

    public StructurePlaceSettings(Block.Mirror mirror, Block.Rotation rotation, boolean bl, Block block, StructureBox structureBox) {
        this.rotation = rotation;
        this.mirror = mirror;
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

    public StructurePlaceSettings setMirror(Block.Mirror mirror) {
        this.mirror = mirror;
        return this;
    }

    public StructurePlaceSettings setRotation(Block.Rotation rotation) {
        this.rotation = rotation;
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

    public Block.Mirror getMirror() {
        return this.mirror;
    }

    public StructurePlaceSettings setKeepLiquids(boolean bl) {
        this.removeStructureBlocks = bl;
        return this;
    }

    public Block.Rotation getRotation() {
        return this.rotation;
    }

    public boolean ignoreEntities() {
        return this.ignoreEntities;
    }

    public Block getIgnoredBlock() {
        return this.ignoredBlock;
    }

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

    private StructureBox findBox(ChunkPos chunkPos) {
        if (chunkPos == null) {
            return null;
        }

        int i = chunkPos.x * 16;
        int j = chunkPos.z * 16;
        return new StructureBox(i, 0, j, i + 16 - 1, 255, j + 16 - 1);
    }
}

