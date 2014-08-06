package net.minecraft.client.render.block;

import com.google.common.collect.Maps;
import java.util.LinkedHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.RedSandstoneSlab;
import net.minecraft.block.StoneSlabBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.AbstractBlockModelProvider;

@Environment(EnvType.CLIENT)
class BlockModelShaper__98084989 extends AbstractBlockModelProvider {
    BlockModelShaper__98084989(BlockModelShaper var1) {
        this.f_98190340 = var1;
    }

    @Override
    protected ModelIdentifier provide(BlockState var1) {
        LinkedHashMap var2 = Maps.newLinkedHashMap(var1.values());
        String var3 = RedSandstoneSlab.VARIANT.getName((Comparable)var2.remove(RedSandstoneSlab.VARIANT));
        var2.remove(StoneSlabBlock.SEAMLESS);
        String var4 = var1.get(RedSandstoneSlab.SEAMLESS) ? "all" : "normal";
        return new ModelIdentifier(var3 + "_double_slab", var4);
    }
}

