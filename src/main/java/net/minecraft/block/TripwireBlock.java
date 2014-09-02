package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class TripwireBlock extends Block {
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
        this.setDefaultState(
            this.stateManager
                .getDefaultState()
                .with(POWERED, false)
                .with(SUSPENDED, false)
                .with(ATTACHED, false)
                .with(DISARMED, false)
                .with(NORTH, false)
                .with(EAST, false)
                .with(SOUTH, false)
                .with(WEST, false)
        );
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.15625F, 1.0F);
        this.setTickRandomly(true);
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        return var1.with(NORTH, isConnectedTo(var2, var3, var1, Direction.NORTH))
            .with(EAST, isConnectedTo(var2, var3, var1, Direction.EAST))
            .with(SOUTH, isConnectedTo(var2, var3, var1, Direction.SOUTH))
            .with(WEST, isConnectedTo(var2, var3, var1, Direction.WEST));
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.TRANSLUCENT;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.STRING;
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        boolean var5 = (Boolean)var3.get(SUSPENDED);
        boolean var6 = !World.isOpaque(var1, var2.down());
        if (var5 != var6) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.STRING;
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        boolean var4 = (Boolean)var3.get(ATTACHED);
        boolean var5 = (Boolean)var3.get(SUSPENDED);
        if (!var5) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.09375F, 1.0F);
        } else if (!var4) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        } else {
            this.setBoundingBox(0.0F, 0.0625F, 0.0F, 1.0F, 0.15625F, 1.0F);
        }
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        var3 = var3.with(SUSPENDED, !World.isOpaque(var1, var2.down()));
        var1.setBlockState(var2, var3, 3);
        this.update(var1, var2, var3);
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        this.update(var1, var2, var3.with(POWERED, true));
    }

    @Override
    public void onBreakByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        if (!var1.isClient) {
            if (var4.getMainHandStack() != null && var4.getMainHandStack().getItem() == Items.SHEARS) {
                var1.setBlockState(var2, var3.with(DISARMED, true), 4);
            }
        }
    }

    private void update(World var1, BlockPos var2, BlockState var3) {
        for (Direction var7 : new Direction[]{Direction.SOUTH, Direction.WEST}) {
            for (int var8 = 1; var8 < 42; var8++) {
                BlockPos var9 = var2.offset(var7, var8);
                BlockState var10 = var1.getBlockState(var9);
                if (var10.getBlock() == Blocks.TRIPWIRE_HOOK) {
                    if (var10.get(TripwireHookBlock.FACING) == var7.getOpposite()) {
                        Blocks.TRIPWIRE_HOOK.update(var1, var9, var10, false, true, var8, var3);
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
                this.updatePowered(var1, var2);
            }
        }
    }

    @Override
    public void onRandomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            if ((Boolean)var1.getBlockState(var2).get(POWERED)) {
                this.updatePowered(var1, var2);
            }
        }
    }

    private void updatePowered(World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        boolean var4 = (Boolean)var3.get(POWERED);
        boolean var5 = false;
        List var6 = var1.getEntitiesIn(
            null,
            new Box(
                var2.getX() + this.boundingBoxMinX,
                var2.getY() + this.boundingBoxMinY,
                var2.getZ() + this.boundingBoxMinZ,
                var2.getX() + this.boundingBoxMaxX,
                var2.getY() + this.boundingBoxMaxY,
                var2.getZ() + this.boundingBoxMaxZ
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
            var3 = var3.with(POWERED, var5);
            var1.setBlockState(var2, var3, 3);
            this.update(var1, var2, var3);
        }

        if (var5) {
            var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
        }
    }

    public static boolean isConnectedTo(BlockView var0, BlockPos var1, BlockState var2, Direction var3) {
        BlockPos var4 = var1.offset(var3);
        BlockState var5 = var0.getBlockState(var4);
        Block var6 = var5.getBlock();
        if (var6 == Blocks.TRIPWIRE_HOOK) {
            Direction var9 = var3.getOpposite();
            return var5.get(TripwireHookBlock.FACING) == var9;
        } else if (var6 == Blocks.TRIPWIRE) {
            boolean var7 = (Boolean)var2.get(SUSPENDED);
            boolean var8 = (Boolean)var5.get(SUSPENDED);
            return var7 == var8;
        } else {
            return false;
        }
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState()
            .with(POWERED, (var1 & 1) > 0)
            .with(SUSPENDED, (var1 & 2) > 0)
            .with(ATTACHED, (var1 & 4) > 0)
            .with(DISARMED, (var1 & 8) > 0);
    }

    @Override
    public int getData(BlockState var1) {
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
    protected StateManager appendProperties() {
        return new StateManager(this, POWERED, SUSPENDED, ATTACHED, DISARMED, NORTH, EAST, WEST, SOUTH);
    }
}

