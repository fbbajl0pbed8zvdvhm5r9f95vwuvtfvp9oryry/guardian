package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2560;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class DoorBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", class_2560.HORIZONTAL);
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final EnumProperty HINGE = EnumProperty.of("hinge", DoorHinge.class);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final EnumProperty HALF = EnumProperty.of("half", DoubleBlockHalf.class);

    protected DoorBlock(Material var1) {
        super(var1);
        this.setDefaultState(
            this.stateManager
                .getDefaultState()
                .with(FACING, Direction.NORTH)
                .with(OPEN, false)
                .with(HINGE, DoorHinge.LEFT)
                .with(POWERED, false)
                .with(HALF, DoubleBlockHalf.LOWER)
        );
    }

    @Override
    public String getTranslatedName() {
        return CommonI18n.translate((this.getTranslationKey() + ".name").replaceAll("tile", "item"));
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean blocksMovement(BlockView var1, BlockPos var2) {
        return isOpen(getTotalData(var1, var2));
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getSelectionBox(World var1, BlockPos var2) {
        this.setBoundingBox(var1, var2);
        return super.getSelectionBox(var1, var2);
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        this.setBoundingBox(var1, var2);
        return super.getCollisionBox(var1, var2, var3);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        this.setBoundingBoxWithData(getTotalData(var1, var2));
    }

    private void setBoundingBoxWithData(int var1) {
        float var2 = 0.1875F;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F);
        Direction var3 = getDirection(var1);
        boolean var4 = isOpen(var1);
        boolean var5 = isHingeOnLeft(var1);
        if (var4) {
            if (var3 == Direction.EAST) {
                if (!var5) {
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
                } else {
                    this.setBoundingBox(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
                }
            } else if (var3 == Direction.SOUTH) {
                if (!var5) {
                    this.setBoundingBox(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                } else {
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
                }
            } else if (var3 == Direction.WEST) {
                if (!var5) {
                    this.setBoundingBox(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
                } else {
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
                }
            } else if (var3 == Direction.NORTH) {
                if (!var5) {
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
                } else {
                    this.setBoundingBox(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                }
            }
        } else if (var3 == Direction.EAST) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
        } else if (var3 == Direction.SOUTH) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
        } else if (var3 == Direction.WEST) {
            this.setBoundingBox(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else if (var3 == Direction.NORTH) {
            this.setBoundingBox(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (this.material == Material.IRON) {
            return true;
        }

        BlockPos var9 = var3.get(HALF) == DoubleBlockHalf.LOWER ? var2 : var2.down();
        BlockState var10 = var2.equals(var9) ? var3 : var1.getBlockState(var9);
        if (var10.getBlock() != this) {
            return false;
        }

        var3 = var10.withDefaultValue(OPEN);
        var1.setBlockState(var9, var3, 2);
        var1.onRenderRegionUpdate(var9, var2);
        var1.syncWorldEvent(var4, var3.get(OPEN) ? 1003 : 1006, var2, 0);
        return true;
    }

    public void activateDoor(World var1, BlockPos var2, boolean var3) {
        BlockState var4 = var1.getBlockState(var2);
        if (var4.getBlock() == this) {
            BlockPos var5 = var4.get(HALF) == DoubleBlockHalf.LOWER ? var2 : var2.down();
            BlockState var6 = var2 == var5 ? var4 : var1.getBlockState(var5);
            if (var6.getBlock() == this && (Boolean)var6.get(OPEN) != var3) {
                var1.setBlockState(var5, var6.with(OPEN, var3), 2);
                var1.onRenderRegionUpdate(var5, var2);
                var1.syncWorldEvent(null, var3 ? 1003 : 1006, var2, 0);
            }
        }
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (var3.get(HALF) == DoubleBlockHalf.UPPER) {
            BlockPos var5 = var2.down();
            BlockState var6 = var1.getBlockState(var5);
            if (var6.getBlock() != this) {
                var1.setAir(var2);
            } else if (var4 != this) {
                this.neighborUpdate(var1, var5, var6, var4);
            }
        } else {
            boolean var9 = false;
            BlockPos var10 = var2.up();
            BlockState var7 = var1.getBlockState(var10);
            if (var7.getBlock() != this) {
                var1.setAir(var2);
                var9 = true;
            }

            if (!World.isOpaque(var1, var2.down())) {
                var1.setAir(var2);
                var9 = true;
                if (var7.getBlock() == this) {
                    var1.setAir(var10);
                }
            }

            if (var9) {
                if (!var1.isClient) {
                    this.dropAsItem(var1, var2, var3, 0);
                }
            } else {
                boolean var8 = var1.isReceivingRedstonePower(var2) || var1.isReceivingRedstonePower(var10);
                if ((var8 || var4.emitsRedstonePower()) && var4 != this && var8 != (Boolean)var7.get(POWERED)) {
                    var1.setBlockState(var10, var7.with(POWERED, var8), 2);
                    if (var8 != (Boolean)var3.get(OPEN)) {
                        var1.setBlockState(var2, var3.with(OPEN, var8), 2);
                        var1.onRenderRegionUpdate(var2, var2);
                        var1.syncWorldEvent(null, var8 ? 1003 : 1006, var2, 0);
                    }
                }
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return var1.get(HALF) == DoubleBlockHalf.UPPER ? null : this.getItem();
    }

    @Override
    public BlockHitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        this.setBoundingBox(var1, var2);
        return super.rayTrace(var1, var2, var3, var4);
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return var2.getY() >= 255 ? false : World.isOpaque(var1, var2.down()) && super.canBePlacedAtPos(var1, var2) && super.canBePlacedAtPos(var1, var2.up());
    }

    @Override
    public int getPistonInteractionType() {
        return 1;
    }

    public static int getTotalData(BlockView var0, BlockPos var1) {
        BlockState var2 = var0.getBlockState(var1);
        int var3 = var2.getBlock().getData(var2);
        boolean var4 = isTopHalf(var3);
        BlockState var5 = var0.getBlockState(var1.down());
        int var6 = var5.getBlock().getData(var5);
        int var7 = var4 ? var6 : var3;
        BlockState var8 = var0.getBlockState(var1.up());
        int var9 = var8.getBlock().getData(var8);
        int var10 = var4 ? var3 : var9;
        boolean var11 = (var10 & 1) != 0;
        boolean var12 = (var10 & 2) != 0;
        return removeHalf(var7) | (var4 ? 8 : 0) | (var11 ? 16 : 0) | (var12 ? 32 : 0);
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
            return this == Blocks.DARK_OAK_DOOR ? Items.DARK_OAK_DOOR : Items.OAK_DOOR;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return this.getItem();
    }

    @Override
    public void onBreakByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        BlockPos var5 = var2.down();
        if (var4.abilities.creativeMode && var3.get(HALF) == DoubleBlockHalf.UPPER && var1.getBlockState(var5).getBlock() == this) {
            var1.setAir(var5);
        }
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        if (var1.get(HALF) == DoubleBlockHalf.LOWER) {
            BlockState var4 = var2.getBlockState(var3.up());
            if (var4.getBlock() == this) {
                var1 = var1.with(HINGE, var4.get(HINGE)).with(POWERED, var4.get(POWERED));
            }
        } else {
            BlockState var5 = var2.getBlockState(var3.down());
            if (var5.getBlock() == this) {
                var1 = var1.with(FACING, var5.get(FACING)).with(OPEN, var5.get(OPEN));
            }
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return (var1 & 8) > 0
            ? this.getDefaultState()
                .with(HALF, DoubleBlockHalf.UPPER)
                .with(HINGE, (var1 & 1) > 0 ? DoorHinge.RIGHT : DoorHinge.LEFT)
                .with(POWERED, (var1 & 2) > 0)
            : this.getDefaultState()
                .with(HALF, DoubleBlockHalf.LOWER)
                .with(FACING, Direction.fromHorizontal(var1 & 3).rotateYCounterclockwise())
                .with(OPEN, (var1 & 4) > 0);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        if (var1.get(HALF) == DoubleBlockHalf.UPPER) {
            var2 |= 8;
            if (var1.get(HINGE) == DoorHinge.RIGHT) {
                var2 |= 1;
            }

            if ((Boolean)var1.get(POWERED)) {
                var2 |= 2;
            }
        } else {
            var2 |= ((Direction)var1.get(FACING)).rotateYClockwise().getHorizontal();
            if ((Boolean)var1.get(OPEN)) {
                var2 |= 4;
            }
        }

        return var2;
    }

    protected static int removeHalf(int var0) {
        return var0 & 7;
    }

    public static boolean isOpen(BlockView var0, BlockPos var1) {
        return isOpen(getTotalData(var0, var1));
    }

    public static Direction getDirection(BlockView var0, BlockPos var1) {
        return getDirection(getTotalData(var0, var1));
    }

    public static Direction getDirection(int var0) {
        return Direction.fromHorizontal(var0 & 3).rotateYCounterclockwise();
    }

    protected static boolean isOpen(int var0) {
        return (var0 & 4) != 0;
    }

    protected static boolean isTopHalf(int var0) {
        return (var0 & 8) != 0;
    }

    protected static boolean isHingeOnLeft(int var0) {
        return (var0 & 16) != 0;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, HALF, FACING, OPEN, HINGE, POWERED);
    }
}

