package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2221;
import net.minecraft.class_2560;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class TrapdoorBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", class_2560.HORIZONTAL);
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final EnumProperty HALF = EnumProperty.of("half", class_2221.class);

    protected TrapdoorBlock(Material var1) {
        super(var1);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(OPEN, false).with(HALF, class_2221.BOTTOM));
        float var2 = 0.5F;
        float var3 = 1.0F;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        this.setItemGroup(ItemGroup.REDSTONE);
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
    public boolean blocksMovement(BlockView var1, BlockPos var2) {
        return !(Boolean)var1.getBlockState(var2).get(OPEN);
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
        this.setTrapdoorBoundingBox(var1.getBlockState(var2));
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.1875F;
        this.setBoundingBox(0.0F, 0.40625F, 0.0F, 1.0F, 0.59375F, 1.0F);
    }

    public void setTrapdoorBoundingBox(BlockState var1) {
        if (var1.getBlock() == this) {
            boolean var2 = var1.get(HALF) == class_2221.TOP;
            Boolean var3 = (Boolean)var1.get(OPEN);
            Direction var4 = (Direction)var1.get(FACING);
            float var5 = 0.1875F;
            if (var2) {
                this.setBoundingBox(0.0F, 0.8125F, 0.0F, 1.0F, 1.0F, 1.0F);
            } else {
                this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.1875F, 1.0F);
            }

            if (var3) {
                if (var4 == Direction.NORTH) {
                    this.setBoundingBox(0.0F, 0.0F, 0.8125F, 1.0F, 1.0F, 1.0F);
                }

                if (var4 == Direction.SOUTH) {
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.1875F);
                }

                if (var4 == Direction.WEST) {
                    this.setBoundingBox(0.8125F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                }

                if (var4 == Direction.EAST) {
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 0.1875F, 1.0F, 1.0F);
                }
            }
        }
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (this.material == Material.IRON) {
            return true;
        }

        var3 = var3.withDefaultValue(OPEN);
        var1.setBlockState(var2, var3, 2);
        var1.syncWorldEvent(var4, var3.get(OPEN) ? 1003 : 1006, var2, 0);
        return true;
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            BlockPos var5 = var2.offset(((Direction)var3.get(FACING)).getOpposite());
            if (!canBePlacedAdjacent(var1.getBlockState(var5).getBlock())) {
                var1.setAir(var2);
                this.dropAsItem(var1, var2, var3, 0);
            } else {
                boolean var6 = var1.isReceivingRedstonePower(var2);
                if (var6 || var4.emitsRedstonePower()) {
                    boolean var7 = (Boolean)var3.get(OPEN);
                    if (var7 != var6) {
                        var1.setBlockState(var2, var3.with(OPEN, var6), 2);
                        var1.syncWorldEvent(null, var6 ? 1003 : 1006, var2, 0);
                    }
                }
            }
        }
    }

    @Override
    public BlockHitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        this.setBoundingBox(var1, var2);
        return super.rayTrace(var1, var2, var3, var4);
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        BlockState var9 = this.getDefaultState();
        if (var3.method_10538().method_10546()) {
            var9 = var9.with(FACING, var3).with(OPEN, false);
            var9 = var9.with(HALF, var5 > 0.5F ? class_2221.TOP : class_2221.BOTTOM);
        }

        return var9;
    }

    @Override
    public boolean canBePlacedAdjacent(World var1, BlockPos var2, Direction var3) {
        return !var3.method_10538().method_10545() && canBePlacedAdjacent(var1.getBlockState(var2.offset(var3.getOpposite())).getBlock());
    }

    protected static Direction getDirection(int var0) {
        switch (var0 & 3) {
            case 0:
                return Direction.NORTH;
            case 1:
                return Direction.SOUTH;
            case 2:
                return Direction.WEST;
            case 3:
            default:
                return Direction.EAST;
        }
    }

    protected static int getDirectionData(Direction var0) {
        switch (var0) {
            case NORTH:
                return 0;
            case SOUTH:
                return 1;
            case WEST:
                return 2;
            case EAST:
            default:
                return 3;
        }
    }

    private static boolean canBePlacedAdjacent(Block var0) {
        return var0.material.isOpaque() && var0.renderAsNormalBlock() || var0 == Blocks.GLOWSTONE || var0 instanceof SlabBlock || var0 instanceof StairsBlock;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState()
            .with(FACING, getDirection(var1))
            .with(OPEN, (var1 & 4) != 0)
            .with(HALF, (var1 & 8) == 0 ? class_2221.BOTTOM : class_2221.TOP);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= getDirectionData((Direction)var1.get(FACING));
        if ((Boolean)var1.get(OPEN)) {
            var2 |= 4;
        }

        if (var1.get(HALF) == class_2221.TOP) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, OPEN, HALF);
    }
}

