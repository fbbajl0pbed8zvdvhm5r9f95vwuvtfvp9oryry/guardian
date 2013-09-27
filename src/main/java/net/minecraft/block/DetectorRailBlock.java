package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DetectorRailBlock extends AbstractRailBlock {
    @Environment(EnvType.CLIENT)
    private Sprite[] sprites;

    public DetectorRailBlock() {
        super(true);
        this.setTicksRandomly(true);
    }

    @Override
    public int getTickRate(World var1) {
        return 20;
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (!var1.isMultiplayer) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            if ((var6 & 8) == 0) {
                this.updateOutputState(var1, var2, var3, var4, var6);
            }
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            if ((var6 & 8) != 0) {
                this.updateOutputState(var1, var2, var3, var4, var6);
            }
        }
    }

    @Override
    public int getSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return (var1.getBlockMetadata(var2, var3, var4) & 8) != 0 ? 15 : 0;
    }

    @Override
    public int getDirectSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        if ((var1.getBlockMetadata(var2, var3, var4) & 8) == 0) {
            return 0;
        } else {
            return var5 == 1 ? 15 : 0;
        }
    }

    private void updateOutputState(World var1, int var2, int var3, int var4, int var5) {
        boolean var6 = (var5 & 8) != 0;
        boolean var7 = false;
        float var8 = 0.125F;
        List var9 = var1.getEntitiesOfType(
            MinecartEntity.class, Box.getPool().create(var2 + var8, var3, var4 + var8, var2 + 1 - var8, var3 + 1 - var8, var4 + 1 - var8)
        );
        if (!var9.isEmpty()) {
            var7 = true;
        }

        if (var7 && !var6) {
            var1.setBlockMetadata(var2, var3, var4, var5 | 8, 3);
            var1.updateNeighbors(var2, var3, var4, this);
            var1.updateNeighbors(var2, var3 - 1, var4, this);
            var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
        }

        if (!var7 && var6) {
            var1.setBlockMetadata(var2, var3, var4, var5 & 7, 3);
            var1.updateNeighbors(var2, var3, var4, this);
            var1.updateNeighbors(var2, var3 - 1, var4, this);
            var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
        }

        if (var7) {
            var1.scheduleTick(var2, var3, var4, this, this.getTickRate(var1));
        }

        var1.updateNeighborComparators(var2, var3, var4, this);
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        this.updateOutputState(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4));
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, int var2, int var3, int var4, int var5) {
        if ((var1.getBlockMetadata(var2, var3, var4) & 8) > 0) {
            float var6 = 0.125F;
            List var7 = var1.getEntitiesOfType(
                CommandBlockMinecartEntity.class, Box.getPool().create(var2 + var6, var3, var4 + var6, var2 + 1 - var6, var3 + 1 - var6, var4 + 1 - var6)
            );
            if (var7.size() > 0) {
                return ((CommandBlockMinecartEntity)var7.get(0)).getCommandExecutor().getSuccessCount();
            }

            List var8 = var1.getEntitiesOfType(
                MinecartEntity.class,
                Box.getPool().create(var2 + var6, var3, var4 + var6, var2 + 1 - var6, var3 + 1 - var6, var4 + 1 - var6),
                EntityFilter.INVENTORY
            );
            if (var8.size() > 0) {
                return InventoryMenu.getAnalogSignal((Inventory)var8.get(0));
            }
        }

        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites = new Sprite[2];
        this.sprites[0] = var1.registerSprite(this.getSpriteName());
        this.sprites[1] = var1.registerSprite(this.getSpriteName() + "_powered");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return (var2 & 8) != 0 ? this.sprites[1] : this.sprites[0];
    }
}

