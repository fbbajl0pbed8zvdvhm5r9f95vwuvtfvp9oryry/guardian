package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class MushroomBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("nw", "n", "ne", "w", "c", "e", "sw", "s", "se", "stem", "cap_all", "stem_all");
    public static final EnumProperty VARIANT = EnumProperty.of("variant", MushroomBlock__Variant.class);
    private final int variant;

    public MushroomBlock(Material var1, int var2) {
        super(var1);
        this.variant = var2;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        int var2 = var1.nextInt(10) - 7;
        if (var2 < 0) {
            var2 = 0;
        }

        return var2;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.byId(Block.getId(Blocks.BROWN_MUSHROOM) + this.variant);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byId(Block.getId(Blocks.BROWN_MUSHROOM) + this.variant);
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(VARIANT, MushroomBlock__Variant.byId(var3));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((MushroomBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }
}

