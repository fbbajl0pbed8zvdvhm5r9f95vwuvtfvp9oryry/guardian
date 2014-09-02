package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2558;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.class_1763;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class NetherPortalBlock extends TransparentBlock {
    public static final EnumProperty AXIS = EnumProperty.of("axis", class_2558.class, class_2558.X, class_2558.Z);

    public NetherPortalBlock() {
        super(Material.PORTAL, false);
        this.setDefaultState(this.stateManager.getDefaultState().with(AXIS, class_2558.X));
        this.setTickRandomly(true);
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        super.onScheduledTick(var1, var2, var3, var4);
        if (var1.dimension.canPlayersSleep() && var1.getGameRules().getBoolean("doMobSpawning") && var4.nextInt(2000) < var1.getGlobalDifficulty().getId()) {
            int var5 = var2.getY();
            BlockPos var6 = var2;

            while (!World.isOpaque(var1, var6) && var6.getY() > 0) {
                var6 = var6.down();
            }

            if (var5 > 0 && !var1.getBlockState(var6.up()).getBlock().isFullCube()) {
                Entity var7 = SpawnEggItem.spawnEntity(var1, 57, var6.getX() + 0.5, var6.getY() + 1.1, var6.getZ() + 0.5);
                if (var7 != null) {
                    var7.netherPortalCooldown = var7.getDefaultNetherPortalCooldown();
                }
            }
        }
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        class_2558 var3 = (class_2558)var1.getBlockState(var2).get(AXIS);
        float var4 = 0.125F;
        float var5 = 0.125F;
        if (var3 == class_2558.X) {
            var4 = 0.5F;
        }

        if (var3 == class_2558.Z) {
            var5 = 0.5F;
        }

        this.setBoundingBox(0.5F - var4, 0.0F, 0.5F - var5, 0.5F + var4, 1.0F, 0.5F + var5);
    }

    public static int method_8846(class_2558 var0) {
        if (var0 == class_2558.X) {
            return 1;
        } else {
            return var0 == class_2558.Z ? 2 : 0;
        }
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    public boolean createPortalAt(World var1, BlockPos var2) {
        class_1763 var3 = new class_1763(var1, var2, class_2558.X);
        if (var3.method_6504() && class_1763.method_6503(var3) == 0) {
            var3.method_6506();
            return true;
        } else {
            class_1763 var4 = new class_1763(var1, var2, class_2558.Z);
            if (var4.method_6504() && class_1763.method_6503(var4) == 0) {
                var4.method_6506();
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        class_2558 var5 = (class_2558)var3.get(AXIS);
        if (var5 == class_2558.X) {
            class_1763 var6 = new class_1763(var1, var2, class_2558.X);
            if (!var6.method_6504() || class_1763.method_6503(var6) < class_1763.method_6505(var6) * class_1763.method_6507(var6)) {
                var1.setBlockState(var2, Blocks.AIR.getDefaultState());
            }
        } else if (var5 == class_2558.Z) {
            class_1763 var7 = new class_1763(var1, var2, class_2558.Z);
            if (!var7.method_6504() || class_1763.method_6503(var7) < class_1763.method_6505(var7) * class_1763.method_6507(var7)) {
                var1.setBlockState(var2, Blocks.AIR.getDefaultState());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        class_2558 var4 = null;
        BlockState var5 = var1.getBlockState(var2);
        if (var1.getBlockState(var2).getBlock() == this) {
            var4 = (class_2558)var5.get(AXIS);
            if (var4 == null) {
                return false;
            }

            if (var4 == class_2558.Z && var3 != Direction.EAST && var3 != Direction.WEST) {
                return false;
            }

            if (var4 == class_2558.X && var3 != Direction.SOUTH && var3 != Direction.NORTH) {
                return false;
            }
        }

        boolean var6 = var1.getBlockState(var2.west()).getBlock() == this && var1.getBlockState(var2.west(2)).getBlock() != this;
        boolean var7 = var1.getBlockState(var2.east()).getBlock() == this && var1.getBlockState(var2.east(2)).getBlock() != this;
        boolean var8 = var1.getBlockState(var2.north()).getBlock() == this && var1.getBlockState(var2.north(2)).getBlock() != this;
        boolean var9 = var1.getBlockState(var2.south()).getBlock() == this && var1.getBlockState(var2.south(2)).getBlock() != this;
        boolean var10 = var6 || var7 || var4 == class_2558.X;
        boolean var11 = var8 || var9 || var4 == class_2558.Z;
        if (var10 && var3 == Direction.WEST) {
            return true;
        } else if (var10 && var3 == Direction.EAST) {
            return true;
        } else {
            return var11 && var3 == Direction.NORTH ? true : var11 && var3 == Direction.SOUTH;
        }
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        if (var4.vehicle == null && var4.rider == null) {
            var4.method_10957();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var4.nextInt(100) == 0) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "portal.portal", 0.5F, var4.nextFloat() * 0.4F + 0.8F, false);
        }

        for (int var5 = 0; var5 < 4; var5++) {
            double var6 = var2.getX() + var4.nextFloat();
            double var8 = var2.getY() + var4.nextFloat();
            double var10 = var2.getZ() + var4.nextFloat();
            double var12 = (var4.nextFloat() - 0.5) * 0.5;
            double var14 = (var4.nextFloat() - 0.5) * 0.5;
            double var16 = (var4.nextFloat() - 0.5) * 0.5;
            int var18 = var4.nextInt(2) * 2 - 1;
            if (var1.getBlockState(var2.west()).getBlock() != this && var1.getBlockState(var2.east()).getBlock() != this) {
                var6 = var2.getX() + 0.5 + 0.25 * var18;
                var12 = var4.nextFloat() * 2.0F * var18;
            } else {
                var10 = var2.getZ() + 0.5 + 0.25 * var18;
                var16 = var4.nextFloat() * 2.0F * var18;
            }

            var1.addParticle(ParticleType.NETHER_PORTAL, var6, var8, var10, var12, var14, var16);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return null;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(AXIS, (var1 & 3) == 2 ? class_2558.Z : class_2558.X);
    }

    @Override
    public int getData(BlockState var1) {
        return method_8846((class_2558)var1.get(AXIS));
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, AXIS);
    }
}

