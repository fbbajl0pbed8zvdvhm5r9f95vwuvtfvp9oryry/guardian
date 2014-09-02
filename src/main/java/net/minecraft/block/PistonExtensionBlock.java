package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.enums.PistonType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PistonExtensionBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = PistonHeadBlock.FACING;
    public static final EnumProperty TYPE = PistonHeadBlock.TYPE;

    public PistonExtensionBlock() {
        super(Material.PISTON);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(TYPE, PistonType.DEFAULT));
        this.setStrength(-1.0F);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return null;
    }

    public static BlockEntity createPistonEntity(BlockState var0, Direction var1, boolean var2, boolean var3) {
        return new PistonBlockEntity(var0, var1, var2, var3);
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        if (var4 instanceof PistonBlockEntity) {
            ((PistonBlockEntity)var4).finish();
        } else {
            super.onBreaking(var1, var2, var3);
        }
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
    public void onBreakByPlayer(World var1, BlockPos var2, BlockState var3) {
        BlockPos var4 = var2.offset(((Direction)var3.get(FACING)).getOpposite());
        BlockState var5 = var1.getBlockState(var4);
        if (var5.getBlock() instanceof PistonBlock && (Boolean)var5.get(PistonBlock.EXTENDED)) {
            var1.setAir(var4);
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
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (!var1.isClient && var1.getBlockEntity(var2) == null) {
            var1.setAir(var2);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return null;
    }

    @Override
    public void randomDropAsItem(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        if (!var1.isClient) {
            PistonBlockEntity var6 = this.getPistonEntity(var1, var2);
            if (var6 != null) {
                BlockState var7 = var6.getPushedBlock();
                var7.getBlock().dropAsItem(var1, var2, var7, 0);
            }
        }
    }

    @Override
    public BlockHitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        return null;
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            var1.getBlockEntity(var2);
        }
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        PistonBlockEntity var4 = this.getPistonEntity(var1, var2);
        if (var4 == null) {
            return null;
        }

        float var5 = var4.getAmountExtended(0.0F);
        if (var4.isExtending()) {
            var5 = 1.0F - var5;
        }

        return this.getCollisionBox(var1, var2, var4.getPushedBlock(), var5, var4.getFacing());
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        PistonBlockEntity var3 = this.getPistonEntity(var1, var2);
        if (var3 != null) {
            BlockState var4 = var3.getPushedBlock();
            Block var5 = var4.getBlock();
            if (var5 == this || var5.getMaterial() == Material.AIR) {
                return;
            }

            float var6 = var3.getAmountExtended(0.0F);
            if (var3.isExtending()) {
                var6 = 1.0F - var6;
            }

            var5.setBoundingBox(var1, var2);
            if (var5 == Blocks.PISTON || var5 == Blocks.STICKY_PISTON) {
                var6 = 0.0F;
            }

            Direction var7 = var3.getFacing();
            this.boundingBoxMinX = var5.getMinX() - var7.getOffsetX() * var6;
            this.boundingBoxMinY = var5.getMinY() - var7.getOffsetY() * var6;
            this.boundingBoxMinZ = var5.getMinZ() - var7.getOffsetZ() * var6;
            this.boundingBoxMaxX = var5.getMaxX() - var7.getOffsetX() * var6;
            this.boundingBoxMaxY = var5.getMaxY() - var7.getOffsetY() * var6;
            this.boundingBoxMaxZ = var5.getMaxZ() - var7.getOffsetZ() * var6;
        }
    }

    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3, float var4, Direction var5) {
        if (var3.getBlock() != this && var3.getBlock().getMaterial() != Material.AIR) {
            Box var6 = var3.getBlock().getCollisionBox(var1, var2, var3);
            if (var6 == null) {
                return null;
            }

            double var7 = var6.minX;
            double var9 = var6.minY;
            double var11 = var6.minZ;
            double var13 = var6.maxX;
            double var15 = var6.maxY;
            double var17 = var6.maxZ;
            if (var5.getOffsetX() < 0) {
                var7 -= var5.getOffsetX() * var4;
            } else {
                var13 -= var5.getOffsetX() * var4;
            }

            if (var5.getOffsetY() < 0) {
                var9 -= var5.getOffsetY() * var4;
            } else {
                var15 -= var5.getOffsetY() * var4;
            }

            if (var5.getOffsetZ() < 0) {
                var11 -= var5.getOffsetZ() * var4;
            } else {
                var17 -= var5.getOffsetZ() * var4;
            }

            return new Box(var7, var9, var11, var13, var15, var17);
        } else {
            return null;
        }
    }

    private PistonBlockEntity getPistonEntity(BlockView var1, BlockPos var2) {
        BlockEntity var3 = var1.getBlockEntity(var2);
        return var3 instanceof PistonBlockEntity ? (PistonBlockEntity)var3 : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return null;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(FACING, PistonHeadBlock.getDirection(var1)).with(TYPE, (var1 & 8) > 0 ? PistonType.STICKY : PistonType.DEFAULT);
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
        return new StateManager(this, FACING, TYPE);
    }
}

