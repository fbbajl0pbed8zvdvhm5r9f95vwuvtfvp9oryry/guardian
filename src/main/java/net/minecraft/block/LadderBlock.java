package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2558;
import net.minecraft.class_2560;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class LadderBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", class_2560.HORIZONTAL);

    protected LadderBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        this.setBoundingBox(var1, var2);
        return super.getCollisionBox(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getSelectionBox(World var1, BlockPos var2) {
        this.setBoundingBox(var1, var2);
        return super.getSelectionBox(var1, var2);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        if (var3.getBlock() == this) {
            float var4 = 0.125F;
            switch ((Direction)var3.get(FACING)) {
                case NORTH:
                    this.setBoundingBox(0.0F, 0.0F, 1.0F - var4, 1.0F, 1.0F, 1.0F);
                    break;
                case SOUTH:
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var4);
                    break;
                case WEST:
                    this.setBoundingBox(1.0F - var4, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                    break;
                case EAST:
                default:
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, var4, 1.0F, 1.0F);
            }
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
        if (var1.getBlockState(var2.west()).getBlock().isFullCube()) {
            return true;
        } else if (var1.getBlockState(var2.east()).getBlock().isFullCube()) {
            return true;
        } else {
            return var1.getBlockState(var2.north()).getBlock().isFullCube() ? true : var1.getBlockState(var2.south()).getBlock().isFullCube();
        }
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        if (var3.method_10538().method_10546() && this.isOppositeFull(var1, var2, var3)) {
            return this.getDefaultState().with(FACING, var3);
        }

        for (Direction var10 : class_2560.HORIZONTAL) {
            if (this.isOppositeFull(var1, var2, var10)) {
                return this.getDefaultState().with(FACING, var10);
            }
        }

        return this.getDefaultState();
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        Direction var5 = (Direction)var3.get(FACING);
        if (!this.isOppositeFull(var1, var2, var5)) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);
        }

        super.neighborUpdate(var1, var2, var3, var4);
    }

    protected boolean isOppositeFull(World var1, BlockPos var2, Direction var3) {
        return var1.getBlockState(var2.offset(var3.getOpposite())).getBlock().isFullCube();
    }

    @Override
    public BlockState stateFromData(int var1) {
        Direction var2 = Direction.getById(var1);
        if (var2.method_10538() == class_2558.Y) {
            var2 = Direction.NORTH;
        }

        return this.getDefaultState().with(FACING, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }

    @Override
    public int getData(BlockState var1) {
        return ((Direction)var1.get(FACING)).getId();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING);
    }
}

