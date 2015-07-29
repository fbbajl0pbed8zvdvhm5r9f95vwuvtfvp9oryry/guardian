package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PistonHeadBlock extends FacingBlock {
    public static final EnumProperty<PistonHeadBlock.Type> TYPE = EnumProperty.of("type", PistonHeadBlock.Type.class);
    public static final BooleanProperty SHORT = BooleanProperty.of("short");

    public PistonHeadBlock() {
        super(Material.PISTON);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(TYPE, PistonHeadBlock.Type.DEFAULT).set(SHORT, false));
        this.setSounds(STONE_SOUNDS);
        this.setStrength(0.5F);
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        if (playerEntity.abilities.creativeMode) {
            Direction direction = blockState.get(FACING);
            if (direction != null) {
                BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
                Block block = world.getBlockState(blockPos2).getBlock();
                if (block == Blocks.PISTON || block == Blocks.STICKY_PISTON) {
                    world.removeBlock(blockPos2);
                }
            }
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        super.onRemoved(world, blockPos, blockState);
        Direction direction = blockState.get(FACING).getOpposite();
        blockPos = blockPos.offset(direction);
        BlockState blockState2 = world.getBlockState(blockPos);
        if ((blockState2.getBlock() == Blocks.PISTON || blockState2.getBlock() == Blocks.STICKY_PISTON) && blockState2.get(PistonBaseBlock.EXTENDED)) {
            blockState2.getBlock().dropItems(world, blockPos, blockState2, 0);
            world.removeBlock(blockPos);
        }
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return false;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos, Direction direction) {
        return false;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public void addCollisions(World world, BlockPos blockPos, BlockState blockState, Box box, List<Box> list, Entity entity) {
        this.setHeadShapeForCollisions(blockState);
        super.addCollisions(world, blockPos, blockState, box, list, entity);
        this.setArmShapeForCollisions(blockState);
        super.addCollisions(world, blockPos, blockState, box, list, entity);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    private void setArmShapeForCollisions(BlockState blockState) {
        float f = 0.25F;
        float g = 0.375F;
        float h = 0.625F;
        float i = 0.25F;
        float j = 0.75F;
        switch ((Direction)blockState.get(FACING)) {
            case DOWN:
                this.setShape(0.375F, 0.25F, 0.375F, 0.625F, 1.0F, 0.625F);
                break;
            case UP:
                this.setShape(0.375F, 0.0F, 0.375F, 0.625F, 0.75F, 0.625F);
                break;
            case NORTH:
                this.setShape(0.25F, 0.375F, 0.25F, 0.75F, 0.625F, 1.0F);
                break;
            case SOUTH:
                this.setShape(0.25F, 0.375F, 0.0F, 0.75F, 0.625F, 0.75F);
                break;
            case WEST:
                this.setShape(0.375F, 0.25F, 0.25F, 0.625F, 0.75F, 1.0F);
                break;
            case EAST:
                this.setShape(0.0F, 0.375F, 0.25F, 0.75F, 0.625F, 0.75F);
        }
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        this.setHeadShapeForCollisions(worldView.getBlockState(blockPos));
    }

    public void setHeadShapeForCollisions(BlockState blockState) {
        float f = 0.25F;
        Direction direction = blockState.get(FACING);
        if (direction != null) {
            switch (direction) {
                case DOWN:
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
                    break;
                case UP:
                    this.setShape(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
                    break;
                case NORTH:
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.25F);
                    break;
                case SOUTH:
                    this.setShape(0.0F, 0.0F, 0.75F, 1.0F, 1.0F, 1.0F);
                    break;
                case WEST:
                    this.setShape(0.0F, 0.0F, 0.0F, 0.25F, 1.0F, 1.0F);
                    break;
                case EAST:
                    this.setShape(0.75F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        Direction direction = blockState.get(FACING);
        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        BlockState blockState2 = world.getBlockState(blockPos2);
        if (blockState2.getBlock() != Blocks.PISTON && blockState2.getBlock() != Blocks.STICKY_PISTON) {
            world.removeBlock(blockPos);
        } else {
            blockState2.getBlock().neighborChanged(world, blockPos2, blockState2, block);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView worldView, BlockPos blockPos, Direction direction) {
        return true;
    }

    public static Direction getFacing(int i) {
        int j = i & 7;
        return j > 5 ? null : Direction.byId(j);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, getFacing(i)).set(TYPE, (i & 8) > 0 ? PistonHeadBlock.Type.STICKY : PistonHeadBlock.Type.DEFAULT);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos).get(TYPE) == PistonHeadBlock.Type.STICKY ? Item.byBlock(Blocks.STICKY_PISTON) : Item.byBlock(Blocks.PISTON);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getId();
        if (blockState.get(TYPE) == PistonHeadBlock.Type.STICKY) {
            i |= 8;
        }

        return i;
    }

    @Override
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        return blockState.getBlock() != this ? blockState : blockState.set(FACING, rotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        return blockState.getBlock() != this ? blockState : this.rotate(blockState, mirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, TYPE, SHORT);
    }

    public enum Type implements StringSerializable {
        DEFAULT("normal"),
        STICKY("sticky");

        private final String key;

        Type(String string) {
            this.key = string;
        }

        @Override
        public String toString() {
            return this.key;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }
}

