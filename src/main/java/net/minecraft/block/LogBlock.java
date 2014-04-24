package net.minecraft.block;

import com.google.common.collect.Iterables;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class LogBlock extends AbstractLogBlock {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", PlanksBlock__Variant.class, new LogBlock__16510981());

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.OAK.getId()));
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.SPRUCE.getId()));
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.BIRCH.getId()));
        var3.add(new ItemStack(var1, 1, PlanksBlock__Variant.JUNGLE.getId()));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sideSprites = new Sprite[VARIANT.values().size()];
        this.topSprites = new Sprite[this.sideSprites.length];

        for (int var2 = 0; var2 < this.sideSprites.length; var2++) {
            PlanksBlock__Variant var3 = Iterables.get(VARIANT.values(), var2);
            this.sideSprites[var2] = var1.registerSprite(this.getSpriteName() + "_" + var3.getKey());
            this.topSprites[var2] = var1.registerSprite(this.getSpriteName() + "_" + var3.getKey() + "_top");
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(VARIANT, PlanksBlock__Variant.byId((var3 & 3) % 4));
        switch (var3 & 12) {
            case 0:
                var4.put(LOG_AXIS, AbstractLogBlock__LogAxis.Y);
                break;
            case 4:
                var4.put(LOG_AXIS, AbstractLogBlock__LogAxis.X);
                break;
            case 8:
                var4.put(LOG_AXIS, AbstractLogBlock__LogAxis.Z);
                break;
            default:
                var4.put(LOG_AXIS, AbstractLogBlock__LogAxis.NONE);
        }

        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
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
}

