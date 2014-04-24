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
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TripwireHookBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "north",
        "south",
        "west",
        "east",
        "attached_north",
        "attached_south",
        "attached_west",
        "attached_east",
        "attached_suspended_north",
        "attached_suspended_south",
        "attached_suspended_west",
        "attached_suspended_east",
        "powered_north",
        "powered_south",
        "powered_west",
        "powered_east",
        "attached_powered_north",
        "attached_powered_south",
        "attached_powered_west",
        "attached_powered_east",
        "attached_suspended_powered_north",
        "attached_suspended_powered_south",
        "attached_suspended_powered_west",
        "attached_suspended_powered_east"
    );
    public static final DirectionProperty FACING = DirectionProperty.of("facing", new TripwireHookBlock__51038765());
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty ATTACHED = BooleanProperty.of("attached");

    public TripwireHookBlock() {
        super(Material.DECORATION);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setTicksRandomly(true);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        return null;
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
    public int getRenderType() {
        return 3;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.NORTH) {
            return Blocks.PLANKS.getSprite(var1, 0);
        } else {
            return var1 == Direction.SOUTH ? Blocks.TRIPWIRE.getSprite(var1, 0) : this.sprite;
        }
    }

    @Override
    public int getTickRate(World var1) {
        return 10;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        return var3.getAxis().isHorizontal() && var1.getBlock(var2.offset(var3.getOpposite())).isSolid();
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        for (Direction var6 : Direction__Plane.HORIZONTAL.get()) {
            if (var1.getBlock(var2.offset(var6)).isSolid()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        return var3.getIdHorizontal();
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, int var3) {
        this.updateState(var1, var2, false, var3, false, -1, 0);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (var3 != this) {
            if (this.canSurviveOrBreak(var1, var2)) {
                int var4 = var1.getBlockMetadata(var2);
                Direction var5 = Direction.byIdHorizontal(var4 & 3);
                if (!var1.getBlock(var2.offset(var5.getOpposite())).isSolid()) {
                    this.dropItems(var1, var2, var4, 0);
                    var1.removeBlock(var2);
                }
            }
        }
    }

    public void updateState(World var1, BlockPos var2, boolean var3, int var4, boolean var5, int var6, int var7) {
        Direction var8 = Direction.byIdHorizontal(var4 & 3);
        boolean var9 = (var4 & 4) == 4;
        boolean var10 = (var4 & 8) == 8;
        boolean var11 = !var3;
        boolean var12 = false;
        boolean var13 = !World.hasSolidTop(var1, var2.down());
        int var14 = 0;
        int[] var15 = new int[42];

        for (int var16 = 1; var16 < 42; var16++) {
            BlockPos var17 = var2.offset(var8, var16);
            Block var18 = var1.getBlock(var17);
            if (var18 == Blocks.TRIPWIRE_HOOK) {
                int var31 = var1.getBlockMetadata(var17);
                if ((var31 & 3) == var8.getOpposite().getIdHorizontal()) {
                    var14 = var16;
                }
                break;
            }

            if (var18 != Blocks.TRIPWIRE && var16 != var6) {
                var15[var16] = -1;
                var11 = false;
            } else {
                int var19 = var16 == var6 ? var7 : var1.getBlockMetadata(var17);
                boolean var20 = (var19 & 8) != 8;
                boolean var21 = (var19 & 1) == 1;
                boolean var22 = (var19 & 2) == 2;
                var11 &= var22 == var13;
                var12 |= var20 && var21;
                var15[var16] = var19;
                if (var16 == var6) {
                    var1.scheduleTick(var2, this, this.getTickRate(var1));
                    var11 &= var20;
                }
            }
        }

        var11 &= var14 > 1;
        var12 &= var11;
        int var26 = (var11 ? 4 : 0) | (var12 ? 8 : 0);
        var4 = var8.getIdHorizontal() | var26;
        if (var14 > 0) {
            BlockPos var27 = var2.offset(var8, var14);
            int var29 = var8.getOpposite().getIdHorizontal();
            var1.setBlockMetadata(var27, var29 | var26, 3);
            this.updateNeighbors(var1, var27, var29);
            this.playClickSound(var1, var27, var11, var12, var9, var10);
        }

        this.playClickSound(var1, var2, var11, var12, var9, var10);
        if (!var3) {
            var1.setBlockMetadata(var2, var4, 3);
            if (var5) {
                this.updateNeighbors(var1, var2, var8.getIdHorizontal());
            }
        }

        if (var9 != var11) {
            for (int var28 = 1; var28 < var14; var28++) {
                BlockPos var30 = var2.offset(var8, var28);
                int var32 = var15[var28];
                if (var32 >= 0) {
                    if (var11) {
                        var32 |= 4;
                    } else {
                        var32 &= -5;
                    }

                    var1.setBlockMetadata(var30, var32, 3);
                }
            }
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        this.updateState(var1, var2, false, var1.getBlockMetadata(var2), true, -1, 0);
    }

    private void playClickSound(World var1, BlockPos var2, boolean var3, boolean var4, boolean var5, boolean var6) {
        if (var4 && !var6) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.4F, 0.6F);
        } else if (!var4 && var6) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.4F, 0.5F);
        } else if (var3 && !var5) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.4F, 0.7F);
        } else if (!var3 && var5) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.bowhit", 0.4F, 1.2F / (var1.random.nextFloat() * 0.2F + 0.9F));
        }
    }

    private void updateNeighbors(World var1, BlockPos var2, int var3) {
        var1.updateNeighbors(var2, this);
        var1.updateNeighbors(var2.offset(Direction.byIdHorizontal(var3).getOpposite()), this);
    }

    private boolean canSurviveOrBreak(World var1, BlockPos var2) {
        if (!this.canBePlaced(var1, var2)) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2) & 3;
        float var4 = 0.1875F;
        switch (Direction.byIdHorizontal(var3)) {
            case EAST:
                this.setShape(0.0F, 0.2F, 0.5F - var4, var4 * 2.0F, 0.8F, 0.5F + var4);
                break;
            case WEST:
                this.setShape(1.0F - var4 * 2.0F, 0.2F, 0.5F - var4, 1.0F, 0.8F, 0.5F + var4);
                break;
            case SOUTH:
                this.setShape(0.5F - var4, 0.2F, 0.0F, 0.5F + var4, 0.8F, var4 * 2.0F);
                break;
            case NORTH:
                this.setShape(0.5F - var4, 0.2F, 1.0F - var4 * 2.0F, 0.5F + var4, 0.8F, 1.0F);
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        boolean var5 = (var4 & 4) == 4;
        boolean var6 = (var4 & 8) == 8;
        if (var5 || var6) {
            this.updateState(var1, var2, true, var4, false, -1, 0);
        }

        if (var6) {
            var1.updateNeighbors(var2, this);
            var1.updateNeighbors(var2.offset(Direction.byIdHorizontal(var4 & 3).getOpposite()), this);
        }

        super.onRemoved(var1, var2, var3, var4);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        return (var1.getBlockMetadata(var2) & 8) == 8 ? 15 : 0;
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, Direction var3) {
        int var4 = var1.getBlockMetadata(var2);
        if ((var4 & 8) != 8) {
            return 0;
        } else {
            return Direction.byIdHorizontal(var4 & 3) == var3 ? 15 : 0;
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, Direction.byIdHorizontal(var3 & 3));
        var4.put(POWERED, (var3 & 8) > 0);
        var4.put(ATTACHED, (var3 & 4) > 0);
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

        if ((Boolean)var1.get(ATTACHED)) {
            var2 |= 4;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, POWERED, ATTACHED);
    }
}

