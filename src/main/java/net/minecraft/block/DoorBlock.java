package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DoorBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final EnumProperty HINGE = EnumProperty.of("hinge", DoorBlock__Hinge.class);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final EnumProperty HALF = EnumProperty.of("half", DoorBlock__Half.class);

    protected DoorBlock(Material var1) {
        super(var1);
        this.setDefaultState(
            this.stateDefinition
                .any()
                .set(FACING, Direction.NORTH)
                .set(OPEN, false)
                .set(HINGE, DoorBlock__Hinge.LEFT)
                .set(POWERED, false)
                .set(HALF, DoorBlock__Half.LOWER)
        );
    }

    @Override
    public String getName() {
        return I18n.translate((this.getTranslationKey() + ".name").replaceAll("tile", "item"));
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return isOpen(getCombinedMetadata(var1, var2));
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getOutlineShape(var1, var2);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        this.updateShape(var1, var2);
        return super.getCollisionShape(var1, var2, var3);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.updateShape(getCombinedMetadata(var1, var2));
    }

    private void updateShape(int var1) {
        float var2 = 0.1875F;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F);
        Direction var3 = getFacing(var1);
        boolean var4 = isOpen(var1);
        boolean var5 = isRightHinge(var1);
        if (var4) {
            if (var3 == Direction.EAST) {
                if (!var5) {
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
                } else {
                    this.setShape(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
                }
            } else if (var3 == Direction.SOUTH) {
                if (!var5) {
                    this.setShape(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                } else {
                    this.setShape(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
                }
            } else if (var3 == Direction.WEST) {
                if (!var5) {
                    this.setShape(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
                } else {
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
                }
            } else if (var3 == Direction.NORTH) {
                if (!var5) {
                    this.setShape(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
                } else {
                    this.setShape(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                }
            }
        } else if (var3 == Direction.EAST) {
            this.setShape(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
        } else if (var3 == Direction.SOUTH) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
        } else if (var3 == Direction.WEST) {
            this.setShape(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else if (var3 == Direction.NORTH) {
            this.setShape(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (this.material == Material.IRON) {
            return true;
        }

        BlockPos var9 = var3.get(HALF) == DoorBlock__Half.LOWER ? var2 : var2.down();
        BlockState var10 = var2.equals(var9) ? var3 : var1.getBlockState(var9);
        if (var10.getBlock() != this) {
            return false;
        }

        var3 = var10.next(OPEN);
        var1.setBlockState(var9, var3, 2);
        var1.notifyRegionChanged(var9, var2);
        var1.doEvent(var4, var3.get(OPEN) ? 1003 : 1006, var2, 0);
        return true;
    }

    public void updateOpenState(World var1, BlockPos var2, boolean var3) {
        BlockState var4 = var1.getBlockState(var2);
        if (var4.getBlock() == this) {
            BlockPos var5 = var4.get(HALF) == DoorBlock__Half.LOWER ? var2 : var2.down();
            BlockState var6 = var2 == var5 ? var4 : var1.getBlockState(var5);
            if (var6.getBlock() == this && (Boolean)var6.get(OPEN) != var3) {
                var1.setBlockState(var5, var6.set(OPEN, var3), 2);
                var1.notifyRegionChanged(var5, var2);
                var1.doEvent(null, var3 ? 1003 : 1006, var2, 0);
            }
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (var3.get(HALF) == DoorBlock__Half.UPPER) {
            BlockPos var5 = var2.down();
            BlockState var6 = var1.getBlockState(var5);
            if (var6.getBlock() != this) {
                var1.removeBlock(var2);
            } else if (var4 != this) {
                this.neighborChanged(var1, var5, var6, var4);
            }
        } else {
            boolean var9 = false;
            BlockPos var10 = var2.up();
            BlockState var7 = var1.getBlockState(var10);
            if (var7.getBlock() != this) {
                var1.removeBlock(var2);
                var9 = true;
            }

            if (!World.hasSolidTop(var1, var2.down())) {
                var1.removeBlock(var2);
                var9 = true;
                if (var7.getBlock() == this) {
                    var1.removeBlock(var10);
                }
            }

            if (var9) {
                if (!var1.isClient) {
                    this.dropItems(var1, var2, var3, 0);
                }
            } else {
                boolean var8 = var1.hasNeighborSignal(var2) || var1.hasNeighborSignal(var10);
                if ((var8 || var4.isSignalSource()) && var4 != this && var8 != (Boolean)var7.get(POWERED)) {
                    var1.setBlockState(var10, var7.set(POWERED, var8), 2);
                    if (var8 != (Boolean)var3.get(OPEN)) {
                        var1.setBlockState(var2, var3.set(OPEN, var8), 2);
                        var1.notifyRegionChanged(var2, var2);
                        var1.doEvent(null, var8 ? 1003 : 1006, var2, 0);
                    }
                }
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return var1.get(HALF) == DoorBlock__Half.UPPER ? null : this.getItem();
    }

    @Override
    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        this.updateShape(var1, var2);
        return super.rayTrace(var1, var2, var3, var4);
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return var2.getY() >= 255 ? false : World.hasSolidTop(var1, var2.down()) && super.canBePlaced(var1, var2) && super.canBePlaced(var1, var2.up());
    }

    @Override
    public int getPistonMoveBehavior() {
        return 1;
    }

    public static int getCombinedMetadata(WorldView var0, BlockPos var1) {
        BlockState var2 = var0.getBlockState(var1);
        int var3 = var2.getBlock().getMetadataFromState(var2);
        boolean var4 = isUpperHalf(var3);
        BlockState var5 = var0.getBlockState(var1.down());
        int var6 = var5.getBlock().getMetadataFromState(var5);
        int var7 = var4 ? var6 : var3;
        BlockState var8 = var0.getBlockState(var1.up());
        int var9 = var8.getBlock().getMetadataFromState(var8);
        int var10 = var4 ? var3 : var9;
        boolean var11 = (var10 & 1) != 0;
        boolean var12 = (var10 & 2) != 0;
        return getLowerHalfMetadata(var7) | (var4 ? 8 : 0) | (var11 ? 16 : 0) | (var12 ? 32 : 0);
    }

    private Item getItem() {
        if (this == Blocks.IRON_DOOR) {
            return Items.IRON_DOOR;
        } else if (this == Blocks.SPRUCE_DOOR) {
            return Items.SPRUCE_DOOR;
        } else if (this == Blocks.BIRCH_DOOR) {
            return Items.BIRCH_DOOR;
        } else if (this == Blocks.JUNGLE_DOOR) {
            return Items.JUNGLE_DOOR;
        } else if (this == Blocks.ACACIA_DOOR) {
            return Items.ACACIA_DOOR;
        } else {
            return this == Blocks.DARK_OAK_DOOR ? Items.DARK_OAK_DOOR : Items.WOODEN_DOOR;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return this.getItem();
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        BlockPos var5 = var2.down();
        if (var4.abilities.creativeMode && var3.get(HALF) == DoorBlock__Half.UPPER && var1.getBlockState(var5).getBlock() == this) {
            var1.removeBlock(var5);
        }
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        if (var1.get(HALF) == DoorBlock__Half.LOWER) {
            BlockState var4 = var2.getBlockState(var3.up());
            if (var4.getBlock() == this) {
                var1 = var1.set(HINGE, var4.get(HINGE)).set(POWERED, var4.get(POWERED));
            }
        } else {
            BlockState var5 = var2.getBlockState(var3.down());
            if (var5.getBlock() == this) {
                var1 = var1.set(FACING, var5.get(FACING)).set(OPEN, var5.get(OPEN));
            }
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return (var1 & 8) > 0
            ? this.defaultState()
                .set(HALF, DoorBlock__Half.UPPER)
                .set(HINGE, (var1 & 1) > 0 ? DoorBlock__Hinge.RIGHT : DoorBlock__Hinge.LEFT)
                .set(POWERED, (var1 & 2) > 0)
            : this.defaultState()
                .set(HALF, DoorBlock__Half.LOWER)
                .set(FACING, Direction.byIdHorizontal(var1 & 3).counterClockwiseY())
                .set(OPEN, (var1 & 4) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        if (var1.get(HALF) == DoorBlock__Half.UPPER) {
            var2 |= 8;
            if (var1.get(HINGE) == DoorBlock__Hinge.RIGHT) {
                var2 |= 1;
            }

            if ((Boolean)var1.get(POWERED)) {
                var2 |= 2;
            }
        } else {
            var2 |= ((Direction)var1.get(FACING)).clockwiseY().getIdHorizontal();
            if ((Boolean)var1.get(OPEN)) {
                var2 |= 4;
            }
        }

        return var2;
    }

    protected static int getLowerHalfMetadata(int var0) {
        return var0 & 7;
    }

    public static boolean isOpen(WorldView var0, BlockPos var1) {
        return isOpen(getCombinedMetadata(var0, var1));
    }

    public static Direction getFacing(WorldView var0, BlockPos var1) {
        return getFacing(getCombinedMetadata(var0, var1));
    }

    public static Direction getFacing(int var0) {
        return Direction.byIdHorizontal(var0 & 3).counterClockwiseY();
    }

    protected static boolean isOpen(int var0) {
        return (var0 & 4) != 0;
    }

    protected static boolean isUpperHalf(int var0) {
        return (var0 & 8) != 0;
    }

    protected static boolean isRightHinge(int var0) {
        return (var0 & 16) != 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HALF, FACING, OPEN, HINGE, POWERED);
    }
}

