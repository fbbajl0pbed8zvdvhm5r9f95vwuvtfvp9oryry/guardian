package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class RedSandstoneSlab extends SlabBlock {
    public static final BooleanProperty SEAMLESS = BooleanProperty.of("seamless");
    public static final EnumProperty VARIANT = EnumProperty.of("variant", RedSandstoneSlab__Variant.class);

    public RedSandstoneSlab() {
        super(Material.STONE);
        BlockState var1 = this.stateDefinition.any();
        if (this.isDouble()) {
            var1 = var1.set(SEAMLESS, false);
        } else {
            var1 = var1.set(HALF, SlabBlock__Half.BOTTOM);
        }

        this.setDefaultState(var1.set(VARIANT, RedSandstoneSlab__Variant.RED_SANDSTONE));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public String getName() {
        return I18n.translate(this.getTranslationKey() + ".red_sandstone.name");
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.byBlock(Blocks.RED_SANDSTONE_SLAB);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byBlock(Blocks.RED_SANDSTONE_SLAB);
    }

    @Override
    public String getName(int var1) {
        return super.getTranslationKey() + "." + RedSandstoneSlab__Variant.byId(var1).getKey();
    }

    @Override
    public Property getVariantProperty() {
        return VARIANT;
    }

    @Override
    public Object getVariant(ItemStack var1) {
        return RedSandstoneSlab__Variant.byId(var1.getMetadata() & 7);
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        BlockState var2 = this.defaultState().set(VARIANT, RedSandstoneSlab__Variant.byId(var1 & 7));
        if (this.isDouble()) {
            var2 = var2.set(SEAMLESS, (var1 & 8) != 0);
        } else {
            var2 = var2.set(HALF, (var1 & 8) == 0 ? SlabBlock__Half.BOTTOM : SlabBlock__Half.TOP);
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        if (var1 != Item.byBlock(Blocks.DOUBLE_RED_SANDSTONE_SLAB)) {
            for (RedSandstoneSlab__Variant var7 : RedSandstoneSlab__Variant.values()) {
                var3.add(new ItemStack(var1, 1, var7.getId()));
            }
        }
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((RedSandstoneSlab__Variant)var1.get(VARIANT)).getId();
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
    public MapColor getMapColor(BlockState var1) {
        return ((RedSandstoneSlab__Variant)var1.get(VARIANT)).getColor();
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((RedSandstoneSlab__Variant)var1.get(VARIANT)).getId();
    }
}

