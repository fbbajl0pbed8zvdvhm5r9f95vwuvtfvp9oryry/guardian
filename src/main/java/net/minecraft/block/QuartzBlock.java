package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class QuartzBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("normal", "chiseled", "upright", "side_n", "side_e");
    public static final EnumProperty VARIANT = EnumProperty.of("variant", QuartzBlock__Variant.class);
    public static final String[] VARIANTS = new String[]{"default", "chiseled", "lines"};

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        return Lists.newArrayList(var1, var1 + "_chiseled", var1 + "_column");
    }

    public QuartzBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        if (var7 == QuartzBlock__Variant.LINES_Y.getId()) {
            switch (var3) {
                case NORTH:
                case SOUTH:
                    return this.defaultState().set(VARIANT, QuartzBlock__Variant.LINES_Z);
                case EAST:
                case WEST:
                    return this.defaultState().set(VARIANT, QuartzBlock__Variant.LINES_X);
                case UP:
                case DOWN:
                    return this.defaultState().set(VARIANT, QuartzBlock__Variant.LINES_Y);
            }
        } else if (var7 == QuartzBlock__Variant.CHISELED.getId()) {
            return this.defaultState().set(VARIANT, QuartzBlock__Variant.CHISELED);
        }

        return this.defaultState();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        QuartzBlock__Variant var2 = (QuartzBlock__Variant)var1.get(VARIANT);
        return var2 != QuartzBlock__Variant.LINES_X && var2 != QuartzBlock__Variant.LINES_Z ? var2.getId() : QuartzBlock__Variant.LINES_Y.getId();
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState var1) {
        QuartzBlock__Variant var2 = (QuartzBlock__Variant)var1.get(VARIANT);
        return var2 != QuartzBlock__Variant.LINES_X && var2 != QuartzBlock__Variant.LINES_Z
            ? super.getSilkTouchDrop(var1)
            : new ItemStack(Item.byBlock(this), 1, QuartzBlock__Variant.LINES_Y.getId());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, QuartzBlock__Variant.DEFAULT.getId()));
        var3.add(new ItemStack(var1, 1, QuartzBlock__Variant.CHISELED.getId()));
        var3.add(new ItemStack(var1, 1, QuartzBlock__Variant.LINES_Y.getId()));
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return MapColor.QUARTZ;
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(VARIANT, QuartzBlock__Variant.byId(var3));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((QuartzBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }
}

