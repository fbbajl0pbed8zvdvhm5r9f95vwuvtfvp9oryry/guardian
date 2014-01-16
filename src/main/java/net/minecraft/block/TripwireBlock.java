package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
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
    public TripwireBlock() {
        super(Material.DECORATION);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.15625F, 1.0F);
        this.setTicksRandomly(true);
    }

    @Override
    public int getTickRate(World var1) {
        return 10;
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

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public int getRenderType() {
        return 30;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.STRING;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.STRING;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        int var4 = var1.getBlockMetadata(var2);
        boolean var5 = (var4 & 2) == 2;
        boolean var6 = !World.hasSolidTop(var1, var2.down());
        if (var5 != var6) {
            this.dropItems(var1, var2, var4, 0);
            var1.removeBlock(var2);
        }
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
    public void onAdded(World var1, BlockPos var2) {
        int var3 = World.hasSolidTop(var1, var2.down()) ? 0 : 2;
        var1.setBlockMetadata(var2, var3, 3);
        this.updateTripwireHooks(var1, var2, var3);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        this.updateTripwireHooks(var1, var2, var4 | 1);
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, int var3, PlayerEntity var4) {
        if (!var1.isClient) {
            if (var4.getItemInHand() != null && var4.getItemInHand().getItem() == Items.SHEARS) {
                var1.setBlockMetadata(var2, var3 | 8, 4);
            }
        }
    }

    private void updateTripwireHooks(World var1, BlockPos var2, int var3) {
        for (int var4 = 0; var4 < 2; var4++) {
            Direction var5 = Direction.byIdHorizontal(var4);

            for (int var6 = 1; var6 < 42; var6++) {
                BlockPos var7 = var2.offset(var5, var6);
                Block var8 = var1.getBlock(var7);
                if (var8 == Blocks.TRIPWIRE_HOOK) {
                    int var9 = var1.getBlockMetadata(var7) & 3;
                    if (var9 == var5.getOpposite().getIdHorizontal()) {
                        Blocks.TRIPWIRE_HOOK.updateState(var1, var7, false, var1.getBlockMetadata(var7), true, var6, var3);
                    }
                    break;
                }

                if (var8 != Blocks.TRIPWIRE) {
                    break;
                }
            }
        }
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, Entity var3) {
        if (!var1.isClient) {
            if ((var1.getBlockMetadata(var2) & 1) != 1) {
                this.updateOutputState(var1, var2);
            }
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!var1.isClient) {
            if ((var1.getBlockMetadata(var2) & 1) == 1) {
                this.updateOutputState(var1, var2);
            }
        }
    }

    private void updateOutputState(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        boolean var4 = (var3 & 1) == 1;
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

        if (var5 && !var4) {
            var3 |= 1;
        }

        if (!var5 && var4) {
            var3 &= -2;
        }

        if (var5 != var4) {
            var1.setBlockMetadata(var2, var3, 3);
            this.updateTripwireHooks(var1, var2, var3);
        }

        if (var5) {
            var1.scheduleTick(var2, this, this.getTickRate(var1));
        }
    }

    @Environment(EnvType.CLIENT)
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
}

