package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.QuartzBlock;
import net.minecraft.block.QuartzBlock__Variant;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.AbstractBlockModelProvider;

@Environment(EnvType.CLIENT)
class BlockModelShaper__50530242 extends AbstractBlockModelProvider {
    BlockModelShaper__50530242(BlockModelShaper var1) {
        this.f_80293865 = var1;
    }

    @Override
    protected ModelIdentifier provide(BlockState var1) {
        QuartzBlock__Variant var2 = (QuartzBlock__Variant)var1.get(QuartzBlock.VARIANT);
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

