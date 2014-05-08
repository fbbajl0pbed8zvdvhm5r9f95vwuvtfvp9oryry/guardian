package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class LiquidBlock extends Block {
    public static final IntegerProperty LEVEL = IntegerProperty.of("level", 0, 15);
    @Environment(EnvType.CLIENT)
    private Sprite[] sprites;

    protected LiquidBlock(Material var1) {
        super(var1);
        float var2 = 0.0F;
        float var3 = 0.0F;
        this.setShape(0.0F + var3, 0.0F + var2, 0.0F + var3, 1.0F + var3, 1.0F + var2, 1.0F + var3);
        this.setTicksRandomly(true);
    }

    @Override
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return this.material != Material.LAVA;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2) {
        if (this.material != Material.WATER) {
            return 16777215;
        }

        int var3 = 0;
        int var4 = 0;
        int var5 = 0;

        for (int var6 = -1; var6 <= 1; var6++) {
            for (int var7 = -1; var7 <= 1; var7++) {
                int var8 = var1.getBiome(var2.add(var7, 0, var6)).waterFogColor;
                var3 += (var8 & 0xFF0000) >> 16;
                var4 += (var8 & 0xFF00) >> 8;
                var5 += var8 & 0xFF;
            }
        }

        return (var3 / 9 & 0xFF) << 16 | (var4 / 9 & 0xFF) << 8 | var5 / 9 & 0xFF;
    }

    public static float getHeightLoss(int var0) {
        if (var0 >= 8) {
            var0 = 0;
        }

        return (var0 + 1) / 9.0F;
    }

    protected int getLiquidState(World var1, BlockPos var2) {
        return var1.getBlock(var2).getMaterial() == this.material ? var1.getBlockMetadata(var2) : -1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return var1 != Direction.DOWN && var1 != Direction.UP ? this.sprites[1] : this.sprites[0];
    }

    protected int getLiquidDepth(WorldView var1, BlockPos var2) {
        if (var1.getBlock(var2).getMaterial() != this.material) {
            return -1;
        }

        int var3 = var1.getBlockMetadata(var2);
        if (var3 >= 8) {
            var3 = 0;
        }

        return var3;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean canRayTrace(int var1, boolean var2) {
        return var2 && var1 == 0;
    }

    @Override
    public boolean isFaceSolid(WorldView var1, BlockPos var2, Direction var3) {
        Material var4 = var1.getBlock(var2).getMaterial();
        if (var4 == this.material) {
            return false;
        } else if (var3 == Direction.UP) {
            return true;
        } else {
            return var4 == Material.ICE ? false : super.isFaceSolid(var1, var2, var3);
        }
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        Material var4 = var1.getBlock(var2).getMaterial();
        if (var4 == this.material) {
            return false;
        } else {
            return var3 == Direction.UP ? true : super.shouldRenderFace(var1, var2, var3);
        }
    }

    @Override
    public int getRenderType() {
        return 1;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    private Vec3d getFlow(WorldView var1, BlockPos var2) {
        Vec3d var3 = new Vec3d(0.0, 0.0, 0.0);
        int var4 = this.getLiquidDepth(var1, var2);

        for (int var5 = 0; var5 < 4; var5++) {
            BlockPos var6 = var2;
            if (var5 == 0) {
                var6 = var6.west();
            }

            if (var5 == 1) {
                var6 = var6.north();
            }

            if (var5 == 2) {
                var6 = var6.east();
            }

            if (var5 == 3) {
                var6 = var6.south();
            }

            int var7 = this.getLiquidDepth(var1, var6);
            if (var7 < 0) {
                if (!var1.getBlock(var6).getMaterial().blocksMovement()) {
                    var7 = this.getLiquidDepth(var1, var6.down());
                    if (var7 >= 0) {
                        int var8 = var7 - (var4 - 8);
                        var3 = var3.add((var6.getX() - var2.getX()) * var8, (var6.getY() - var2.getY()) * var8, (var6.getZ() - var2.getZ()) * var8);
                    }
                }
            } else if (var7 >= 0) {
                int var11 = var7 - var4;
                var3 = var3.add((var6.getX() - var2.getX()) * var11, (var6.getY() - var2.getY()) * var11, (var6.getZ() - var2.getZ()) * var11);
            }
        }

        if (var1.getBlockMetadata(var2) >= 8) {
            boolean var9 = false;
            if (var9 || this.isFaceSolid(var1, var2.north(), Direction.NORTH)) {
                var9 = true;
            }

            if (var9 || this.isFaceSolid(var1, var2.south(), Direction.SOUTH)) {
                var9 = true;
            }

            if (var9 || this.isFaceSolid(var1, var2.west(), Direction.WEST)) {
                var9 = true;
            }

            if (var9 || this.isFaceSolid(var1, var2.east(), Direction.EAST)) {
                var9 = true;
            }

            if (var9 || this.isFaceSolid(var1, var2.north().up(), Direction.NORTH)) {
                var9 = true;
            }

            if (var9 || this.isFaceSolid(var1, var2.south().up(), Direction.SOUTH)) {
                var9 = true;
            }

            if (var9 || this.isFaceSolid(var1, var2.west().up(), Direction.WEST)) {
                var9 = true;
            }

            if (var9 || this.isFaceSolid(var1, var2.east().up(), Direction.EAST)) {
                var9 = true;
            }

            if (var9) {
                var3 = var3.normalize().add(0.0, -6.0, 0.0);
            }
        }

        return var3.normalize();
    }

    @Override
    public Vec3d applyMaterialDrag(World var1, BlockPos var2, Entity var3, Vec3d var4) {
        return var4.add(this.getFlow(var1, var2));
    }

    @Override
    public int getTickRate(World var1) {
        if (this.material == Material.WATER) {
            return 5;
        } else if (this.material == Material.LAVA) {
            return var1.dimension.hasNoSky() ? 10 : 30;
        } else {
            return 0;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(WorldView var1, BlockPos var2) {
        int var3 = var1.getLightColor(var2, 0);
        int var4 = var1.getLightColor(var2.up(), 0);
        int var5 = var3 & 0xFF;
        int var6 = var4 & 0xFF;
        int var7 = var3 >> 16 & 0xFF;
        int var8 = var4 >> 16 & 0xFF;
        return (var5 > var6 ? var5 : var6) | (var7 > var8 ? var7 : var8) << 16;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return this.material == Material.WATER ? BlockLayer.TRANSLUCENT : BlockLayer.SOLID;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        double var4 = var2.getX();
        double var6 = var2.getY();
        double var8 = var2.getZ();
        if (this.material == Material.WATER && var3.nextInt(10) == 0) {
            int var10 = var1.getBlockMetadata(var2);
            if (var10 <= 0 || var10 >= 8) {
                var1.addParticle(ParticleType.SUSPENDED, var4 + var3.nextFloat(), var6 + var3.nextFloat(), var8 + var3.nextFloat(), 0.0, 0.0, 0.0);
            }
        }

        if (this.material == Material.WATER && var3.nextInt(64) == 0) {
            int var16 = var1.getBlockMetadata(var2);
            if (var16 > 0 && var16 < 8) {
                var1.playSound(var4 + 0.5, var6 + 0.5, var8 + 0.5, "liquid.water", var3.nextFloat() * 0.25F + 0.75F, var3.nextFloat() * 1.0F + 0.5F, false);
            }
        }

        if (this.material == Material.LAVA && var1.getBlock(var2.up()).getMaterial() == Material.AIR && !var1.getBlock(var2.up()).isSolidRender()) {
            if (var3.nextInt(100) == 0) {
                double var17 = var4 + var3.nextFloat();
                double var12 = var6 + this.maxY;
                double var14 = var8 + var3.nextFloat();
                var1.addParticle(ParticleType.LAVA, var17, var12, var14, 0.0, 0.0, 0.0);
                var1.playSound(var17, var12, var14, "liquid.lavapop", 0.2F + var3.nextFloat() * 0.2F, 0.9F + var3.nextFloat() * 0.15F, false);
            }

            if (var3.nextInt(200) == 0) {
                var1.playSound(var4, var6, var8, "liquid.lava", 0.2F + var3.nextFloat() * 0.2F, 0.9F + var3.nextFloat() * 0.15F, false);
            }
        }

        if (var3.nextInt(10) == 0 && World.hasSolidTop(var1, var2.down()) && !var1.getBlock(var2.down(2)).getMaterial().blocksMovement()) {
            double var18 = var4 + var3.nextFloat();
            double var19 = var6 - 1.05;
            double var20 = var8 + var3.nextFloat();
            if (this.material == Material.WATER) {
                var1.addParticle(ParticleType.DRIP_WATER, var18, var19, var20, 0.0, 0.0, 0.0);
            } else {
                var1.addParticle(ParticleType.DRIP_LAVA, var18, var19, var20, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static double getFlowAngle(WorldView var0, BlockPos var1, Material var2) {
        Vec3d var3 = null;
        if (var2 == Material.WATER) {
            var3 = Blocks.FLOWING_WATER.getFlow(var0, var1);
        }

        if (var2 == Material.LAVA) {
            var3 = Blocks.FLOWING_LAVA.getFlow(var0, var1);
        }

        return var3.x == 0.0 && var3.z == 0.0 ? -1000.0 : Math.atan2(var3.z, var3.x) - (Math.PI / 2);
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        this.checkBlockCollisions(var1, var2);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        this.checkBlockCollisions(var1, var2);
    }

    private void checkBlockCollisions(World var1, BlockPos var2) {
        if (var1.getBlock(var2) == this) {
            if (this.material == Material.LAVA) {
                boolean var3 = false;
                if (var3 || var1.getBlock(var2.north()).getMaterial() == Material.WATER) {
                    var3 = true;
                }

                if (var3 || var1.getBlock(var2.south()).getMaterial() == Material.WATER) {
                    var3 = true;
                }

                if (var3 || var1.getBlock(var2.west()).getMaterial() == Material.WATER) {
                    var3 = true;
                }

                if (var3 || var1.getBlock(var2.east()).getMaterial() == Material.WATER) {
                    var3 = true;
                }

                if (var3 || var1.getBlock(var2.up()).getMaterial() == Material.WATER) {
                    var3 = true;
                }

                if (var3) {
                    int var4 = var1.getBlockMetadata(var2);
                    if (var4 == 0) {
                        var1.setBlock(var2, Blocks.OBSIDIAN);
                    } else if (var4 <= 4) {
                        var1.setBlock(var2, Blocks.COBBLESTONE);
                    }

                    this.fizz(var1, var2);
                }
            }
        }
    }

    protected void fizz(World var1, BlockPos var2) {
        double var3 = var2.getX();
        double var5 = var2.getY();
        double var7 = var2.getZ();
        var1.playSound(var3 + 0.5, var5 + 0.5, var7 + 0.5, "random.fizz", 0.5F, 2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F);

        for (int var9 = 0; var9 < 8; var9++) {
            var1.addParticle(ParticleType.SMOKE_LARGE, var3 + Math.random(), var5 + 1.2, var7 + Math.random(), 0.0, 0.0, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        if (this.material == Material.LAVA) {
            this.sprites = new Sprite[]{var1.registerSprite("lava_still"), var1.registerSprite("lava_flow")};
        } else {
            this.sprites = new Sprite[]{var1.registerSprite("water_still"), var1.registerSprite("water_flow")};
        }
    }

    @Environment(EnvType.CLIENT)
    public static Sprite getSprite(String var0) {
        if ("water_still".equals(var0)) {
            return Blocks.FLOWING_WATER.sprites[0];
        } else if ("water_flow".equals(var0)) {
            return Blocks.FLOWING_WATER.sprites[1];
        } else if ("lava_still".equals(var0)) {
            return Blocks.FLOWING_LAVA.sprites[0];
        } else {
            return "lava_flow".equals(var0) ? Blocks.FLOWING_LAVA.sprites[1] : null;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(LEVEL, var3);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(LEVEL);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LEVEL);
    }
}

