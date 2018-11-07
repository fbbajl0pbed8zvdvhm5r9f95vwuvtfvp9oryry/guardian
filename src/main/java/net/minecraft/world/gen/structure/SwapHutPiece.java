package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.StairShape;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.template.StructureManager;

public class SwapHutPiece extends TemplePiece {
    private boolean hasWitch;
    private boolean f_32867825;

    public static void register() {
        StructureRegistry.registerPiece(SwapHutPiece.class, "TeSH");
    }

    public SwapHutPiece() {
    }

    public SwapHutPiece(Random random, int i, int j) {
        super(random, i, 64, j, 7, 7, 9);
    }

    @Override
    protected void writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putBoolean("Witch", this.hasWitch);
        nbtCompound.putBoolean("Cat", this.f_32867825);
    }

    @Override
    protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
        super.readNbt(nbtCompound, structureManager);
        this.hasWitch = nbtCompound.getBoolean("Witch");
        this.f_32867825 = nbtCompound.getBoolean("Cat");
    }

    @Override
    public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
        if (!this.updateHPos(worldAccess, structureBox, 0)) {
            return false;
        }

        this.fillWithOutline(worldAccess, structureBox, 1, 1, 1, 5, 1, 7, Blocks.SPRUCE_PLANKS.defaultState(), Blocks.SPRUCE_PLANKS.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 1, 4, 2, 5, 4, 7, Blocks.SPRUCE_PLANKS.defaultState(), Blocks.SPRUCE_PLANKS.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 2, 1, 0, 4, 1, 0, Blocks.SPRUCE_PLANKS.defaultState(), Blocks.SPRUCE_PLANKS.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 2, 2, 2, 3, 3, 2, Blocks.SPRUCE_PLANKS.defaultState(), Blocks.SPRUCE_PLANKS.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 1, 2, 3, 1, 3, 6, Blocks.SPRUCE_PLANKS.defaultState(), Blocks.SPRUCE_PLANKS.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 5, 2, 3, 5, 3, 6, Blocks.SPRUCE_PLANKS.defaultState(), Blocks.SPRUCE_PLANKS.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 2, 2, 7, 4, 3, 7, Blocks.SPRUCE_PLANKS.defaultState(), Blocks.SPRUCE_PLANKS.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 1, 0, 2, 1, 3, 2, Blocks.OAK_LOG.defaultState(), Blocks.OAK_LOG.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 5, 0, 2, 5, 3, 2, Blocks.OAK_LOG.defaultState(), Blocks.OAK_LOG.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 1, 0, 7, 1, 3, 7, Blocks.OAK_LOG.defaultState(), Blocks.OAK_LOG.defaultState(), false);
        this.fillWithOutline(worldAccess, structureBox, 5, 0, 7, 5, 3, 7, Blocks.OAK_LOG.defaultState(), Blocks.OAK_LOG.defaultState(), false);
        this.setBlockState(worldAccess, Blocks.FENCE.defaultState(), 2, 3, 2, structureBox);
        this.setBlockState(worldAccess, Blocks.FENCE.defaultState(), 3, 3, 7, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 1, 3, 4, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 5, 3, 4, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 5, 3, 5, structureBox);
        this.setBlockState(worldAccess, Blocks.POTTED_RED_MUSHROOM.defaultState(), 1, 3, 5, structureBox);
        this.setBlockState(worldAccess, Blocks.CRAFTING_TABLE.defaultState(), 3, 2, 6, structureBox);
        this.setBlockState(worldAccess, Blocks.CAULDRON.defaultState(), 4, 2, 6, structureBox);
        this.setBlockState(worldAccess, Blocks.FENCE.defaultState(), 1, 2, 1, structureBox);
        this.setBlockState(worldAccess, Blocks.FENCE.defaultState(), 5, 2, 1, structureBox);
        BlockState blockState = Blocks.SPRUCE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH);
        BlockState blockState2 = Blocks.SPRUCE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.EAST);
        BlockState blockState3 = Blocks.SPRUCE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.WEST);
        BlockState blockState4 = Blocks.SPRUCE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.SOUTH);
        this.fillWithOutline(worldAccess, structureBox, 0, 4, 1, 6, 4, 1, blockState, blockState, false);
        this.fillWithOutline(worldAccess, structureBox, 0, 4, 2, 0, 4, 7, blockState2, blockState2, false);
        this.fillWithOutline(worldAccess, structureBox, 6, 4, 2, 6, 4, 7, blockState3, blockState3, false);
        this.fillWithOutline(worldAccess, structureBox, 0, 4, 8, 6, 4, 8, blockState4, blockState4, false);
        this.setBlockState(worldAccess, blockState.set(StairsBlock.SHAPE, StairShape.OUTER_RIGHT), 0, 4, 1, structureBox);
        this.setBlockState(worldAccess, blockState.set(StairsBlock.SHAPE, StairShape.OUTER_LEFT), 6, 4, 1, structureBox);
        this.setBlockState(worldAccess, blockState4.set(StairsBlock.SHAPE, StairShape.OUTER_LEFT), 0, 4, 8, structureBox);
        this.setBlockState(worldAccess, blockState4.set(StairsBlock.SHAPE, StairShape.OUTER_RIGHT), 6, 4, 8, structureBox);

        for (int i = 2; i <= 7; i += 5) {
            for (int j = 1; j <= 5; j += 4) {
                this.fillColumnDown(worldAccess, Blocks.OAK_LOG.defaultState(), j, -1, i, structureBox);
            }
        }

        if (!this.hasWitch) {
            int k = this.transformX(2, 5);
            int l = this.transformY(2);
            int m = this.transformZ(2, 5);
            if (structureBox.contains(new BlockPos(k, l, m))) {
                this.hasWitch = true;
                WitchEntity witchEntity = new WitchEntity(worldAccess.getWorld());
                witchEntity.setPersistent();
                witchEntity.setPositionAndAngles(k + 0.5, l, m + 0.5, 0.0F, 0.0F);
                witchEntity.initialize(worldAccess, worldAccess.getLocalDifficulty(new BlockPos(k, l, m)), C_31453009.STRUCTURE, null, null);
                worldAccess.addEntity(witchEntity);
            }
        }

        this.m_41714188(worldAccess, structureBox);
        return true;
    }

    private void m_41714188(WorldAccess worldAccess, StructureBox structureBox) {
        if (!this.f_32867825) {
            int i = this.transformX(2, 5);
            int j = this.transformY(2);
            int k = this.transformZ(2, 5);
            if (structureBox.contains(new BlockPos(i, j, k))) {
                this.f_32867825 = true;
                OcelotEntity ocelotEntity = new OcelotEntity(worldAccess.getWorld());
                ocelotEntity.setPersistent();
                ocelotEntity.setPositionAndAngles(i + 0.5, j, k + 0.5, 0.0F, 0.0F);
                ocelotEntity.initialize(worldAccess, worldAccess.getLocalDifficulty(new BlockPos(i, j, k)), C_31453009.STRUCTURE, null, null);
                worldAccess.addEntity(ocelotEntity);
            }
        }
    }
}

