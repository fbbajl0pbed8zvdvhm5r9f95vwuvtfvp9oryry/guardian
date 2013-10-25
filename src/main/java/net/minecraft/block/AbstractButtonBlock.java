package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public abstract class AbstractButtonBlock extends Block {
    private final boolean wooden;

    protected AbstractButtonBlock(boolean var1) {
        super(Material.DECORATION);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.REDSTONE);
        this.wooden = var1;
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public int getTickRate(World var1) {
        return this.wooden ? 30 : 20;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean method_428(World var1, int var2, int var3, int var4, int var5) {
        if (var5 == 2 && var1.getBlock(var2, var3, var4 + 1).isFullCube()) {
            return true;
        } else if (var5 == 3 && var1.getBlock(var2, var3, var4 - 1).isFullCube()) {
            return true;
        } else {
            return var5 == 4 && var1.getBlock(var2 + 1, var3, var4).isFullCube() ? true : var5 == 5 && var1.getBlock(var2 - 1, var3, var4).isFullCube();
        }
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2 - 1, var3, var4).isFullCube()) {
            return true;
        } else if (var1.getBlock(var2 + 1, var3, var4).isFullCube()) {
            return true;
        } else {
            return var1.getBlock(var2, var3, var4 - 1).isFullCube() ? true : var1.getBlock(var2, var3, var4 + 1).isFullCube();
        }
    }

    @Override
    public int method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        int var10 = var1.getBlockData(var2, var3, var4);
        int var11 = var10 & 8;
        var10 &= 7;
        if (var5 == 2 && var1.getBlock(var2, var3, var4 + 1).isFullCube()) {
            var10 = 4;
        } else if (var5 == 3 && var1.getBlock(var2, var3, var4 - 1).isFullCube()) {
            var10 = 3;
        } else if (var5 == 4 && var1.getBlock(var2 + 1, var3, var4).isFullCube()) {
            var10 = 2;
        } else if (var5 == 5 && var1.getBlock(var2 - 1, var3, var4).isFullCube()) {
            var10 = 1;
        } else {
            var10 = this.method_284(var1, var2, var3, var4);
        }

        return var10 + var11;
    }

    private int method_284(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2 - 1, var3, var4).isFullCube()) {
            return 1;
        } else if (var1.getBlock(var2 + 1, var3, var4).isFullCube()) {
            return 2;
        } else if (var1.getBlock(var2, var3, var4 - 1).isFullCube()) {
            return 3;
        } else {
            return var1.getBlock(var2, var3, var4 + 1).isFullCube() ? 4 : 1;
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        if (this.method_285(var1, var2, var3, var4)) {
            int var6 = var1.getBlockData(var2, var3, var4) & 7;
            boolean var7 = false;
            if (!var1.getBlock(var2 - 1, var3, var4).isFullCube() && var6 == 1) {
                var7 = true;
            }

            if (!var1.getBlock(var2 + 1, var3, var4).isFullCube() && var6 == 2) {
                var7 = true;
            }

            if (!var1.getBlock(var2, var3, var4 - 1).isFullCube() && var6 == 3) {
                var7 = true;
            }

            if (!var1.getBlock(var2, var3, var4 + 1).isFullCube() && var6 == 4) {
                var7 = true;
            }

            if (var7) {
                this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
                var1.method_4722(var2, var3, var4);
            }
        }
    }

    private boolean method_285(World var1, int var2, int var3, int var4) {
        if (!this.canPlaceBlockAt(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_4722(var2, var3, var4);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        this.method_4162(var5);
    }

    private void method_4162(int var1) {
        int var2 = var1 & 7;
        boolean var3 = (var1 & 8) > 0;
        float var4 = 0.375F;
        float var5 = 0.625F;
        float var6 = 0.1875F;
        float var7 = 0.125F;
        if (var3) {
            var7 = 0.0625F;
        }

        if (var2 == 1) {
            this.setBoundingBox(0.0F, var4, 0.5F - var6, var7, var5, 0.5F + var6);
        } else if (var2 == 2) {
            this.setBoundingBox(1.0F - var7, var4, 0.5F - var6, 1.0F, var5, 0.5F + var6);
        } else if (var2 == 3) {
            this.setBoundingBox(0.5F - var6, var4, 0.0F, 0.5F + var6, var5, var7);
        } else if (var2 == 4) {
            this.setBoundingBox(0.5F - var6, var4, 1.0F - var7, 0.5F + var6, var5, 1.0F);
        }
    }

    @Override
    public void onBlockBreakStart(World var1, int var2, int var3, int var4, PlayerEntity var5) {
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        int var10 = var1.getBlockData(var2, var3, var4);
        int var11 = var10 & 7;
        int var12 = 8 - (var10 & 8);
        if (var12 == 0) {
            return true;
        }

        var1.method_4718(var2, var3, var4, var11 + var12, 3);
        var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
        var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, 0.6F);
        this.method_4161(var1, var2, var3, var4, var11);
        var1.method_3599(var2, var3, var4, this, this.getTickRate(var1));
        return true;
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        if ((var6 & 8) > 0) {
            int var7 = var6 & 7;
            this.method_4161(var1, var2, var3, var4, var7);
        }

        super.method_411(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return (var1.getBlockData(var2, var3, var4) & 8) > 0 ? 15 : 0;
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        if ((var6 & 8) == 0) {
            return 0;
        } else {
            int var7 = var6 & 7;
            if (var7 == 5 && var5 == 1) {
                return 15;
            } else if (var7 == 4 && var5 == 2) {
                return 15;
            } else if (var7 == 3 && var5 == 3) {
                return 15;
            } else if (var7 == 2 && var5 == 4) {
                return 15;
            } else {
                return var7 == 1 && var5 == 5 ? 15 : 0;
            }
        }
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient) {
            int var6 = var1.getBlockData(var2, var3, var4);
            if ((var6 & 8) != 0) {
                if (this.wooden) {
                    this.method_4163(var1, var2, var3, var4);
                } else {
                    var1.method_4718(var2, var3, var4, var6 & 7, 3);
                    int var7 = var6 & 7;
                    this.method_4161(var1, var2, var3, var4, var7);
                    var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, 0.5F);
                    var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
                }
            }
        }
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.1875F;
        float var2 = 0.125F;
        float var3 = 0.125F;
        this.setBoundingBox(0.5F - var1, 0.5F - var2, 0.5F - var3, 0.5F + var1, 0.5F + var2, 0.5F + var3);
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (!var1.isClient) {
            if (this.wooden) {
                if ((var1.getBlockData(var2, var3, var4) & 8) == 0) {
                    this.method_4163(var1, var2, var3, var4);
                }
            }
        }
    }

    private void method_4163(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        int var6 = var5 & 7;
        boolean var7 = (var5 & 8) != 0;
        this.method_4162(var5);
        List var9 = var1.getEntitiesInBox(
            AbstractArrowEntity.class,
            Box.method_22400()
                .method_22403(
                    var2 + this.boundingBoxMinX,
                    var3 + this.boundingBoxMinY,
                    var4 + this.boundingBoxMinZ,
                    var2 + this.boundingBoxMaxX,
                    var3 + this.boundingBoxMaxY,
                    var4 + this.boundingBoxMaxZ
                )
        );
        boolean var8 = !var9.isEmpty();
        if (var8 && !var7) {
            var1.method_4718(var2, var3, var4, var6 | 8, 3);
            this.method_4161(var1, var2, var3, var4, var6);
            var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
            var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (!var8 && var7) {
            var1.method_4718(var2, var3, var4, var6, 3);
            this.method_4161(var1, var2, var3, var4, var6);
            var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
            var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, 0.5F);
        }

        if (var8) {
            var1.method_3599(var2, var3, var4, this, this.getTickRate(var1));
        }
    }

    private void method_4161(World var1, int var2, int var3, int var4, int var5) {
        var1.notifyOfNeighborChange(var2, var3, var4, this);
        if (var5 == 1) {
            var1.notifyOfNeighborChange(var2 - 1, var3, var4, this);
        } else if (var5 == 2) {
            var1.notifyOfNeighborChange(var2 + 1, var3, var4, this);
        } else if (var5 == 3) {
            var1.notifyOfNeighborChange(var2, var3, var4 - 1, this);
        } else if (var5 == 4) {
            var1.notifyOfNeighborChange(var2, var3, var4 + 1, this);
        } else {
            var1.notifyOfNeighborChange(var2, var3 - 1, var4, this);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
    }
}

