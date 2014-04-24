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
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LeavesBlock extends AbstractLeavesBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList("oak", "spruce", "birch", "jungle", "acacia", "dark_oak");
    public static final String[][] SPRITE_NAMES = new String[][]{
        {"leaves_oak", "leaves_spruce", "leaves_birch", "leaves_jungle"},
        {"leaves_oak_opaque", "leaves_spruce_opaque", "leaves_birch_opaque", "leaves_jungle_opaque"}
    };
    public static final EnumProperty VARIANT = EnumProperty.of("variant", PlanksBlock__Variant.class, new LeavesBlock__02202833());

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(int var1) {
        if ((var1 & 3) == 1) {
            return FoliageColors.getSpruceColor();
        } else {
            return (var1 & 3) == 2 ? FoliageColors.getBirchColor() : super.getColor(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        if ((var3 & 3) == 1) {
            return FoliageColors.getSpruceColor();
        } else {
            return (var3 & 3) == 2 ? FoliageColors.getBirchColor() : super.getColor(var1, var2);
        }
    }

    @Override
    protected void dropAppleWithChance(World var1, BlockPos var2, int var3, int var4) {
        if ((var3 & 3) == 0 && var1.random.nextInt(var4) == 0) {
            this.dropItem(var1, var2, new ItemStack(Items.APPLE, 1, 0));
        }
    }

    @Override
    protected int getSaplingDropChance(int var1) {
        int var2 = super.getSaplingDropChance(var1);
        if ((var1 & 3) == 3) {
            var2 = 40;
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if ((var2 & 3) == 1) {
            return this.sprites[this.spriteIndex][1];
        } else if ((var2 & 3) == 3) {
            return this.sprites[this.spriteIndex][3];
        } else {
            return (var2 & 3) == 2 ? this.sprites[this.spriteIndex][2] : this.sprites[this.spriteIndex][0];
        }
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public PlanksBlock__Variant getVariant(int var1) {
        return PlanksBlock__Variant.byId((var1 & 3) % 4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        for (int var2 = 0; var2 < SPRITE_NAMES.length; var2++) {
            this.sprites[var2] = new Sprite[SPRITE_NAMES[var2].length];

            for (int var3 = 0; var3 < SPRITE_NAMES[var2].length; var3++) {
                this.sprites[var2][var3] = var1.registerSprite(SPRITE_NAMES[var2][var3]);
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
        var2 |= ((PlanksBlock__Variant)var1.get(VARIANT)).getId();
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

