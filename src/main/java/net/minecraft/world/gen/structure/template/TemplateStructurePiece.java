package net.minecraft.world.gen.structure.template;

import java.util.Map;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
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
    protected void readNbt(NbtCompound nbtCompound) {
        this.pos = new BlockPos(nbtCompound.getInt("TPX"), nbtCompound.getInt("TPY"), nbtCompound.getInt("TPZ"));
    }

    @Override
    public boolean postProcess(World world, Random random, StructureBox structureBox) {
        this.settings.setBox(structureBox);
        this.template.place(world, this.pos, this.settings);
        Map<BlockPos, String> map = this.template.filterBlocks(this.pos, this.settings);

        for (BlockPos blockPos : map.keySet()) {
            String string = map.get(blockPos);
            this.handleDataMarker(string, blockPos, world, random, structureBox);
        }

        return true;
    }

    protected abstract void handleDataMarker(String string, BlockPos blockPos, World world, Random random, StructureBox structureBox);

    private void setup() {
        BlockRotation blockRotation = this.settings.getRotation();
        BlockPos blockPos = this.template.getSize(blockRotation);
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

        this.bounds.move(this.pos.getX(), this.pos.getY(), this.pos.getZ());
    }

    @Override
    public void move(int i, int j, int k) {
        super.move(i, j, k);
        this.pos = this.pos.add(i, j, k);
    }
}

