package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.BlockStateIdentifierMap;
import net.minecraft.client.render.block.BlockModelShapes;
import net.minecraft.client.util.ModelIdentifier;

@Environment(EnvType.CLIENT)
class class_4788 extends BlockStateIdentifierMap {
    class_4788(BlockModelShapes var1) {
        this.field_10848 = var1;
    }

    @Override
    protected ModelIdentifier getBlockStateIdentifier(BlockState var1) {
        return new ModelIdentifier("dead_bush", "normal");
    }
}

