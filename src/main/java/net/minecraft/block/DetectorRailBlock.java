package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class DetectorRailBlock extends AbstractRailBlock {
    @Environment(EnvType.CLIENT)
    private Texture[] field_5538;

    public DetectorRailBlock() {
        super(true);
        this.setTickRandomly(true);
    }

    @Override
    public int getTickRate(World var1) {
        return 20;
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (!var1.isClient) {
            int var6 = var1.getBlockData(var2, var3, var4);
            if ((var6 & 8) == 0) {
                this.method_295(var1, var2, var3, var4, var6);
            }
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient) {
            int var6 = var1.getBlockData(var2, var3, var4);
            if ((var6 & 8) != 0) {
                this.method_295(var1, var2, var3, var4, var6);
            }
        }
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return (var1.getBlockData(var2, var3, var4) & 8) != 0 ? 15 : 0;
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        if ((var1.getBlockData(var2, var3, var4) & 8) == 0) {
            return 0;
        } else {
            return var5 == 1 ? 15 : 0;
        }
    }

    private void method_295(World var1, int var2, int var3, int var4, int var5) {
        boolean var6 = (var5 & 8) != 0;
        boolean var7 = false;
        float var8 = 0.125F;
        List var9 = var1.getEntitiesInBox(
            AbstractMinecartEntity.class, Box.method_22400().method_22403(var2 + var8, var3, var4 + var8, var2 + 1 - var8, var3 + 1 - var8, var4 + 1 - var8)
        );
        if (!var9.isEmpty()) {
            var7 = true;
        }

        if (var7 && !var6) {
            var1.method_4718(var2, var3, var4, var5 | 8, 3);
            var1.notifyOfNeighborChange(var2, var3, var4, this);
            var1.notifyOfNeighborChange(var2, var3 - 1, var4, this);
            var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
        }

        if (!var7 && var6) {
            var1.method_4718(var2, var3, var4, var5 & 7, 3);
            var1.notifyOfNeighborChange(var2, var3, var4, this);
            var1.notifyOfNeighborChange(var2, var3 - 1, var4, this);
            var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
        }

        if (var7) {
            var1.method_3599(var2, var3, var4, this, this.getTickRate(var1));
        }

        var1.method_4725(var2, var3, var4, this);
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
        this.method_295(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4));
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int method_4793(World var1, int var2, int var3, int var4, int var5) {
        if ((var1.getBlockData(var2, var3, var4) & 8) > 0) {
            float var6 = 0.125F;
            List var7 = var1.getEntitiesInBox(
                CommandBlockMinecartEntity.class,
                Box.method_22400().method_22403(var2 + var6, var3, var4 + var6, var2 + 1 - var6, var3 + 1 - var6, var4 + 1 - var6)
            );
            if (var7.size() > 0) {
                return ((CommandBlockMinecartEntity)var7.get(0)).getCommandExecutor().getSuccessCount();
            }

            List var8 = var1.getEntitiesInBox(
                AbstractMinecartEntity.class,
                Box.method_22400().method_22403(var2 + var6, var3, var4 + var6, var2 + 1 - var6, var3 + 1 - var6, var4 + 1 - var6),
                EntityPredicate.VALID_INVENTORIES
            );
            if (var8.size() > 0) {
                return ScreenHandler.calculateComparatorOutput((Inventory)var8.get(0));
            }
        }

        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5538 = new Texture[2];
        this.field_5538[0] = var1.registerTexture(this.getTextureName());
        this.field_5538[1] = var1.registerTexture(this.getTextureName() + "_powered");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return (var2 & 8) != 0 ? this.field_5538[1] : this.field_5538[0];
    }
}

