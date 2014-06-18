package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TripwireBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "none",
        "n",
        "s",
        "ns",
        "e",
        "ne",
        "se",
        "nse",
        "w",
        "nw",
        "sw",
        "nsw",
        "ew",
        "new",
        "sew",
        "nsew",
        "suspended_none",
        "suspended_n",
        "suspended_s",
        "suspended_ns",
        "suspended_e",
        "suspended_ne",
        "suspended_se",
        "suspended_nse",
        "suspended_w",
        "suspended_nw",
        "suspended_sw",
        "suspended_nsw",
        "suspended_ew",
        "suspended_new",
        "suspended_sew",
        "suspended_nsew",
        "attached_none",
        "attached_n",
        "attached_s",
        "attached_ns",
        "attached_e",
        "attached_ne",
        "attached_se",
        "attached_nse",
        "attached_w",
        "attached_nw",
        "attached_sw",
        "attached_nsw",
        "attached_ew",
        "attached_new",
        "attached_sew",
        "attached_nsew",
        "attached_suspended_none",
        "attached_suspended_n",
        "attached_suspended_s",
        "attached_suspended_ns",
        "attached_suspended_e",
        "attached_suspended_ne",
        "attached_suspended_se",
        "attached_suspended_nse",
        "attached_suspended_w",
        "attached_suspended_nw",
        "attached_suspended_sw",
        "attached_suspended_nsw",
        "attached_suspended_ew",
        "attached_suspended_new",
        "attached_suspended_sew",
        "attached_suspended_nsew"
    );
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty SUSPENDED = BooleanProperty.of("suspended");
    public static final BooleanProperty ATTACHED = BooleanProperty.of("attached");
    public static final BooleanProperty DISARMED = BooleanProperty.of("disarmed");
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");

    public TripwireBlock() {
        super(Material.DECORATION);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.15625F, 1.0F);
        this.setTicksRandomly(true);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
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

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.STRING;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        boolean var5 = (Boolean)var3.get(SUSPENDED);
        boolean var6 = !World.hasSolidTop(var1, var2.down());
        if (var5 != var6) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.STRING;
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        boolean var4 = (var3 & 4) == 4;
        boolean var5 = (var3 & 2) == 2;
        if (!var5) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.09375F, 1.0F);
        } else if (!var4) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0625F, 0.0F, 1.0F, 0.15625F, 1.0F);
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        var3 = var3.set(SUSPENDED, !World.hasSolidTop(var1, var2.down()));
        var1.setBlockState(var2, var3, 3);
        this.updateTripwireHooks(var1, var2, var3);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        this.updateTripwireHooks(var1, var2, var3.set(POWERED, true));
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        if (!var1.isClient) {
            if (var4.getItemInHand() != null && var4.getItemInHand().getItem() == Items.SHEARS) {
                var1.setBlockState(var2, var3.set(DISARMED, true), 4);
            }
        }
    }

    private void updateTripwireHooks(World var1, BlockPos var2, BlockState var3) {
        for (Direction var7 : new Direction[]{Direction.SOUTH, Direction.WEST}) {
            for (int var8 = 1; var8 < 42; var8++) {
                BlockPos var9 = var2.offset(var7, var8);
                BlockState var10 = var1.getBlockState(var9);
                if (var10.getBlock() == Blocks.TRIPWIRE_HOOK) {
                    if (var10.get(TripwireHookBlock.FACING) == var7.getOpposite()) {
                        Blocks.TRIPWIRE_HOOK.updateState(var1, var9, var10, false, true, var8, var3);
                    }
                    break;
                }

                if (var10.getBlock() != Blocks.TRIPWIRE) {
                    break;
                }
            }
        }
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        if (!var1.isClient) {
            if (!(Boolean)var3.get(POWERED)) {
                this.updateOutputState(var1, var2);
            }
        }
    }

    @Override
    public void randomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            if ((var1.getBlockMetadata(var2) & 1) == 1) {
                this.updateOutputState(var1, var2);
            }
        }
    }

    private void updateOutputState(World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        boolean var4 = (Boolean)var3.get(POWERED);
        boolean var5 = false;
        List var6 = var1.getEntities(
            null,
            new Box(
                var2.getX() + this.minX,
                var2.getY() + this.minY,
                var2.getZ() + this.minZ,
                var2.getX() + this.maxX,
                var2.getY() + this.maxY,
                var2.getZ() + this.maxZ
            )
        );
        if (!var6.isEmpty()) {
            for (Entity var8 : var6) {
                if (!var8.canAvoidTraps()) {
                    var5 = true;
                    break;
                }
            }
        }

        if (var5 != var4) {
            var3 = var3.set(POWERED, var5);
            var1.setBlockState(var2, var3, 3);
            this.updateTripwireHooks(var1, var2, var3);
        }

        if (var5) {
            var1.scheduleTick(var2, this, this.getTickRate(var1));
        }
    }

    public static boolean shouldConnectTo(WorldView var0, BlockPos var1, int var2, Direction var3) {
        BlockPos var4 = var1.offset(var3);
        Block var5 = var0.getBlock(var4);
        boolean var6 = (var2 & 2) == 2;
        if (var5 == Blocks.TRIPWIRE_HOOK) {
            return Direction.byIdHorizontal(var0.getBlockMetadata(var4) & 3) == var3.getOpposite();
        } else if (var5 == Blocks.TRIPWIRE) {
            int var7 = var0.getBlockMetadata(var4);
            boolean var8 = (var7 & 2) == 2;
            return var6 == var8;
        } else {
            return false;
        }
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState()
            .set(POWERED, (var3 & 1) > 0)
            .set(SUSPENDED, (var3 & 2) > 0)
            .set(ATTACHED, (var3 & 4) > 0)
            .set(DISARMED, (var3 & 8) > 0)
            .set(NORTH, shouldConnectTo(var1, var2, var3, Direction.NORTH))
            .set(EAST, shouldConnectTo(var1, var2, var3, Direction.EAST))
            .set(SOUTH, shouldConnectTo(var1, var2, var3, Direction.SOUTH))
            .set(WEST, shouldConnectTo(var1, var2, var3, Direction.WEST));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        byte var2 = 0;
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 1;
        }

        if ((Boolean)var1.get(SUSPENDED)) {
            var2 |= 2;
        }

        if ((Boolean)var1.get(ATTACHED)) {
            var2 |= 4;
        }

        if ((Boolean)var1.get(DISARMED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, POWERED, SUSPENDED, ATTACHED, DISARMED, NORTH, EAST, WEST, SOUTH);
    }
}

