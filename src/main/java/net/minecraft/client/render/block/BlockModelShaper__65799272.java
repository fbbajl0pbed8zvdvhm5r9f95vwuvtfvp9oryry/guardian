package net.minecraft.client.render.block;

import com.google.common.collect.Maps;
import java.util.LinkedHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.DirtBlock__Variant;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.AbstractBlockModelProvider;

@Environment(EnvType.CLIENT)
class BlockModelShaper__65799272 extends AbstractBlockModelProvider {
    BlockModelShaper__65799272(BlockModelShaper var1) {
        this.f_91362792 = var1;
    }

    @Override
    protected ModelIdentifier provide(BlockState var1) {
        LinkedHashMap var2 = Maps.newLinkedHashMap(var1.values());
        String var3 = DirtBlock.VARIANT.getName((Comparable)var2.remove(DirtBlock.VARIANT));
        if (DirtBlock__Variant.PODZOL != var1.get(DirtBlock.VARIANT)) {
            var2.remove(DirtBlock.SNOWY);
        }

        return new ModelIdentifier(var3, this.propertiesAsString(var2));
    }
}

