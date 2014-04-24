package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DoublePlantBlock extends PlantBlock implements Fertilizable {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "sunflower_bottom",
        "sunflower_top",
        "syringa_bottom",
        "syringa_top",
        "grass_bottom",
        "grass_top",
        "fern_bottom",
        "fern_top",
        "rose_bottom",
        "rose_top",
        "paeonia_bottom",
        "paeonia_top"
    );
    public static EnumProperty VARIANT = EnumProperty.of("variant", DoublePlantBlock__Variant.class);
    public static EnumProperty HALF = EnumProperty.of("half", DoublePlantBlock__Half.class);
    public static DirectionProperty FACING = DirectionProperty.of("facing", new DoublePlantBlock__74011859());
    @Environment(EnvType.CLIENT)
    private Sprite[] bottomSprites;
    @Environment(EnvType.CLIENT)
    private Sprite[] topSprites;
    @Environment(EnvType.CLIENT)
    public Sprite[] sunflowerSprite;

    public DoublePlantBlock() {
        super(Material.PLANT);
        this.setStrength(0.0F);
        this.setSounds(GRASS_SOUNDS);
        this.setKey("doublePlant");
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
    public void updateShape(WorldView var1, BlockPos var2) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    public int getVariant(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        return !isBottomHalf(var3) ? var3 & 7 : var1.getBlockMetadata(var2.down()) & 7;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return super.canBePlaced(var1, var2) && var1.isAir(var2.up());
    }

    @Override
    protected void canSurviveOrBreak(World var1, BlockPos var2) {
        if (!this.canSurvive(var1, var2)) {
            int var3 = var1.getBlockMetadata(var2);
            boolean var4 = isBottomHalf(var3);
            BlockPos var5 = var4 ? var2 : var2.up();
            BlockPos var6 = var4 ? var2.down() : var2;
            if (var1.getBlock(var5) == this) {
                var1.setBlockWithMetadata(var5, Blocks.AIR, 0, 3);
            }

            if (var1.getBlock(var6) == this) {
                var1.setBlockWithMetadata(var6, Blocks.AIR, 0, 3);
                if (!var4) {
                    this.dropItems(var1, var6, var3, 0);
                }
            }
        }
    }

    @Override
    public boolean canSurvive(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        return isBottomHalf(var3) ? var1.getBlock(var2.down()) == this : var1.getBlock(var2.up()) == this && super.canSurvive(var1, var2);
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        if (isBottomHalf(var1)) {
            return null;
        }

        int var4 = getVariant(var1);
        return var4 != DoublePlantBlock__Variant.FERN.getId() && var4 != DoublePlantBlock__Variant.GRASS.getId() ? Item.byBlock(this) : null;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return isBottomHalf(var1) ? 0 : var1 & 7;
    }

    public static boolean isBottomHalf(int var0) {
        return (var0 & 8) != 0;
    }

    public static int getVariant(int var0) {
        return var0 & 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.UP) {
            return !isBottomHalf(var2) && var2 < this.bottomSprites.length ? this.bottomSprites[var2 & 7] : this.topSprites[var2 & 7];
        } else if (var1 == Direction.NORTH) {
            return this.sunflowerSprite[0];
        } else {
            return var1 == Direction.SOUTH ? this.sunflowerSprite[1] : this.bottomSprites[var2 & 7];
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(WorldView var1, BlockPos var2, Direction var3) {
        int var4 = var1.getBlockMetadata(var2);
        if (isBottomHalf(var4)) {
            var4 = var4 & 8 | var1.getBlockMetadata(var2.down());
        }

        return this.getSprite(var3, var4);
    }

    @Environment(EnvType.CLIENT)
    public Sprite getSprite(boolean var1, int var2) {
        return !var1 && var2 < this.topSprites.length ? this.bottomSprites[var2] : this.topSprites[var2];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2) {
        int var3 = this.getVariant(var1, var2);
        return var3 != DoublePlantBlock__Variant.GRASS.getId() && var3 != DoublePlantBlock__Variant.FERN.getId()
            ? 16777215
            : var1.getBiome(var2).getGrassColor(var2);
    }

    public void place(World var1, BlockPos var2, int var3, int var4) {
        var1.setBlockWithMetadata(var2, this, var3, var4);
        var1.setBlockWithMetadata(var2.up(), this, 8, var4);
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        int var5 = ((MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.setBlockWithMetadata(var2.up(), this, 8 | var5, 2);
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, int var4) {
        if (var1.isClient
            || var2.getItemInHand() == null
            || var2.getItemInHand().getItem() != Items.SHEARS
            || isBottomHalf(var4)
            || !this.onMinedByPlayer(var1, var3, var4, var2)) {
            super.afterMinedByPlayer(var1, var2, var3, var4);
        }
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, int var3, PlayerEntity var4) {
        if (isBottomHalf(var3)) {
            if (var1.getBlock(var2.down()) == this) {
                if (!var4.abilities.creativeMode) {
                    int var5 = var1.getBlockMetadata(var2.down());
                    int var6 = getVariant(var5);
                    if (var6 != DoublePlantBlock__Variant.FERN.getId() && var6 != DoublePlantBlock__Variant.GRASS.getId()) {
                        var1.breakBlock(var2.down(), true);
                    } else {
                        if (!var1.isClient && var4.getItemInHand() != null && var4.getItemInHand().getItem() == Items.SHEARS) {
                            this.onMinedByPlayer(var1, var2, var5, var4);
                        }

                        var1.removeBlock(var2.down());
                    }
                } else {
                    var1.removeBlock(var2.down());
                }
            }
        } else if (var4.abilities.creativeMode && var1.getBlock(var2.up()) == this) {
            var1.setBlockWithMetadata(var2.up(), Blocks.AIR, 0, 2);
        }

        super.beforeMinedByPlayer(var1, var2, var3, var4);
    }

    private boolean onMinedByPlayer(World var1, BlockPos var2, int var3, PlayerEntity var4) {
        int var5 = getVariant(var3);
        if (var5 != DoublePlantBlock__Variant.FERN.getId() && var5 != DoublePlantBlock__Variant.GRASS.getId()) {
            return false;
        }

        var4.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
        int var6 = TallPlantBlock__Type.GRASS.getId();
        if (var5 == DoublePlantBlock__Variant.FERN.getId()) {
            var6 = TallPlantBlock__Type.FERN.getId();
        }

        this.dropItem(var1, var2, new ItemStack(Blocks.TALLGRASS, 2, var6));
        return true;
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        return isBottomHalf(var3) ? getVariant(var1.getBlockMetadata(var2.down())) : getVariant(var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.bottomSprites = new Sprite[DoublePlantBlock__Variant.values().length];
        this.topSprites = new Sprite[DoublePlantBlock__Variant.values().length];

        for (int var2 = 0; var2 < this.bottomSprites.length; var2++) {
            DoublePlantBlock__Variant var3 = DoublePlantBlock__Variant.byId(var2);
            this.bottomSprites[var2] = var1.registerSprite("double_plant_" + var3.getKey() + "_bottom");
            this.topSprites[var2] = var1.registerSprite("double_plant_" + var3.getKey() + "_top");
        }

        this.sunflowerSprite = new Sprite[2];
        this.sunflowerSprite[0] = var1.registerSprite("double_plant_sunflower_front");
        this.sunflowerSprite[1] = var1.registerSprite("double_plant_sunflower_back");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < this.bottomSprites.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, boolean var3) {
        int var4 = this.getVariant(var1, var2);
        return var4 != DoublePlantBlock__Variant.GRASS.getId() && var4 != DoublePlantBlock__Variant.FERN.getId();
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3) {
        int var4 = this.getVariant(var1, var3);
        this.dropItem(var1, var3, new ItemStack(this, 1, var4));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HALF, FACING, VARIANT);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        boolean var5 = isBottomHalf(var3);
        int var6 = var5 ? var3 : var1.getBlockMetadata(var2.up());
        int var7 = var5 ? var1.getBlockMetadata(var2.down()) : var3;
        var4.put(HALF, var5 ? DoublePlantBlock__Half.UPPER : DoublePlantBlock__Half.LOWER);
        var4.put(FACING, Direction.byIdHorizontal(var6 & 7));
        var4.put(VARIANT, DoublePlantBlock__Variant.byId(getVariant(var7)));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        if (var1.get(HALF) == DoublePlantBlock__Half.UPPER) {
            var2 |= 8;
            var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        } else {
            var2 |= ((DoublePlantBlock__Variant)var1.get(VARIANT)).getId();
        }

        return var2;
    }
}

