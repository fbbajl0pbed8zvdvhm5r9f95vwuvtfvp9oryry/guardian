package net.minecraft;

import com.google.common.collect.Maps;
import java.util.LinkedHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.DirtBlock;
import net.minecraft.client.render.BlockStateIdentifierMap;
import net.minecraft.client.render.block.BlockModelShapes;
import net.minecraft.client.util.ModelIdentifier;

@Environment(EnvType.CLIENT)
class class_4791 extends BlockStateIdentifierMap {
    class_4791(BlockModelShapes var1) {
        this.field_10851 = var1;
    }

    @Override
    protected ModelIdentifier getBlockStateIdentifier(BlockState var1) {
        LinkedHashMap var2 = Maps.newLinkedHashMap(var1.getPropertyMap());
        String var3 = DirtBlock.VARIANT.name((Comparable)var2.remove(DirtBlock.VARIANT));
        if (class_2180.PODZOL != var1.get(DirtBlock.VARIANT)) {
            var2.remove(DirtBlock.SNOWY);
        }

        return new ModelIdentifier(var3, this.getPropertyStateString(var2));
    }
}

