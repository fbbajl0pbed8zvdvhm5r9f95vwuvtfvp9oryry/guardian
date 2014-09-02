package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.enums.PistonType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PistonHeadBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing");
    public static final EnumProperty TYPE = EnumProperty.of("type", PistonType.class);
    public static final BooleanProperty SHORT = BooleanProperty.of("short");

    public PistonHeadBlock() {
        super(Material.PISTON);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(TYPE, PistonType.DEFAULT).with(SHORT, false));
        this.setBlockSoundGroup(STONE_SOUND_GROUP);
        this.setStrength(0.5F);
    }

    @Override
    public void onBreakByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        if (var4.abilities.creativeMode) {
            Direction var5 = (Direction)var3.get(FACING);
            if (var5 != null) {
                BlockPos var6 = var2.offset(var5.getOpposite());
                Block var7 = var1.getBlockState(var6).getBlock();
                if (var7 == Blocks.PISTON || var7 == Blocks.STICKY_PISTON) {
                    var1.setAir(var6);
                }
            }
        }

        super.onBreakByPlayer(var1, var2, var3, var4);
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        super.onBreaking(var1, var2, var3);
        Direction var4 = ((Direction)var3.get(FACING)).getOpposite();
        var2 = var2.offset(var4);
        BlockState var5 = var1.getBlockState(var2);
        if ((var5.getBlock() == Blocks.PISTON || var5.getBlock() == Blocks.STICKY_PISTON) && (Boolean)var5.get(PistonBlock.EXTENDED)) {
            var5.getBlock().dropAsItem(var1, var2, var5, 0);
            var1.setAir(var2);
        }
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return false;
    }

    @Override
    public boolean canBePlacedAdjacent(World var1, BlockPos var2, Direction var3) {
        return false;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public void appendCollisionBoxes(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.setHeadBoundingBox(var3);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        this.setMainBoundingBox(var3);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    private void setMainBoundingBox(BlockState var1) {
        float var2 = 0.25F;
        float var3 = 0.375F;
        float var4 = 0.625F;
        float var5 = 0.25F;
        float var6 = 0.75F;
        switch ((Direction)var1.get(FACING)) {
            case DOWN:
                this.setBoundingBox(0.375F, 0.25F, 0.375F, 0.625F, 1.0F, 0.625F);
                break;
            case UP:
                this.setBoundingBox(0.375F, 0.0F, 0.375F, 0.625F, 0.75F, 0.625F);
                break;
            case NORTH:
                this.setBoundingBox(0.25F, 0.375F, 0.25F, 0.75F, 0.625F, 1.0F);
                break;
            case SOUTH:
                this.setBoundingBox(0.25F, 0.375F, 0.0F, 0.75F, 0.625F, 0.75F);
                break;
            case WEST:
                this.setBoundingBox(0.375F, 0.25F, 0.25F, 0.625F, 0.75F, 1.0F);
                break;
            case EAST:
                this.setBoundingBox(0.0F, 0.375F, 0.25F, 0.75F, 0.625F, 0.75F);
        }
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        this.setHeadBoundingBox(var1.getBlockState(var2));
    }

    public void setHeadBoundingBox(BlockState var1) {
        float var2 = 0.25F;
        Direction var3 = (Direction)var1.get(FACING);
        if (var3 != null) {
            switch (var3) {
                case DOWN:
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
                    break;
                case UP:
                    this.setBoundingBox(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
                    break;
                case NORTH:
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.25F);
                    break;
                case SOUTH:
                    this.setBoundingBox(0.0F, 0.0F, 0.75F, 1.0F, 1.0F, 1.0F);
                    break;
                case WEST:
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 0.25F, 1.0F, 1.0F);
                    break;
                case EAST:
                    this.setBoundingBox(0.75F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        Direction var5 = (Direction)var3.get(FACING);
        BlockPos var6 = var2.offset(var5.getOpposite());
        BlockState var7 = var1.getBlockState(var6);
        if (var7.getBlock() != Blocks.PISTON && var7.getBlock() != Blocks.STICKY_PISTON) {
            var1.setAir(var2);
        } else {
            var7.getBlock().neighborUpdate(var1, var6, var7, var4);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        return true;
    }

    public static Direction getDirection(int var0) {
        int var1 = var0 & 7;
        return var1 > 5 ? null : Direction.getById(var1);
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(FACING, getDirection(var1)).with(TYPE, (var1 & 8) > 0 ? PistonType.STICKY : PistonType.DEFAULT);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return var1.getBlockState(var2).get(TYPE) == PistonType.STICKY ? Item.fromBlock(Blocks.STICKY_PISTON) : Item.fromBlock(Blocks.PISTON);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getId();
        if (var1.get(TYPE) == PistonType.STICKY) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, TYPE, SHORT);
    }
}

