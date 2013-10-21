package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.dimension.TheEndDimension;

public class FireBlock extends Block {
    private int[] flammability = new int[256];
    private int[] burnChance = new int[256];
    @Environment(EnvType.CLIENT)
    private Sprite[] fireSprite;

    protected FireBlock() {
        super(Material.FIRE);
        this.setTicksRandomly(true);
    }

    public static void init() {
        Blocks.FIRE.setFlammable(getId(Blocks.PLANKS), 5, 20);
        Blocks.FIRE.setFlammable(getId(Blocks.DOUBLE_WOODEN_SLAB), 5, 20);
        Blocks.FIRE.setFlammable(getId(Blocks.WOODEN_SLAB), 5, 20);
        Blocks.FIRE.setFlammable(getId(Blocks.FENCE), 5, 20);
        Blocks.FIRE.setFlammable(getId(Blocks.OAK_STAIRS), 5, 20);
        Blocks.FIRE.setFlammable(getId(Blocks.BIRCH_STAIRS), 5, 20);
        Blocks.FIRE.setFlammable(getId(Blocks.SPRUCE_STAIRS), 5, 20);
        Blocks.FIRE.setFlammable(getId(Blocks.JUNGLE_STAIRS), 5, 20);
        Blocks.FIRE.setFlammable(getId(Blocks.LOG), 5, 5);
        Blocks.FIRE.setFlammable(getId(Blocks.LOG2), 5, 5);
        Blocks.FIRE.setFlammable(getId(Blocks.LEAVES), 30, 60);
        Blocks.FIRE.setFlammable(getId(Blocks.LEAVES2), 30, 60);
        Blocks.FIRE.setFlammable(getId(Blocks.BOOKSHELF), 30, 20);
        Blocks.FIRE.setFlammable(getId(Blocks.TNT), 15, 100);
        Blocks.FIRE.setFlammable(getId(Blocks.TALLGRASS), 60, 100);
        Blocks.FIRE.setFlammable(getId(Blocks.DOUBLE_PLANT), 60, 100);
        Blocks.FIRE.setFlammable(getId(Blocks.YELLOW_FLOWER), 60, 100);
        Blocks.FIRE.setFlammable(getId(Blocks.RED_FLOWER), 60, 100);
        Blocks.FIRE.setFlammable(getId(Blocks.WOOL), 30, 60);
        Blocks.FIRE.setFlammable(getId(Blocks.VINE), 15, 100);
        Blocks.FIRE.setFlammable(getId(Blocks.COAL_BLOCK), 5, 5);
        Blocks.FIRE.setFlammable(getId(Blocks.HAY), 60, 20);
        Blocks.FIRE.setFlammable(getId(Blocks.CARPET), 60, 20);
    }

