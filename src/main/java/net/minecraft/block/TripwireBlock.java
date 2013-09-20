package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Facings;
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
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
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
    public int getRenderLayer() {
        return 1;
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
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Items.STRING;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        boolean var7 = (var6 & 2) == 2;
        boolean var8 = !World.hasSolidTop(var1, var2, var3 - 1, var4);
        if (var7 != var8) {
            this.dropItems(var1, var2, var3, var4, var6, 0);
            var1.removeBlock(var2, var3, var4);
        }
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        boolean var6 = (var5 & 4) == 4;
        boolean var7 = (var5 & 2) == 2;
        if (!var7) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.09375F, 1.0F);
        } else if (!var6) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0625F, 0.0F, 1.0F, 0.15625F, 1.0F);
        }
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        int var5 = World.hasSolidTop(var1, var2, var3 - 1, var4) ? 0 : 2;
        var1.setBlockMetadata(var2, var3, var4, var5, 3);
        this.updateTripwireHooks(var1, var2, var3, var4, var5);
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        this.updateTripwireHooks(var1, var2, var3, var4, var6 | 1);
    }

    @Override
    public void beforeMinedByPlayer(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        if (!var1.isMultiplayer) {
            if (var6.getItemInHand() != null && var6.getItemInHand().getItem() == Items.SHEARS) {
                var1.setBlockMetadata(var2, var3, var4, var5 | 8, 4);
            }
        }
    }

    private void updateTripwireHooks(World var1, int var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < 2; var6++) {
            for (int var7 = 1; var7 < 42; var7++) {
                int var8 = var2 + Facings.X_OFFSET[var6] * var7;
                int var9 = var4 + Facings.Z_OFFSET[var6] * var7;
                Block var10 = var1.getBlock(var8, var3, var9);
                if (var10 == Blocks.TRIPWIRE_HOOK) {
                    int var11 = var1.getBlockMetadata(var8, var3, var9) & 3;
                    if (var11 == Facings.OPPOSITE[var6]) {
                        Blocks.TRIPWIRE_HOOK.updateState(var1, var8, var3, var9, false, var1.getBlockMetadata(var8, var3, var9), true, var7, var5);
                    }
                    break;
                }

                if (var10 != Blocks.TRIPWIRE) {
                    break;
                }
            }
        }
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (!var1.isMultiplayer) {
            if ((var1.getBlockMetadata(var2, var3, var4) & 1) != 1) {
                this.updateOutputState(var1, var2, var3, var4);
            }
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer) {
            if ((var1.getBlockMetadata(var2, var3, var4) & 1) == 1) {
                this.updateOutputState(var1, var2, var3, var4);
            }
        }
    }

    private void updateOutputState(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        boolean var6 = (var5 & 1) == 1;
        boolean var7 = false;
        List var8 = var1.getEntities(
            null, Box.getPool().create(var2 + this.minX, var3 + this.minY, var4 + this.minZ, var2 + this.maxX, var3 + this.maxY, var4 + this.maxZ)
        );
        if (!var8.isEmpty()) {
            for (Entity var10 : var8) {
                if (!var10.canAvoidTraps()) {
                    var7 = true;
                    break;
                }
            }
        }

        if (var7 && !var6) {
            var5 |= 1;
        }

        if (!var7 && var6) {
            var5 &= -2;
        }

        if (var7 != var6) {
            var1.setBlockMetadata(var2, var3, var4, var5, 3);
            this.updateTripwireHooks(var1, var2, var3, var4, var5);
        }

        if (var7) {
            var1.scheduleTick(var2, var3, var4, this, this.getTickRate(var1));
        }
    }

    @Environment(EnvType.CLIENT)
    public static boolean shouldConnectTo(WorldView var0, int var1, int var2, int var3, int var4, int var5) {
        int var6 = var1 + Facings.X_OFFSET[var5];
        int var7 = var2;
        int var8 = var3 + Facings.Z_OFFSET[var5];
        Block var9 = var0.getBlock(var6, var7, var8);
        boolean var10 = (var4 & 2) == 2;
        if (var9 == Blocks.TRIPWIRE_HOOK) {
            int var13 = var0.getBlockMetadata(var6, var7, var8);
            int var14 = var13 & 3;
            return var14 == Facings.OPPOSITE[var5];
        } else if (var9 == Blocks.TRIPWIRE) {
            int var11 = var0.getBlockMetadata(var6, var7, var8);
            boolean var12 = (var11 & 2) == 2;
            return var10 == var12;
        } else {
            return false;
        }
    }
}

