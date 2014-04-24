package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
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
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TrapdoorBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("bottom", "top", "open_n", "open_s", "open_w", "open_e");
    private static final DirectionProperty FACING = DirectionProperty.of("facing", new TrapdoorBlock__26097651());
    private static final BooleanProperty OPEN = BooleanProperty.of("open");
    private static final EnumProperty HALF = EnumProperty.of("half", TrapdoorBlock__Half.class);

    protected TrapdoorBlock(Material var1) {
        super(var1);
        float var2 = 0.5F;
        float var3 = 1.0F;
        this.setShape(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var3, 0.5F + var2);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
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
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return !isOpen(var1.getBlockMetadata(var2));
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getOutlineShape(var1, var2);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getCollisionShape(var1, var2);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.updateShape(var1.getBlockMetadata(var2));
    }

    @Override
    public void resetShape() {
        float var1 = 0.1875F;
        this.setShape(0.0F, 0.5F - var1 / 2.0F, 0.0F, 1.0F, 0.5F + var1 / 2.0F, 1.0F);
    }

    public void updateShape(int var1) {
        float var2 = 0.1875F;
        if ((var1 & 8) != 0) {
            this.setShape(0.0F, 1.0F - var2, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, var2, 1.0F);
        }

        if (isOpen(var1)) {
            if ((var1 & 3) == 0) {
                this.setShape(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
            }

            if ((var1 & 3) == 1) {
                this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
            }

            if ((var1 & 3) == 2) {
                this.setShape(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            }

            if ((var1 & 3) == 3) {
                this.setShape(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public void startMining(World var1, BlockPos var2, PlayerEntity var3) {
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (this.material == Material.IRON) {
            return true;
        }

        int var8 = var1.getBlockMetadata(var2);
        var1.setBlockMetadata(var2, var8 ^ 4, 2);
        var1.doEvent(var3, 1003, var2, 0);
        return true;
    }

    public void setOpenState(World var1, BlockPos var2, boolean var3) {
        int var4 = var1.getBlockMetadata(var2);
        boolean var5 = (var4 & 4) > 0;
        if (var5 != var3) {
            var1.setBlockMetadata(var2, var4 ^ 4, 2);
            var1.doEvent(null, 1003, var2, 0);
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!var1.isClient) {
            int var4 = var1.getBlockMetadata(var2);
            BlockPos var5 = var2;
            if ((var4 & 3) == 0) {
                var5 = var5.south();
            }

            if ((var4 & 3) == 1) {
                var5 = var5.north();
            }

            if ((var4 & 3) == 2) {
                var5 = var5.east();
            }

            if ((var4 & 3) == 3) {
                var5 = var5.west();
            }

            if (!canBePlacedOn(var1.getBlock(var5))) {
                var1.removeBlock(var2);
                this.dropItems(var1, var2, var4, 0);
            }

            boolean var6 = var1.hasNeighborSignal(var2);
            if (var6 || var3.isSignalSource()) {
                this.setOpenState(var1, var2, var6);
            }
        }
    }

    @Override
    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        this.updateShape(var1, var2);
        return super.rayTrace(var1, var2, var3, var4);
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        byte var8 = 0;
        if (var3 == Direction.NORTH) {
            var8 = 0;
        }

        if (var3 == Direction.SOUTH) {
            var8 = 1;
        }

        if (var3 == Direction.WEST) {
            var8 = 2;
        }

        if (var3 == Direction.EAST) {
            var8 = 3;
        }

        if (var3 != Direction.UP && var3 != Direction.DOWN && var5 > 0.5F) {
            var8 |= 8;
        }

        return var8;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        return !var3.getAxis().isVertical() && canBePlacedOn(var1.getBlock(var2.offset(var3.getOpposite())));
    }

    public static boolean isOpen(int var0) {
        return (var0 & 4) != 0;
    }

    @Environment(EnvType.CLIENT)
    protected static Direction getFacing(int var0) {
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

    @Environment(EnvType.CLIENT)
    protected static int getMetadataClosed(Direction var0) {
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

    private static boolean canBePlacedOn(Block var0) {
        return var0.material.isSolidBlocking() && var0.isCube() || var0 == Blocks.GLOWSTONE || var0 instanceof SlabBlock || var0 instanceof StairsBlock;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, OPEN, HALF);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, getFacing(var3));
        var4.put(OPEN, isOpen(var3));
        var4.put(HALF, (var3 & 8) == 0 ? TrapdoorBlock__Half.BOTTOM : TrapdoorBlock__Half.TOP);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= getMetadataClosed((Direction)var1.get(FACING));
        if ((Boolean)var1.get(OPEN)) {
            var2 |= 4;
        }

        if (var1.get(HALF) == TrapdoorBlock__Half.TOP) {
            var2 |= 8;
        }

        return var2;
    }
}