    public void setFlammable(int var1, int var2, int var3) {
        this.flammability[var1] = var2;
        this.burnChance[var1] = var3;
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

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public int getTickRate(World var1) {
        return 30;
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.getGameRules().getBoolean("doFireTick")) {
            boolean var6 = var1.getBlock(var2, var3 - 1, var4) == Blocks.NETHERRACK;
            if (var1.dimension instanceof TheEndDimension && var1.getBlock(var2, var3 - 1, var4) == Blocks.BEDROCK) {
                var6 = true;
            }

            if (!this.canBePlaced(var1, var2, var3, var4)) {
                var1.removeBlock(var2, var3, var4);
            }

            if (var6
                || !var1.isRaining()
                || !var1.isRaining(var2, var3, var4)
                    && !var1.isRaining(var2 - 1, var3, var4)
                    && !var1.isRaining(var2 + 1, var3, var4)
                    && !var1.isRaining(var2, var3, var4 - 1)
                    && !var1.isRaining(var2, var3, var4 + 1)) {
                int var7 = var1.getBlockMetadata(var2, var3, var4);
                if (var7 < 15) {
                    var1.setBlockMetadata(var2, var3, var4, var7 + var5.nextInt(3) / 2, 4);
                }

                var1.scheduleTick(var2, var3, var4, this, this.getTickRate(var1) + var5.nextInt(10));
                if (!var6 && !this.hasFlammableNeighbor(var1, var2, var3, var4)) {
                    if (!World.hasSolidTop(var1, var2, var3 - 1, var4) || var7 > 3) {
                        var1.removeBlock(var2, var3, var4);
                    }
                } else if (!var6 && !this.isFlammable(var1, var2, var3 - 1, var4) && var7 == 15 && var5.nextInt(4) == 0) {
                    var1.removeBlock(var2, var3, var4);
                } else {
                    boolean var8 = var1.isHumid(var2, var3, var4);
                    byte var9 = 0;
                    if (var8) {
                        var9 = -50;
                    }

                    this.burnNeighbor(var1, var2 + 1, var3, var4, 300 + var9, var5, var7);
                    this.burnNeighbor(var1, var2 - 1, var3, var4, 300 + var9, var5, var7);
                    this.burnNeighbor(var1, var2, var3 - 1, var4, 250 + var9, var5, var7);
                    this.burnNeighbor(var1, var2, var3 + 1, var4, 250 + var9, var5, var7);
                    this.burnNeighbor(var1, var2, var3, var4 - 1, 300 + var9, var5, var7);
                    this.burnNeighbor(var1, var2, var3, var4 + 1, 300 + var9, var5, var7);

                    for (int var10 = var2 - 1; var10 <= var2 + 1; var10++) {
                        for (int var11 = var4 - 1; var11 <= var4 + 1; var11++) {
                            for (int var12 = var3 - 1; var12 <= var3 + 4; var12++) {
                                if (var10 != var2 || var12 != var3 || var11 != var4) {
                                    int var13 = 100;
                                    if (var12 > var3 + 1) {
                                        var13 += (var12 - (var3 + 1)) * 100;
                                    }

                                    int var14 = this.getSpreadChance(var1, var10, var12, var11);
                                    if (var14 > 0) {
                                        int var15 = (var14 + 40 + var1.difficulty.getId() * 7) / (var7 + 30);
                                        if (var8) {
                                            var15 /= 2;
                                        }

                                        if (var15 > 0
                                            && var5.nextInt(var13) <= var15
                                            && (!var1.isRaining() || !var1.isRaining(var10, var12, var11))
                                            && !var1.isRaining(var10 - 1, var12, var4)
                                            && !var1.isRaining(var10 + 1, var12, var11)
                                            && !var1.isRaining(var10, var12, var11 - 1)
                                            && !var1.isRaining(var10, var12, var11 + 1)) {
                                            int var16 = var7 + var5.nextInt(5) / 4;
                                            if (var16 > 15) {
                                                var16 = 15;
                                            }

                                            var1.setBlockWithMetadata(var10, var12, var11, this, var16, 3);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                var1.removeBlock(var2, var3, var4);
            }
        }
    }

    @Override
    public boolean acceptsImmediateTicks() {
        return false;
    }

    private void burnNeighbor(World var1, int var2, int var3, int var4, int var5, Random var6, int var7) {
        int var8 = this.burnChance[Block.getId(var1.getBlock(var2, var3, var4))];
        if (var6.nextInt(var5) < var8) {
            boolean var9 = var1.getBlock(var2, var3, var4) == Blocks.TNT;
            if (var6.nextInt(var7 + 10) < 5 && !var1.isRaining(var2, var3, var4)) {
                int var10 = var7 + var6.nextInt(5) / 4;
                if (var10 > 15) {
                    var10 = 15;
                }

                var1.setBlockWithMetadata(var2, var3, var4, this, var10, 3);
            } else {
                var1.removeBlock(var2, var3, var4);
            }

            if (var9) {
                Blocks.TNT.onBroken(var1, var2, var3, var4, 1);
            }
        }
    }

    private boolean hasFlammableNeighbor(World var1, int var2, int var3, int var4) {
        if (this.isFlammable(var1, var2 + 1, var3, var4)) {
            return true;
        } else if (this.isFlammable(var1, var2 - 1, var3, var4)) {
            return true;
        } else if (this.isFlammable(var1, var2, var3 - 1, var4)) {
            return true;
        } else if (this.isFlammable(var1, var2, var3 + 1, var4)) {
            return true;
        } else {
            return this.isFlammable(var1, var2, var3, var4 - 1) ? true : this.isFlammable(var1, var2, var3, var4 + 1);
        }
    }

    private int getSpreadChance(World var1, int var2, int var3, int var4) {
        int var5 = 0;
        if (!var1.isAir(var2, var3, var4)) {
            return 0;
        }

        var5 = this.getFlammability(var1, var2 + 1, var3, var4, var5);
        var5 = this.getFlammability(var1, var2 - 1, var3, var4, var5);
        var5 = this.getFlammability(var1, var2, var3 - 1, var4, var5);
        var5 = this.getFlammability(var1, var2, var3 + 1, var4, var5);
        var5 = this.getFlammability(var1, var2, var3, var4 - 1, var5);
        return this.getFlammability(var1, var2, var3, var4 + 1, var5);
    }

    @Override
    public boolean canRayTrace() {
        return false;
    }

    public boolean isFlammable(WorldView var1, int var2, int var3, int var4) {
        return this.flammability[Block.getId(var1.getBlock(var2, var3, var4))] > 0;
    }

    public int getFlammability(World var1, int var2, int var3, int var4, int var5) {
        int var6 = this.flammability[Block.getId(var1.getBlock(var2, var3, var4))];
        return var6 > var5 ? var6 : var5;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return World.hasSolidTop(var1, var2, var3 - 1, var4) || this.hasFlammableNeighbor(var1, var2, var3, var4);
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        if (!World.hasSolidTop(var1, var2, var3 - 1, var4) && !this.hasFlammableNeighbor(var1, var2, var3, var4)) {
            var1.removeBlock(var2, var3, var4);
        }
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        if (var1.dimension.id > 0 || !Blocks.NETHER_PORTAL.create(var1, var2, var3, var4)) {
            if (!World.hasSolidTop(var1, var2, var3 - 1, var4) && !this.hasFlammableNeighbor(var1, var2, var3, var4)) {
                var1.removeBlock(var2, var3, var4);
            } else {
                var1.scheduleTick(var2, var3, var4, this, this.getTickRate(var1) + var1.random.nextInt(10));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        if (var5.nextInt(24) == 0) {
            var1.playSound(var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, "fire.fire", 1.0F + var5.nextFloat(), var5.nextFloat() * 0.7F + 0.3F, false);
        }

        if (!World.hasSolidTop(var1, var2, var3 - 1, var4) && !Blocks.FIRE.isFlammable(var1, var2, var3 - 1, var4)) {
            if (Blocks.FIRE.isFlammable(var1, var2 - 1, var3, var4)) {
                for (int var10 = 0; var10 < 2; var10++) {
                    float var15 = var2 + var5.nextFloat() * 0.1F;
                    float var20 = var3 + var5.nextFloat();
                    float var25 = var4 + var5.nextFloat();
                    var1.addParticle("largesmoke", var15, var20, var25, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(var1, var2 + 1, var3, var4)) {
                for (int var11 = 0; var11 < 2; var11++) {
                    float var16 = var2 + 1 - var5.nextFloat() * 0.1F;
                    float var21 = var3 + var5.nextFloat();
                    float var26 = var4 + var5.nextFloat();
                    var1.addParticle("largesmoke", var16, var21, var26, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(var1, var2, var3, var4 - 1)) {
                for (int var12 = 0; var12 < 2; var12++) {
                    float var17 = var2 + var5.nextFloat();
                    float var22 = var3 + var5.nextFloat();
                    float var27 = var4 + var5.nextFloat() * 0.1F;
                    var1.addParticle("largesmoke", var17, var22, var27, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(var1, var2, var3, var4 + 1)) {
                for (int var13 = 0; var13 < 2; var13++) {
                    float var18 = var2 + var5.nextFloat();
                    float var23 = var3 + var5.nextFloat();
                    float var28 = var4 + 1 - var5.nextFloat() * 0.1F;
                    var1.addParticle("largesmoke", var18, var23, var28, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(var1, var2, var3 + 1, var4)) {
                for (int var14 = 0; var14 < 2; var14++) {
                    float var19 = var2 + var5.nextFloat();
                    float var24 = var3 + 1 - var5.nextFloat() * 0.1F;
                    float var29 = var4 + var5.nextFloat();
                    var1.addParticle("largesmoke", var19, var24, var29, 0.0, 0.0, 0.0);
                }
            }
        } else {
            for (int var6 = 0; var6 < 3; var6++) {
                float var7 = var2 + var5.nextFloat();
                float var8 = var3 + var5.nextFloat() * 0.5F + 0.5F;
                float var9 = var4 + var5.nextFloat();
                var1.addParticle("largesmoke", var7, var8, var9, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.fireSprite = new Sprite[]{var1.registerSprite(this.getSpriteName() + "_layer_0"), var1.registerSprite(this.getSpriteName() + "_layer_1")};
    }

    @Environment(EnvType.CLIENT)
    public Sprite get(int var1) {
        return this.fireSprite[var1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return this.fireSprite[0];
    }

    @Override
    public MapColor getMapColor(int var1) {
        return MapColor.LAVA;
    }
}

