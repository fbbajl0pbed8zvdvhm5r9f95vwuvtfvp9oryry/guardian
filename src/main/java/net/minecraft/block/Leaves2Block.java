package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class Leaves2Block extends AbstractLeavesBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList("acacia", "dark_oak");
    public static final EnumProperty VARIANT = EnumProperty.of("variant", PlanksBlock__Variant.class, new Leaves2Block__84491018());
    public static final String[][] BLOCK_IDS = new String[][]{{"leaves_acacia", "leaves_big_oak"}, {"leaves_acacia_opaque", "leaves_big_oak_opaque"}};

    @Override
    protected void dropAppleWithChance(World var1, BlockPos var2, int var3, int var4) {
        if ((var3 & 3) == 1 && var1.random.nextInt(var4) == 0) {
            this.dropItem(var1, var2, new ItemStack(Items.APPLE, 1, 0));
        }
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return super.getDropItemMetadata(var1) + 4;
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        return var1.getBlockMetadata(var2) & 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return (var2 & 3) == 1 ? this.sprites[this.spriteIndex][1] : this.sprites[this.spriteIndex][0];
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public PlanksBlock__Variant getVariant(int var1) {
        return PlanksBlock__Variant.byId((var1 & 3) + 4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        for (int var2 = 0; var2 < BLOCK_IDS.length; var2++) {
            this.sprites[var2] = new Sprite[BLOCK_IDS[var2].length];

            for (int var3 = 0; var3 < BLOCK_IDS[var2].length; var3++) {
                this.sprites[var2][var3] = var1.registerSprite(BLOCK_IDS[var2][var3]);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(VARIANT, this.getVariant(var3));
        var4.put(DECAYABLE, (var3 & 4) == 0);
        var4.put(CHECK_DECAY, (var3 & 8) > 0);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((PlanksBlock__Variant)var1.get(VARIANT)).getId() - 4;
        if (!(Boolean)var1.get(DECAYABLE)) {
            var2 |= 4;
        }

        if ((Boolean)var1.get(CHECK_DECAY)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT, CHECK_DECAY, DECAYABLE);
    }
}

