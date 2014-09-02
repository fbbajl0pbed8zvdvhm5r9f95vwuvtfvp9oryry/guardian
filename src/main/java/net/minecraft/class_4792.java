package net.minecraft;

import com.google.common.collect.Maps;
import java.util.LinkedHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.StoneSlabBlock;
import net.minecraft.client.render.BlockStateIdentifierMap;
import net.minecraft.client.render.block.BlockModelShapes;
import net.minecraft.client.util.ModelIdentifier;

@Environment(EnvType.CLIENT)
class class_4792 extends BlockStateIdentifierMap {
    class_4792(BlockModelShapes var1) {
        this.field_10852 = var1;
    }

    @Override
    protected ModelIdentifier getBlockStateIdentifier(BlockState var1) {
        LinkedHashMap var2 = Maps.newLinkedHashMap(var1.getPropertyMap());
        String var3 = StoneSlabBlock.VARIANT.name((Comparable)var2.remove(StoneSlabBlock.VARIANT));
        var2.remove(StoneSlabBlock.SEAMLESS);
        String var4 = var1.get(StoneSlabBlock.SEAMLESS) ? "all" : "normal";
        return new ModelIdentifier(var3 + "_double_slab", var4);
    }
}

