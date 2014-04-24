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
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class WoodenSlabBlock extends SlabBlock {
    private static final List SINGLE_MODEL_VARIANTS = Lists.newArrayList(
        "oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "oak_upper", "spruce_upper", "birch_upper", "jungle_upper", "acacia_upper", "dark_oak_upper"
    );
    private static final List DOUBLE_MODEL_VARIANTS = Lists.newArrayList("oak", "spruce", "birch", "jungle", "acacia", "dark_oak");
    private static final EnumProperty VARIANT = EnumProperty.of("variant", PlanksBlock__Variant.class);

    public WoodenSlabBlock(boolean var1) {
        super(var1, Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return Blocks.PLANKS.getSprite(var1, var2 & 7);
    }

    @Override
    public List getModelVariants() {
        return this.doubleSlab ? DOUBLE_MODEL_VARIANTS : SINGLE_MODEL_VARIANTS;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.WOODEN_SLAB);
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(Item.byBlock(Blocks.WOODEN_SLAB), 2, var1 & 7);
    }

    @Override
    public String getName(int var1) {
        return super.getTranslationKey() + "." + PlanksBlock__Variant.byId(var1).getName();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        if (var1 != Item.byBlock(Blocks.DOUBLE_WOODEN_SLAB)) {
            for (PlanksBlock__Variant var7 : PlanksBlock__Variant.values()) {
                var3.add(new ItemStack(var1, 1, var7.getId()));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(VARIANT, PlanksBlock__Variant.byId(var3 & 7));
        if (!this.doubleSlab) {
            var4.put(HALF, (var3 & 8) == 0 ? SlabBlock__Half.BOTTOM : SlabBlock__Half.TOP);
        }

        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((PlanksBlock__Variant)var1.get(VARIANT)).getId();
        if (!this.doubleSlab && var1.get(HALF) == SlabBlock__Half.TOP) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return this.doubleSlab ? new StateDefinition(this, VARIANT) : new StateDefinition(this, HALF, VARIANT);
    }
}

