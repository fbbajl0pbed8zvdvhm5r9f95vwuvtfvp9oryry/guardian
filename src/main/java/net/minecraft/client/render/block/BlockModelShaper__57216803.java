package net.minecraft.client.render.block;

import com.google.common.collect.Maps;
import java.util.LinkedHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.StemBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.AbstractBlockModelProvider;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
class BlockModelShaper__57216803 extends AbstractBlockModelProvider {
    BlockModelShaper__57216803(BlockModelShaper var1) {
        this.f_50185246 = var1;
    }

    @Override
    protected ModelIdentifier provide(BlockState var1) {
        LinkedHashMap var2 = Maps.newLinkedHashMap(var1.values());
        if (var1.get(StemBlock.FACING) != Direction.UP) {
            var2.remove(StemBlock.AGE);
        }

        return new ModelIdentifier((Identifier)Block.REGISTRY.getKey(var1.getBlock()), this.propertiesAsString(var2));
    }
}

