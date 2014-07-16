package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PistonHeadBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing");
    public static final EnumProperty TYPE = EnumProperty.of("type", PistonHeadBlock__Type.class);
    public static final BooleanProperty SHORT = BooleanProperty.of("short");

    public PistonHeadBlock() {
        super(Material.PISTON);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(TYPE, PistonHeadBlock__Type.DEFAULT).set(SHORT, false));
        this.setSounds(STONE_SOUNDS);
        this.setStrength(0.5F);
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        if (var4.abilities.creativeMode) {
            Direction var5 = (Direction)var3.get(FACING);
            if (var5 != null) {
                BlockPos var6 = var2.offset(var5.getOpposite());
                Block var7 = var1.getBlockState(var6).getBlock();
                if (var7 == Blocks.PISTON || var7 == Blocks.STICKY_PISTON) {
                    var1.removeBlock(var6);
                }
            }
        }

        super.beforeMinedByPlayer(var1, var2, var3, var4);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        super.onRemoved(var1, var2, var3);
        Direction var4 = ((Direction)var3.get(FACING)).getOpposite();
        var2 = var2.offset(var4);
        BlockState var5 = var1.getBlockState(var2);
        if ((var5.getBlock() == Blocks.PISTON || var5.getBlock() == Blocks.STICKY_PISTON) && (Boolean)var5.get(PistonBaseBlock.EXTENDED)) {
            var5.getBlock().dropItems(var1, var2, var5, 0);
            var1.removeBlock(var2);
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
    public boolean canBePlaced(World var1, BlockPos var2) {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        return false;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.setHeadShapeForCollisions(var3);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        this.setArmShapeForCollisions(var3);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    private void setArmShapeForCollisions(BlockState var1) {
        float var2 = 0.25F;
        float var3 = 0.375F;
        float var4 = 0.625F;
        float var5 = 0.25F;
        float var6 = 0.75F;
        switch ((Direction)var1.get(FACING)) {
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
    public void updateShape(WorldView var1, BlockPos var2) {
        this.setHeadShapeForCollisions(var1.getBlockState(var2));
    }

    public void setHeadShapeForCollisions(BlockState var1) {
        float var2 = 0.25F;
        Direction var3 = (Direction)var1.get(FACING);
        if (var3 != null) {
            switch (var3) {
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
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        Direction var5 = (Direction)var3.get(FACING);
        BlockPos var6 = var2.offset(var5.getOpposite());
        BlockState var7 = var1.getBlockState(var6);
        if (var7.getBlock() != Blocks.PISTON && var7.getBlock() != Blocks.STICKY_PISTON) {
            var1.removeBlock(var2);
        } else {
            var7.getBlock().neighborChanged(var1, var6, var7, var4);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return true;
    }

    public static Direction getFacing(int var0) {
        int var1 = var0 & 7;
        return var1 > 5 ? null : Direction.byId(var1);
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(FACING, getFacing(var1)).set(TYPE, (var1 & 8) > 0 ? PistonHeadBlock__Type.STICKY : PistonHeadBlock__Type.DEFAULT);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return var1.getBlockState(var2).get(TYPE) == PistonHeadBlock__Type.STICKY ? Item.byBlock(Blocks.STICKY_PISTON) : Item.byBlock(Blocks.PISTON);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getId();
        if (var1.get(TYPE) == PistonHeadBlock__Type.STICKY) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, TYPE, SHORT);
    }
}

