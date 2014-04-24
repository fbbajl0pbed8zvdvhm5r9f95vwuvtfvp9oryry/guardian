package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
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
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.FlippedSprite;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DoorBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "bottom_lh_closed_east",
        "bottom_lh_closed_south",
        "bottom_lh_closed_west",
        "bottom_lh_closed_north",
        "bottom_rh_closed_east",
        "bottom_rh_closed_south",
        "bottom_rh_closed_west",
        "bottom_rh_closed_north",
        "bottom_lh_open_east",
        "bottom_lh_open_south",
        "bottom_lh_open_west",
        "bottom_lh_open_north",
        "bottom_rh_open_east",
        "bottom_rh_open_south",
        "bottom_rh_open_west",
        "bottom_rh_open_north",
        "top_lh_closed_east",
        "top_lh_closed_south",
        "top_lh_closed_west",
        "top_lh_closed_north",
        "top_rh_closed_east",
        "top_rh_closed_south",
        "top_rh_closed_west",
        "top_rh_closed_north",
        "top_lh_open_east",
        "top_lh_open_south",
        "top_lh_open_west",
        "top_lh_open_north",
        "top_rh_open_east",
        "top_rh_open_south",
        "top_rh_open_west",
        "top_rh_open_north"
    );
    private static final DirectionProperty FACING = DirectionProperty.of("facing");
    private static final BooleanProperty OPEN = BooleanProperty.of("open");
    private static final EnumProperty HINGE = EnumProperty.of("hinge", DoorBlock__Hinge.class);
    private static final BooleanProperty POWERED = BooleanProperty.of("powered");
    private static final EnumProperty HALF = EnumProperty.of("half", DoorBlock__Half.class);
    @Environment(EnvType.CLIENT)
    private Sprite[] spriteUpper;
    @Environment(EnvType.CLIENT)
    private Sprite[] spriteLower;

    protected DoorBlock(Material var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 != Direction.UP && var1 != Direction.DOWN) {
            boolean var3 = isRightHinge(var2);
            if (isOpen(var2)) {
                var3 = !var3;
            }

            int var4 = var3 ? 1 : 0;
            return isUpperHalf(var2) ? this.spriteUpper[var4] : this.spriteLower[var4];
        } else {
            return this.spriteLower[0];
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(WorldView var1, BlockPos var2, Direction var3) {
        int var4 = getCombinedMetadata(var1, var2);
        return this.getSprite(var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.spriteUpper = new Sprite[2];
        this.spriteLower = new Sprite[2];
        this.spriteUpper[0] = var1.registerSprite(this.getSpriteName() + "_upper");
        this.spriteLower[0] = var1.registerSprite(this.getSpriteName() + "_lower");
        this.spriteUpper[1] = new FlippedSprite(this.spriteUpper[0], true, false);
        this.spriteLower[1] = new FlippedSprite(this.spriteLower[0], true, false);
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

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getCollisionShape(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getOutlineShape(var1, var2);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.updateShape(getCombinedMetadata(var1, var2));
    }

    public void updatePoweredState(World var1, BlockPos var2, boolean var3) {
        int var4 = getCombinedMetadata(var1, var2);
        if (isPowered(var4) != var3) {
            BlockPos var5 = isUpperHalf(var4) ? var2 : var2.up();
            int var6 = var1.getBlockMetadata(var5);
            var6 ^= 2;
            var1.setBlockMetadata(var5, var6, 2);
        }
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
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (this.material == Material.IRON) {
            return true;
        }

        int var8 = getCombinedMetadata(var1, var2);
        BlockPos var9 = var2;
        if (isUpperHalf(var8)) {
            var9 = var2.down();
        }

        int var10 = getLowerHalfMetadata(var8) ^ 4;
        var1.setBlockMetadata(var9, var10, 2);
        var1.notifyRegionChanged(var9, var2);
        var1.doEvent(var3, 1003, var2, 0);
        return true;
    }

    public void updateOpenState(World var1, BlockPos var2, boolean var3) {
        int var4 = getCombinedMetadata(var1, var2);
        if (isOpen(var4) != var3) {
            BlockPos var5 = var2;
            if (isUpperHalf(var4)) {
                var5 = var2.down();
            }

            int var6 = getLowerHalfMetadata(var4) ^ 4;
            var1.setBlockMetadata(var5, var6, 2);
            var1.notifyRegionChanged(var5, var2);
            var1.doEvent(null, 1003, var2, 0);
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        int var4 = var1.getBlockMetadata(var2);
        if (isUpperHalf(var4)) {
            BlockPos var5 = var2.down();
            if (var1.getBlock(var5) != this) {
                var1.removeBlock(var2);
            }

            if (var3 != this) {
                this.neighborChanged(var1, var5, var3);
            }
        } else {
            boolean var9 = false;
            BlockPos var6 = var2.up();
            Block var7 = var1.getBlock(var6);
            if (var7 != this) {
                var1.removeBlock(var2);
                var9 = true;
            }

            if (!World.hasSolidTop(var1, var2.down())) {
                var1.removeBlock(var2);
                var9 = true;
                if (var7 == this) {
                    var1.removeBlock(var6);
                }
            }

            if (var9) {
                if (!var1.isClient) {
                    this.dropItems(var1, var2, var4, 0);
                }
            } else {
                boolean var8 = var1.hasNeighborSignal(var2) || var1.hasNeighborSignal(var6);
                if ((var8 || var3.isSignalSource()) && var3 != this && var8 != isPowered(var1, var2)) {
                    this.updatePoweredState(var1, var2, var8);
                    this.updateOpenState(var1, var2, var8);
                }
            }
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        if (isUpperHalf(var1)) {
            return null;
        } else {
            return this.material == Material.IRON ? Items.IRON_DOOR : Items.WOODEN_DOOR;
        }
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
        int var2 = var0.getBlockMetadata(var1);
        boolean var3 = isUpperHalf(var2);
        int var4 = var3 ? var0.getBlockMetadata(var1.down()) : var2;
        int var5 = var3 ? var2 : var0.getBlockMetadata(var1.up());
        boolean var6 = (var5 & 1) != 0;
        boolean var7 = (var5 & 2) != 0;
        return getLowerHalfMetadata(var4) | (var3 ? 8 : 0) | (var6 ? 16 : 0) | (var7 ? 32 : 0);
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, int var3, PlayerEntity var4) {
        BlockPos var5 = var2.down();
        if (var4.abilities.creativeMode && isUpperHalf(var3) && var1.getBlock(var5) == this) {
            var1.removeBlock(var5);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return this.material == Material.IRON ? Items.IRON_DOOR : Items.WOODEN_DOOR;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    public static int getMetadataClosedLowerHalf(Direction var0) {
        return var0.clockwiseY().getIdHorizontal();
    }

    protected static int getLowerHalfMetadata(int var0) {
        return var0 & 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        int var5 = getCombinedMetadata(var1, var2);
        var4.put(FACING, getFacing(var5));
        var4.put(OPEN, isOpen(var5));
        var4.put(HINGE, isRightHinge(var5) ? DoorBlock__Hinge.RIGHT : DoorBlock__Hinge.LEFT);
        var4.put(POWERED, isPowered(var5));
        var4.put(HALF, isUpperHalf(var5) ? DoorBlock__Half.UPPER : DoorBlock__Half.LOWER);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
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
            if ((Boolean)var1.get(OPEN)) {
                var2 |= 4;
            }

            var2 |= getMetadataClosedLowerHalf((Direction)var1.get(FACING));
        }

        return var2;
    }

    public static boolean isOpen(WorldView var0, BlockPos var1) {
        return isOpen(getCombinedMetadata(var0, var1));
    }

    public static boolean isPowered(WorldView var0, BlockPos var1) {
        return isPowered(getCombinedMetadata(var0, var1));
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

    protected static boolean isPowered(int var0) {
        return (var0 & 32) != 0;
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

