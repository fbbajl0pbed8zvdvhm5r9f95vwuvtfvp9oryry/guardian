package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public abstract class StoneSlabBlock extends SlabBlock {
    private static final List DOUBLE_MODEL_VARIANTS = Lists.newArrayList("lower", "upper");
    private static final List SINGLE_MODEL_VARIANTS = Lists.newArrayList("normal", "all");
    private static final BooleanProperty SEAMLESS = BooleanProperty.of("seamless");
    private static final EnumProperty VARIANT = EnumProperty.of("variant", StoneSlabBlock__Variant.class);

    public StoneSlabBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return this.isDouble() ? SINGLE_MODEL_VARIANTS : DOUBLE_MODEL_VARIANTS;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.byBlock(Blocks.STONE_SLAB);
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState var1) {
        return new ItemStack(Item.byBlock(Blocks.STONE_SLAB), 2, ((StoneSlabBlock__Variant)var1.get(VARIANT)).getId());
    }

    @Override
    public String getName(int var1) {
        return super.getTranslationKey() + "." + StoneSlabBlock__Variant.byId(var1).getName();
    }

    @Override
    public Property getVariantProperty() {
        return VARIANT;
    }

    @Override
    public Object getVariant(ItemStack var1) {
        return StoneSlabBlock__Variant.byId(var1.getMetadata() & 7);
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        BlockState var4 = this.defaultState().set(VARIANT, StoneSlabBlock__Variant.byId(var3 & 7));
        if (this.isDouble()) {
            var4 = var4.set(SEAMLESS, (var3 & 8) != 0);
        } else {
            var4 = var4.set(HALF, (var3 & 8) == 0 ? SlabBlock__Half.BOTTOM : SlabBlock__Half.TOP);
        }

        return var4;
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

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((StoneSlabBlock__Variant)var1.get(VARIANT)).getId();
        if (this.isDouble()) {
            if ((Boolean)var1.get(SEAMLESS)) {
                var2 |= 8;
            }
        } else if (var1.get(HALF) == SlabBlock__Half.TOP) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return this.isDouble() ? new StateDefinition(this, SEAMLESS, VARIANT) : new StateDefinition(this, HALF, VARIANT);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((StoneSlabBlock__Variant)var1.get(VARIANT)).getId();
    }
}

