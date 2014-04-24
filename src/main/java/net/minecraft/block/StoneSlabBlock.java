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
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class StoneSlabBlock extends SlabBlock {
    private static final List DOUBLE_MODEL_VARIANTS = Lists.newArrayList(
        "stone",
        "sandstone",
        "wood_old",
        "cobble",
        "brick",
        "stone_brick",
        "nether_brick",
        "quartz",
        "stone_upper",
        "sandstone_upper",
        "wood_old_upper",
        "cobble_upper",
        "brick_upper",
        "stone_brick_upper",
        "nether_brick_upper",
        "quartz_upper"
    );
    private static final List SINGLE_MODEL_VARIANTS = Lists.newArrayList(
        "stone",
        "sandstone",
        "wood_old",
        "cobble",
        "brick",
        "stone_brick",
        "nether_brick",
        "quartz",
        "top_stone",
        "top_sandstone",
        "top_wood_old",
        "top_cobble",
        "top_brick",
        "top_stone_brick",
        "top_nether_brick",
        "top_quartz"
    );
    private static final BooleanProperty SEAMLESS = BooleanProperty.of("seamless");
    private static final EnumProperty VARIANT = EnumProperty.of("variant", StoneSlabBlock__Variant.class);
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;

    public StoneSlabBlock(boolean var1) {
        super(var1, Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        BlockState var3 = this.getStateFromMetadata(var2);
        if (var3 == null) {
            return this.sprite;
        }

        if (this.doubleSlab && (Boolean)var3.get(SEAMLESS)) {
            var1 = Direction.UP;
        }

        switch ((StoneSlabBlock__Variant)var3.get(VARIANT)) {
            case STONE:
                if (var1 != Direction.UP && var1 != Direction.DOWN) {
                    return this.topSprite;
                }

                return this.sprite;
            case SAND:
                return Blocks.SANDSTONE.getSprite(var1);
            case WOOD:
                return Blocks.PLANKS.getSprite(var1);
            case COBBLESTONE:
                return Blocks.COBBLESTONE.getSprite(var1);
            case BRICK:
                return Blocks.BRICKS.getSprite(var1);
            case SMOOTHBRICK:
                return Blocks.STONE_BRICKS.getSprite(var1, StonebrickBlock.DEFAULT_ID);
            case NETHERBRICK:
                return Blocks.NETHER_BRICKS.getSprite(Direction.UP);
            case QUARTZ:
                return Blocks.QUARTZ_BLOCK.getSprite(var1);
            default:
                return this.sprite;
        }
    }

    @Override
    public List getModelVariants() {
        return this.doubleSlab ? SINGLE_MODEL_VARIANTS : DOUBLE_MODEL_VARIANTS;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.STONE_SLAB);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("stone_slab_top");
        this.topSprite = var1.registerSprite("stone_slab_side");
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(Item.byBlock(Blocks.STONE_SLAB), 2, var1 & 7);
    }

    @Override
    public String getName(int var1) {
        return super.getTranslationKey() + "." + StoneSlabBlock__Variant.byId(var1).getName();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        if (var1 != Item.byBlock(Blocks.DOUBLE_STONE_SLAB)) {
            for (StoneSlabBlock__Variant var7 : StoneSlabBlock__Variant.values()) {
                if (var7 != StoneSlabBlock__Variant.WOOD) {
                    var3.add(new ItemStack(var1, 1, var7.getId()));
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.getStateFromMetadata(var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((StoneSlabBlock__Variant)var1.get(VARIANT)).getId();
        if (this.doubleSlab) {
            if ((Boolean)var1.get(SEAMLESS)) {
                var2 |= 8;
            }
        } else if (var1.get(HALF) == SlabBlock__Half.TOP) {
            var2 |= 8;
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    private BlockState getStateFromMetadata(int var1) {
        HashMap var2 = Maps.newHashMap();
        var2.put(VARIANT, StoneSlabBlock__Variant.byId(var1 & 7));
        if (this.doubleSlab) {
            var2.put(SEAMLESS, (var1 & 8) != 0);
        } else {
            var2.put(HALF, (var1 & 8) == 0 ? SlabBlock__Half.BOTTOM : SlabBlock__Half.TOP);
        }

        return this.stateDefinition().get(var2);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return this.doubleSlab ? new StateDefinition(this, SEAMLESS, VARIANT) : new StateDefinition(this, HALF, VARIANT);
    }
}

