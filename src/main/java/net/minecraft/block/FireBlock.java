package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.dimension.TheEndDimension;

public class FireBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "floor",
        "u1",
        "u2",
        "s",
        "w",
        "ws",
        "n",
        "ns",
        "nw",
        "nws",
        "e",
        "es",
        "ew",
        "ews",
        "en",
        "ens",
        "enw",
        "enws",
        "u1s",
        "u1w",
        "u1ws",
        "u1n",
        "u1ns",
        "u1nw",
        "u1nws",
        "u1e",
        "u1es",
        "u1ew",
        "u1ews",
        "u1en",
        "u1ens",
        "u1enw",
        "u1enws",
        "u2s",
        "u2w",
        "u2ws",
        "u2n",
        "u2ns",
        "u2nw",
        "u2nws",
        "u2e",
        "u2es",
        "u2ew",
        "u2ews",
        "u2en",
        "u2ens",
        "u2enw",
        "u2enws",
        "s_alt",
        "w_alt",
        "ws_alt",
        "n_alt",
        "ns_alt",
        "nw_alt",
        "nws_alt",
        "e_alt",
        "es_alt",
        "ew_alt",
        "ews_alt",
        "en_alt",
        "ens_alt",
        "enw_alt",
        "enws_alt",
        "u1s_alt",
        "u1w_alt",
        "u1ws_alt",
        "u1n_alt",
        "u1ns_alt",
        "u1nw_alt",
        "u1nws_alt",
        "u1e_alt",
        "u1es_alt",
        "u1ew_alt",
        "u1ews_alt",
        "u1en_alt",
        "u1ens_alt",
        "u1enw_alt",
        "u1enws_alt",
        "u2s_alt",
        "u2w_alt",
        "u2ws_alt",
        "u2n_alt",
        "u2ns_alt",
        "u2nw_alt",
        "u2nws_alt",
        "u2e_alt",
        "u2es_alt",
        "u2ew_alt",
        "u2ews_alt",
        "u2en_alt",
        "u2ens_alt",
        "u2enw_alt",
        "u2enws_alt",
        "s_flip",
        "w_flip",
        "ws_flip",
        "n_flip",
        "ns_flip",
        "nw_flip",
        "nws_flip",
        "e_flip",
        "es_flip",
        "ew_flip",
        "ews_flip",
        "en_flip",
        "ens_flip",
        "enw_flip",
        "enws_flip",
        "u1s_flip",
        "u1w_flip",
        "u1ws_flip",
        "u1n_flip",
        "u1ns_flip",
        "u1nw_flip",
        "u1nws_flip",
        "u1e_flip",
        "u1es_flip",
        "u1ew_flip",
        "u1ews_flip",
        "u1en_flip",
        "u1ens_flip",
        "u1enw_flip",
        "u1enws_flip",
        "u2s_flip",
        "u2w_flip",
        "u2ws_flip",
        "u2n_flip",
        "u2ns_flip",
        "u2nw_flip",
        "u2nws_flip",
        "u2e_flip",
        "u2es_flip",
        "u2ew_flip",
        "u2ews_flip",
        "u2en_flip",
        "u2ens_flip",
        "u2enw_flip",
        "u2enws_flip",
        "s_alt_flip",
        "w_alt_flip",
        "ws_alt_flip",
        "n_alt_flip",
        "ns_alt_flip",
        "nw_alt_flip",
        "nws_alt_flip",
        "e_alt_flip",
        "es_alt_flip",
        "ew_alt_flip",
        "ews_alt_flip",
        "en_alt_flip",
        "ens_alt_flip",
        "enw_alt_flip",
        "enws_alt_flip",
        "u1s_alt_flip",
        "u1w_alt_flip",
        "u1ws_alt_flip",
        "u1n_alt_flip",
        "u1ns_alt_flip",
        "u1nw_alt_flip",
        "u1nws_alt_flip",
        "u1e_alt_flip",
        "u1es_alt_flip",
        "u1ew_alt_flip",
        "u1ews_alt_flip",
        "u1en_alt_flip",
        "u1ens_alt_flip",
        "u1enw_alt_flip",
        "u1enws_alt_flip",
        "u2s_alt_flip",
        "u2w_alt_flip",
        "u2ws_alt_flip",
        "u2n_alt_flip",
        "u2ns_alt_flip",
        "u2nw_alt_flip",
        "u2nws_alt_flip",
        "u2e_alt_flip",
        "u2es_alt_flip",
        "u2ew_alt_flip",
        "u2ews_alt_flip",
        "u2en_alt_flip",
        "u2ens_alt_flip",
        "u2enw_alt_flip",
        "u2enws_alt_flip"
    );
    private static final IntegerProperty AGE = IntegerProperty.of("age", 0, 15);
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
        Blocks.FIRE.setFlammable(getId(Blocks.DEADBUSH), 60, 100);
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
        return 3;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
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
    public void tick(World var1, BlockPos var2, Random var3) {
        if (var1.getGameRules().getBoolean("doFireTick")) {
            boolean var4 = var1.getBlock(var2.down()) == Blocks.NETHERRACK;
            if (var1.dimension instanceof TheEndDimension && var1.getBlock(var2.down()) == Blocks.BEDROCK) {
                var4 = true;
            }

            if (!this.canBePlaced(var1, var2)) {
                var1.removeBlock(var2);
            }

            if (var4
                || !var1.isRaining()
                || !var1.isRaining(var2)
                    && !var1.isRaining(var2.west())
                    && !var1.isRaining(var2.east())
                    && !var1.isRaining(var2.north())
                    && !var1.isRaining(var2.south())) {
                int var5 = var1.getBlockMetadata(var2);
                if (var5 < 15) {
                    var1.setBlockMetadata(var2, var5 + var3.nextInt(3) / 2, 4);
                }

                var1.scheduleTick(var2, this, this.getTickRate(var1) + var3.nextInt(10));
                if (!var4 && !this.hasFlammableNeighbor(var1, var2)) {
                    if (!World.hasSolidTop(var1, var2.down()) || var5 > 3) {
                        var1.removeBlock(var2);
                    }
                } else if (!var4 && !this.isFlammable(var1, var2.down()) && var5 == 15 && var3.nextInt(4) == 0) {
                    var1.removeBlock(var2);
                } else {
                    boolean var6 = var1.isHumid(var2);
                    byte var7 = 0;
                    if (var6) {
                        var7 = -50;
                    }

                    this.burnNeighbor(var1, var2.east(), 300 + var7, var3, var5);
                    this.burnNeighbor(var1, var2.west(), 300 + var7, var3, var5);
                    this.burnNeighbor(var1, var2.down(), 250 + var7, var3, var5);
                    this.burnNeighbor(var1, var2.up(), 250 + var7, var3, var5);
                    this.burnNeighbor(var1, var2.north(), 300 + var7, var3, var5);
                    this.burnNeighbor(var1, var2.south(), 300 + var7, var3, var5);

                    for (int var8 = -1; var8 <= 1; var8++) {
                        for (int var9 = -1; var9 <= 1; var9++) {
                            for (int var10 = -1; var10 <= 4; var10++) {
                                if (var8 != 0 || var10 != 0 || var9 != 0) {
                                    int var11 = 100;
                                    if (var10 > 1) {
                                        var11 += (var10 - 1) * 100;
                                    }

                                    BlockPos var12 = var2.add(var8, var10, var9);
                                    int var13 = this.getSpreadChance(var1, var12);
                                    if (var13 > 0) {
                                        int var14 = (var13 + 40 + var1.getDifficulty().getId() * 7) / (var5 + 30);
                                        if (var6) {
                                            var14 /= 2;
                                        }

                                        if (var14 > 0
                                            && var3.nextInt(var11) <= var14
                                            && (!var1.isRaining() || !var1.isRaining(var12))
                                            && !var1.isRaining(var12.west())
                                            && !var1.isRaining(var12.east())
                                            && !var1.isRaining(var12.north())
                                            && !var1.isRaining(var12.south())) {
                                            int var15 = var5 + var3.nextInt(5) / 4;
                                            if (var15 > 15) {
                                                var15 = 15;
                                            }

                                            var1.setBlockWithMetadata(var12, this, var15, 3);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                var1.removeBlock(var2);
            }
        }
    }

    @Override
    public boolean acceptsImmediateTicks() {
        return false;
    }

    private void burnNeighbor(World var1, BlockPos var2, int var3, Random var4, int var5) {
        int var6 = this.burnChance[Block.getId(var1.getBlock(var2))];
        if (var4.nextInt(var3) < var6) {
            boolean var7 = var1.getBlock(var2) == Blocks.TNT;
            if (var4.nextInt(var5 + 10) < 5 && !var1.isRaining(var2)) {
                int var8 = var5 + var4.nextInt(5) / 4;
                if (var8 > 15) {
                    var8 = 15;
                }

                var1.setBlockWithMetadata(var2, this, var8, 3);
            } else {
                var1.removeBlock(var2);
            }

            if (var7) {
                Blocks.TNT.onBroken(var1, var2, 1);
            }
        }
    }

    private boolean hasFlammableNeighbor(World var1, BlockPos var2) {
        if (this.isFlammable(var1, var2.east())) {
            return true;
        } else if (this.isFlammable(var1, var2.west())) {
            return true;
        } else if (this.isFlammable(var1, var2.down())) {
            return true;
        } else if (this.isFlammable(var1, var2.up())) {
            return true;
        } else {
            return this.isFlammable(var1, var2.north()) ? true : this.isFlammable(var1, var2.south());
        }
    }

    private int getSpreadChance(World var1, BlockPos var2) {
        int var3 = 0;
        if (!var1.isAir(var2)) {
            return 0;
        }

        var3 = this.getFlammability(var1, var2.east(), var3);
        var3 = this.getFlammability(var1, var2.west(), var3);
        var3 = this.getFlammability(var1, var2.down(), var3);
        var3 = this.getFlammability(var1, var2.up(), var3);
        var3 = this.getFlammability(var1, var2.north(), var3);
        return this.getFlammability(var1, var2.south(), var3);
    }

    @Override
    public boolean canRayTrace() {
        return false;
    }

    public boolean isFlammable(WorldView var1, BlockPos var2) {
        return this.flammability[Block.getId(var1.getBlock(var2))] > 0;
    }

    public int getFlammability(World var1, BlockPos var2, int var3) {
        int var4 = this.flammability[Block.getId(var1.getBlock(var2))];
        return var4 > var3 ? var4 : var3;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return World.hasSolidTop(var1, var2.down()) || this.hasFlammableNeighbor(var1, var2);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!World.hasSolidTop(var1, var2.down()) && !this.hasFlammableNeighbor(var1, var2)) {
            var1.removeBlock(var2);
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        if (var1.dimension.getId() > 0 || !Blocks.NETHER_PORTAL.create(var1, var2)) {
            if (!World.hasSolidTop(var1, var2.down()) && !this.hasFlammableNeighbor(var1, var2)) {
                var1.removeBlock(var2);
            } else {
                var1.scheduleTick(var2, this, this.getTickRate(var1) + var1.random.nextInt(10));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        if (var3.nextInt(24) == 0) {
            var1.playSound(
                var2.getX() + 0.5F, var2.getY() + 0.5F, var2.getZ() + 0.5F, "fire.fire", 1.0F + var3.nextFloat(), var3.nextFloat() * 0.7F + 0.3F, false
            );
        }

        if (!World.hasSolidTop(var1, var2.down()) && !Blocks.FIRE.isFlammable(var1, var2.down())) {
            if (Blocks.FIRE.isFlammable(var1, var2.west())) {
                for (int var8 = 0; var8 < 2; var8++) {
                    float var13 = var2.getX() + var3.nextFloat() * 0.1F;
                    float var18 = var2.getY() + var3.nextFloat();
                    float var23 = var2.getZ() + var3.nextFloat();
                    var1.addParticle(ParticleType.SMOKE_LARGE, var13, var18, var23, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(var1, var2.east())) {
                for (int var9 = 0; var9 < 2; var9++) {
                    float var14 = var2.getX() + 1 - var3.nextFloat() * 0.1F;
                    float var19 = var2.getY() + var3.nextFloat();
                    float var24 = var2.getZ() + var3.nextFloat();
                    var1.addParticle(ParticleType.SMOKE_LARGE, var14, var19, var24, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(var1, var2.north())) {
                for (int var10 = 0; var10 < 2; var10++) {
                    float var15 = var2.getX() + var3.nextFloat();
                    float var20 = var2.getY() + var3.nextFloat();
                    float var25 = var2.getZ() + var3.nextFloat() * 0.1F;
                    var1.addParticle(ParticleType.SMOKE_LARGE, var15, var20, var25, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(var1, var2.south())) {
                for (int var11 = 0; var11 < 2; var11++) {
                    float var16 = var2.getX() + var3.nextFloat();
                    float var21 = var2.getY() + var3.nextFloat();
                    float var26 = var2.getZ() + 1 - var3.nextFloat() * 0.1F;
                    var1.addParticle(ParticleType.SMOKE_LARGE, var16, var21, var26, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.isFlammable(var1, var2.up())) {
                for (int var12 = 0; var12 < 2; var12++) {
                    float var17 = var2.getX() + var3.nextFloat();
                    float var22 = var2.getY() + 1 - var3.nextFloat() * 0.1F;
                    float var27 = var2.getZ() + var3.nextFloat();
                    var1.addParticle(ParticleType.SMOKE_LARGE, var17, var22, var27, 0.0, 0.0, 0.0);
                }
            }
        } else {
            for (int var4 = 0; var4 < 3; var4++) {
                float var5 = var2.getX() + var3.nextFloat();
                float var6 = var2.getY() + var3.nextFloat() * 0.5F + 0.5F;
                float var7 = var2.getZ() + var3.nextFloat();
                var1.addParticle(ParticleType.SMOKE_LARGE, var5, var6, var7, 0.0, 0.0, 0.0);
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
    public Sprite getSprite(Direction var1, int var2) {
        return var1 != Direction.UP ? this.fireSprite[1] : this.fireSprite[0];
    }

    @Override
    public MapColor getMapColor(int var1) {
        return MapColor.LAVA;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(AGE, var3);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(AGE);
    }
}

