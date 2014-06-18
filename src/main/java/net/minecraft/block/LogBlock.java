package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class LogBlock extends AbstractLogBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList("upright", "side_n", "side_e", "all_bark");
    private static final List MODEL_DEFINITIONS = Lists.newArrayList("oak_log", "spruce_log", "birch_log", "jungle_log");
    public static final EnumProperty VARIANT = EnumProperty.of("variant", PlanksBlock__Variant.class, new LogBlock__16510981());

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        return MODEL_DEFINITIONS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        return MODEL_DEFINITIONS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.OAK.getId()));
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.SPRUCE.getId()));
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.BIRCH.getId()));
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.JUNGLE.getId()));
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        BlockState var4 = this.defaultState().set(VARIANT, PlanksBlock__Variant.byId((var3 & 3) % 4));
        switch (var3 & 12) {
            case 0:
                var4 = var4.set(LOG_AXIS, AbstractLogBlock__LogAxis.Y);
                break;
            case 4:
                var4 = var4.set(LOG_AXIS, AbstractLogBlock__LogAxis.X);
                break;
            case 8:
                var4 = var4.set(LOG_AXIS, AbstractLogBlock__LogAxis.Z);
                break;
            default:
                var4 = var4.set(LOG_AXIS, AbstractLogBlock__LogAxis.NONE);
        }

        return var4;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((PlanksBlock__Variant)var1.get(VARIANT)).getId();
        switch ((AbstractLogBlock__LogAxis)var1.get(LOG_AXIS)) {
            case X:
                var2 |= 4;
                break;
            case Y:
                var2 |= 0;
                break;
            case Z:
                var2 |= 8;
                break;
            case NONE:
                var2 |= 12;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT, LOG_AXIS);
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState var1) {
        return new ItemStack(Item.byBlock(this), 1, ((PlanksBlock__Variant)var1.get(VARIANT)).getId());
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((PlanksBlock__Variant)var1.get(VARIANT)).getId();
    }
}

