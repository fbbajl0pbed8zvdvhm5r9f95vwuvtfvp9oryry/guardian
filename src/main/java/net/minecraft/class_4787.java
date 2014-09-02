package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.QuartzBlock;
import net.minecraft.client.render.BlockStateIdentifierMap;
import net.minecraft.client.render.block.BlockModelShapes;
import net.minecraft.client.util.ModelIdentifier;

@Environment(EnvType.CLIENT)
class class_4787 extends BlockStateIdentifierMap {
    class_4787(BlockModelShapes var1) {
        this.field_10847 = var1;
    }

    @Override
    protected ModelIdentifier getBlockStateIdentifier(BlockState var1) {
        class_2205 var2 = (class_2205)var1.get(QuartzBlock.VARIANT);
        switch (var2) {
            case DEFAULT:
            default:
                return new ModelIdentifier("quartz_block", "normal");
            case CHISELED:
                return new ModelIdentifier("chiseled_quartz_block", "normal");
            case LINES_Y:
                return new ModelIdentifier("quartz_column", "axis=y");
            case LINES_X:
                return new ModelIdentifier("quartz_column", "axis=x");
            case LINES_Z:
                return new ModelIdentifier("quartz_column", "axis=z");
        }
    }
}

