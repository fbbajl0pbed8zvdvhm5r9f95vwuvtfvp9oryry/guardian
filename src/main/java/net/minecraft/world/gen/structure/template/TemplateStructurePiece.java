package net.minecraft.world.gen.structure.template;

import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.StructurePiece;

public abstract class TemplateStructurePiece extends StructurePiece {
    private static final StructurePlaceSettings DEFAULT_SETTINGS = new StructurePlaceSettings();
    protected StructureTemplate template;
    protected StructurePlaceSettings settings = DEFAULT_SETTINGS.setIgnoreEntities(true).setIgnoredBlock(Blocks.AIR);
    protected BlockPos pos;

    public TemplateStructurePiece() {
    }

    public TemplateStructurePiece(int i) {
        super(i);
    }

    protected void setup(StructureTemplate structureTemplate, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings) {
        this.template = structureTemplate;
        this.setFacing(Direction.NORTH);
        this.pos = blockPos;
        this.settings = structurePlaceSettings;
        this.setup();
    }

    @Override
    protected void writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("TPX", this.pos.getX());
        nbtCompound.putInt("TPY", this.pos.getY());
        nbtCompound.putInt("TPZ", this.pos.getZ());
    }

    @Override
    protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
        this.pos = new BlockPos(nbtCompound.getInt("TPX"), nbtCompound.getInt("TPY"), nbtCompound.getInt("TPZ"));
    }

    @Override
    public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
        this.settings.setBox(structureBox);
        this.template.place(worldAccess, this.pos, this.settings, 2);
        Map<BlockPos, String> map = this.template.filterBlocks(this.pos, this.settings);

        for (Entry<BlockPos, String> entry : map.entrySet()) {
            String string = entry.getValue();
            this.handleDataMarker(string, entry.getKey(), worldAccess, random, structureBox);
        }

        return true;
    }

    protected abstract void handleDataMarker(String string, BlockPos blockPos, WorldAccess worldAccess, Random random, StructureBox structureBox);

    private void setup() {
        BlockRotation blockRotation = this.settings.getRotation();
        BlockPos blockPos = this.template.getSize(blockRotation);
        BlockMirror blockMirror = this.settings.getMirror();
        this.bounds = new StructureBox(0, 0, 0, blockPos.getX(), blockPos.getY() - 1, blockPos.getZ());
        switch (blockRotation) {
            case NONE:
            default:
                break;
            case CLOCKWISE_90:
                this.bounds.move(-blockPos.getX(), 0, 0);
                break;
            case COUNTERCLOCKWISE_90:
                this.bounds.move(0, 0, -blockPos.getZ());
                break;
            case CLOCKWISE_180:
                this.bounds.move(-blockPos.getX(), 0, -blockPos.getZ());
        }

        switch (blockMirror) {
            case NONE:
            default:
                break;
            case FRONT_BACK:
                BlockPos blockPos2 = BlockPos.ORIGIN;
                if (blockRotation == BlockRotation.CLOCKWISE_90 || blockRotation == BlockRotation.COUNTERCLOCKWISE_90) {
                    blockPos2 = blockPos2.offset(blockRotation.apply(Direction.WEST), blockPos.getZ());
                } else if (blockRotation == BlockRotation.CLOCKWISE_180) {
                    blockPos2 = blockPos2.offset(Direction.EAST, blockPos.getX());
                } else {
                    blockPos2 = blockPos2.offset(Direction.WEST, blockPos.getX());
                }

                this.bounds.move(blockPos2.getX(), 0, blockPos2.getZ());
                break;
            case LEFT_RIGHT:
                BlockPos blockPos3 = BlockPos.ORIGIN;
                if (blockRotation == BlockRotation.CLOCKWISE_90 || blockRotation == BlockRotation.COUNTERCLOCKWISE_90) {
                    blockPos3 = blockPos3.offset(blockRotation.apply(Direction.NORTH), blockPos.getX());
                } else if (blockRotation == BlockRotation.CLOCKWISE_180) {
                    blockPos3 = blockPos3.offset(Direction.SOUTH, blockPos.getZ());
                } else {
                    blockPos3 = blockPos3.offset(Direction.NORTH, blockPos.getZ());
                }

                this.bounds.move(blockPos3.getX(), 0, blockPos3.getZ());
        }

        this.bounds.move(this.pos.getX(), this.pos.getY(), this.pos.getZ());
    }

    @Override
    public void move(int i, int j, int k) {
        super.move(i, j, k);
        this.pos = this.pos.add(i, j, k);
    }
}

