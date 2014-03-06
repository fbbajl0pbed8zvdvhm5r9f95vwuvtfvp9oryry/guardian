package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class TorchBlock extends Block {
    protected TorchBlock() {
        super(Material.DECORATION);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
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
        return 43;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return Lists.newArrayList("standing", "wall_n", "wall_s", "wall_e", "wall_w");
    }

    private boolean canSitOnTop(World var1, BlockPos var2) {
        if (World.hasSolidTop(var1, var2)) {
            return true;
        }

        Block var3 = var1.getBlock(var2);
        return var3 == Blocks.FENCE || var3 == Blocks.NETHER_BRICK_FENCE || var3 == Blocks.GLASS || var3 == Blocks.COBBLESTONE_WALL;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        if (var1.isSolidBlockingCube(var2.west(), true)) {
            return true;
        } else if (var1.isSolidBlockingCube(var2.east(), true)) {
            return true;
        } else if (var1.isSolidBlockingCube(var2.north(), true)) {
            return true;
        } else {
            return var1.isSolidBlockingCube(var2.south(), true) ? true : this.canSitOnTop(var1, var2.down());
        }
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        int var8 = var7;
        if (var3 == Direction.UP && this.canSitOnTop(var1, var2.down())) {
            var8 = 5;
        }

        if (var3 == Direction.NORTH && var1.isSolidBlockingCube(var2.south(), true)) {
            var8 = 4;
        }

        if (var3 == Direction.SOUTH && var1.isSolidBlockingCube(var2.north(), true)) {
            var8 = 3;
        }

        if (var3 == Direction.WEST && var1.isSolidBlockingCube(var2.east(), true)) {
            var8 = 2;
        }

        if (var3 == Direction.EAST && var1.isSolidBlockingCube(var2.west(), true)) {
            var8 = 1;
        }

        return var8;
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        super.tick(var1, var2, var3);
        if (var1.getBlockMetadata(var2) == 0) {
            this.onAdded(var1, var2);
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        if (var1.getBlockMetadata(var2) == 0) {
            if (var1.isSolidBlockingCube(var2.west(), true)) {
                var1.setBlockMetadata(var2, 1, 2);
            } else if (var1.isSolidBlockingCube(var2.east(), true)) {
                var1.setBlockMetadata(var2, 2, 2);
            } else if (var1.isSolidBlockingCube(var2.north(), true)) {
                var1.setBlockMetadata(var2, 3, 2);
            } else if (var1.isSolidBlockingCube(var2.south(), true)) {
                var1.setBlockMetadata(var2, 4, 2);
            } else if (this.canSitOnTop(var1, var2.down())) {
                var1.setBlockMetadata(var2, 5, 2);
            }
        }

        this.canSurviveOrBreak(var1, var2);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        this.tryBreak(var1, var2, var3);
    }

    protected boolean tryBreak(World var1, BlockPos var2, Block var3) {
        if (this.canSurviveOrBreak(var1, var2)) {
            int var4 = var1.getBlockMetadata(var2);
            boolean var5 = false;
            if (!var1.isSolidBlockingCube(var2.west(), true) && var4 == 1) {
                var5 = true;
            }

            if (!var1.isSolidBlockingCube(var2.east(), true) && var4 == 2) {
                var5 = true;
            }

            if (!var1.isSolidBlockingCube(var2.north(), true) && var4 == 3) {
                var5 = true;
            }

            if (!var1.isSolidBlockingCube(var2.south(), true) && var4 == 4) {
                var5 = true;
            }

            if (!this.canSitOnTop(var1, var2.down()) && var4 == 5) {
                var5 = true;
            }

            if (var5) {
                this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
                var1.removeBlock(var2);
                return true;
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    protected boolean canSurviveOrBreak(World var1, BlockPos var2) {
        if (!this.canBePlaced(var1, var2)) {
            if (var1.getBlock(var2) == this) {
                this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
                var1.removeBlock(var2);
            }

            return false;
        } else {
            return true;
        }
    }

    @Override
    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        int var5 = var1.getBlockMetadata(var2) & 7;
        float var6 = 0.15F;
        if (var5 == 1) {
            this.setShape(0.0F, 0.2F, 0.5F - var6, var6 * 2.0F, 0.8F, 0.5F + var6);
        } else if (var5 == 2) {
            this.setShape(1.0F - var6 * 2.0F, 0.2F, 0.5F - var6, 1.0F, 0.8F, 0.5F + var6);
        } else if (var5 == 3) {
            this.setShape(0.5F - var6, 0.2F, 0.0F, 0.5F + var6, 0.8F, var6 * 2.0F);
        } else if (var5 == 4) {
            this.setShape(0.5F - var6, 0.2F, 1.0F - var6 * 2.0F, 0.5F + var6, 0.8F, 1.0F);
        } else {
            var6 = 0.1F;
            this.setShape(0.5F - var6, 0.0F, 0.5F - var6, 0.5F + var6, 0.6F, 0.5F + var6);
        }

        return super.rayTrace(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        int var4 = var1.getBlockMetadata(var2);
        double var5 = var2.getX() + 0.5F;
        double var7 = var2.getY() + 0.7F;
        double var9 = var2.getZ() + 0.5F;
        double var11 = 0.22F;
        double var13 = 0.27F;
        if (var4 == 1) {
            var1.addParticle("smoke", var5 - var13, var7 + var11, var9, 0.0, 0.0, 0.0);
            var1.addParticle("flame", var5 - var13, var7 + var11, var9, 0.0, 0.0, 0.0);
        } else if (var4 == 2) {
            var1.addParticle("smoke", var5 + var13, var7 + var11, var9, 0.0, 0.0, 0.0);
            var1.addParticle("flame", var5 + var13, var7 + var11, var9, 0.0, 0.0, 0.0);
        } else if (var4 == 3) {
            var1.addParticle("smoke", var5, var7 + var11, var9 - var13, 0.0, 0.0, 0.0);
            var1.addParticle("flame", var5, var7 + var11, var9 - var13, 0.0, 0.0, 0.0);
        } else if (var4 == 4) {
            var1.addParticle("smoke", var5, var7 + var11, var9 + var13, 0.0, 0.0, 0.0);
            var1.addParticle("flame", var5, var7 + var11, var9 + var13, 0.0, 0.0, 0.0);
        } else {
            var1.addParticle("smoke", var5, var7, var9, 0.0, 0.0, 0.0);
            var1.addParticle("flame", var5, var7, var9, 0.0, 0.0, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }
}

