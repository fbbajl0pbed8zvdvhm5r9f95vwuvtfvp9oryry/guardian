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
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FenceGateBlock extends HorizontalFacingBlock {
    protected static final List MODEL_VARIANTS = Lists.newArrayList(
        "inventory",
        "closed_south",
        "closed_west",
        "closed_north",
        "closed_east",
        "open_south",
        "open_west",
        "open_north",
        "open_east",
        "wall_closed_south",
        "wall_closed_west",
        "wall_closed_north",
        "wall_closed_east",
        "wall_open_south",
        "wall_open_west",
        "wall_open_north",
        "wall_open_east"
    );
    private static final BooleanProperty OPEN = BooleanProperty.of("open");
    private static final BooleanProperty POWERED = BooleanProperty.of("powered");

    public FenceGateBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return Blocks.PLANKS.getSprite(var1);
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return !var1.getBlock(var2.down()).getMaterial().isSolid() ? false : super.canBePlaced(var1, var2);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        if (isOpen(var3)) {
            return null;
        }

        Direction var4 = getFacing(var3);
        return var4 != Direction.NORTH && var4 != Direction.SOUTH
            ? new Box(var2.getX() + 0.375F, var2.getY(), var2.getZ(), var2.getX() + 0.625F, var2.getY() + 1.5F, var2.getZ() + 1)
            : new Box(var2.getX(), var2.getY(), var2.getZ() + 0.375F, var2.getX() + 1, var2.getY() + 1.5F, var2.getZ() + 0.625F);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        Direction var3 = getFacing(var1.getBlockMetadata(var2));
        if (var3 != Direction.NORTH && var3 != Direction.SOUTH) {
            this.setShape(0.375F, 0.0F, 0.0F, 0.625F, 1.0F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.375F, 1.0F, 1.0F, 0.625F);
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
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return isOpen(var1.getBlockMetadata(var2));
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
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        int var5 = (MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 3) % 4;
        var1.setBlockMetadata(var2, var5, 2);
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        int var8 = var1.getBlockMetadata(var2);
        if (isOpen(var8)) {
            var1.setBlockMetadata(var2, var8 & -5, 2);
        } else {
            int var9 = (MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 3) % 4;
            int var10 = getFacing(var8).getIdHorizontal();
            if (var10 == (var9 + 2) % 4) {
                var8 = var9;
            }

            var1.setBlockMetadata(var2, var8 | 4, 2);
        }

        var1.doEvent(var3, 1003, var2, 0);
        return true;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!var1.isClient) {
            int var4 = var1.getBlockMetadata(var2);
            boolean var5 = var1.hasNeighborSignal(var2);
            if (var5 || var3.isSignalSource()) {
                if (var5 && !isOpen(var4) && !isPowered(var4)) {
                    var1.setBlockMetadata(var2, var4 | 12, 2);
                    var1.doEvent(null, 1003, var2, 0);
                } else if (!var5 && isOpen(var4) && isPowered(var4)) {
                    var1.setBlockMetadata(var2, var4 & -13, 2);
                    var1.doEvent(null, 1003, var2, 0);
                } else if (var5 && isOpen(var4) && !isPowered(var4)) {
                    var1.setBlockMetadata(var2, var4 | 12, 2);
                }
            }
        }
    }

    public static boolean isOpen(int var0) {
        return (var0 & 4) != 0;
    }

    public static boolean isPowered(int var0) {
        return (var0 & 8) != 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, OPEN, POWERED);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, getFacing(var3));
        var4.put(OPEN, (var3 & 4) != 0);
        var4.put(POWERED, (var3 & 8) != 0);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        if ((Boolean)var1.get(OPEN)) {
            var2 |= 4;
        }

        return var2;
    }
}

