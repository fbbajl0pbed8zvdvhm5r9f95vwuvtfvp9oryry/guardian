package net.minecraft;

import com.google.common.collect.Maps;
import java.util.LinkedHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.StemBlock;
import net.minecraft.client.render.BlockStateIdentifierMap;
import net.minecraft.client.render.block.BlockModelShapes;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
class class_4789 extends BlockStateIdentifierMap {
    class_4789(BlockModelShapes var1) {
        this.field_10849 = var1;
    }

    @Override
    protected ModelIdentifier getBlockStateIdentifier(BlockState var1) {
        LinkedHashMap var2 = Maps.newLinkedHashMap(var1.getPropertyMap());
        if (var1.get(StemBlock.FACING) != Direction.UP) {
            var2.remove(StemBlock.AGE);
        }

        return new ModelIdentifier((Identifier)Block.REGISTRY.getIdentifier(var1.getBlock()), this.getPropertyStateString(var2));
    }
}

