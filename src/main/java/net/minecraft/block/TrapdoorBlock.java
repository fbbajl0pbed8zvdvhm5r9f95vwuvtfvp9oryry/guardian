package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TrapdoorBlock extends Block {
    protected TrapdoorBlock(int var1, Material var2) {
        super(var1, var2);
        this.sprite = 84;
        if (var2 == Material.IRON) {
            this.sprite++;
        }

        float var3 = 0.5F;
        float var4 = 1.0F;
        this.setShape(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, var4, 0.5F + var3);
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
    public boolean canWalkThrough(WorldView var1, int var2, int var3, int var4) {
        return !isOpen(var1.getBlockMetadata(var2, var3, var4));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getRenderType() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, int var2, int var3, int var4) {
        this.updateShape(var1, var2, var3, var4);
        return super.getOutlineShape(var1, var2, var3, var4);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        this.updateShape(var1, var2, var3, var4);
        return super.getCollisionShape(var1, var2, var3, var4);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        this.updateShape(var1.getBlockMetadata(var2, var3, var4));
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
    public void startMining(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        this.use(var1, var2, var3, var4, var5, 0, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (this.material == Material.IRON) {
            return true;
        }

        int var10 = var1.getBlockMetadata(var2, var3, var4);
        var1.setBlockMetadata(var2, var3, var4, var10 ^ 4);
        var1.doEvent(var5, 1003, var2, var3, var4, 0);
        return true;
    }

    public void setOpenState(World var1, int var2, int var3, int var4, boolean var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        boolean var7 = (var6 & 4) > 0;
        if (var7 != var5) {
            var1.setBlockMetadata(var2, var3, var4, var6 ^ 4);
            var1.doEvent(null, 1003, var2, var3, var4, 0);
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isMultiplayer) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            int var7 = var2;
            int var8 = var4;
            if ((var6 & 3) == 0) {
                var8++;
            }

            if ((var6 & 3) == 1) {
                var8--;
            }

            if ((var6 & 3) == 2) {
                var7++;
            }

            if ((var6 & 3) == 3) {
                var7--;
            }

            if (!canBePlacedOn(var1.getBlock(var7, var3, var8))) {
                var1.setBlock(var2, var3, var4, 0);
                this.dropItems(var1, var2, var3, var4, var6, 0);
            }

            boolean var9 = var1.hasNeighborSignal(var2, var3, var4);
            if (var9 || var5 > 0 && Block.BY_ID[var5].isSignalSource() || var5 == 0) {
                this.setOpenState(var1, var2, var3, var4, var9);
            }
        }
    }

    @Override
    public HitResult rayTrace(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        this.updateShape(var1, var2, var3, var4);
        return super.rayTrace(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void updateMetadataOnPlaced(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8) {
        byte var9 = 0;
        if (var5 == 2) {
            var9 = 0;
        }

        if (var5 == 3) {
            var9 = 1;
        }

        if (var5 == 4) {
            var9 = 2;
        }

        if (var5 == 5) {
            var9 = 3;
        }

        int var10 = Block.TRAPDOOR.id;
        if (var5 != 1 && var5 != 0 && var7 > 0.5F) {
            var9 |= 8;
        }

        var1.setBlockWithMetadata(var2, var3, var4, var10, var9);
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4, int var5) {
        if (var5 == 0) {
            return false;
        }

        if (var5 == 1) {
            return false;
        }

        if (var5 == 2) {
            var4++;
        }

        if (var5 == 3) {
            var4--;
        }

        if (var5 == 4) {
            var2++;
        }

        if (var5 == 5) {
            var2--;
        }

        return canBePlacedOn(var1.getBlock(var2, var3, var4));
    }

    public static boolean isOpen(int var0) {
        return (var0 & 4) != 0;
    }

    private static boolean canBePlacedOn(int var0) {
        if (var0 <= 0) {
            return false;
        }

        Block var1 = Block.BY_ID[var0];
        return var1 != null && var1.material.isSolidBlocking() && var1.isCube() || var1 == Block.GLOWSTONE;
    }
}

