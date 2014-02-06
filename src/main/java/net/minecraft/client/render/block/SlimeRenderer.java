package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class SlimeRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        double var3 = 0.1875;
        this.renderFaceAlways = true;
        this.prepare(0.1875, 0.1875, 0.1875, 0.8125, 0.8125, 0.8125);
        this.disableAmbientOcclusion = true;
        this.tesselateBlock(var1, var2);
        this.disableAmbientOcclusion = false;
        this.renderFaceAlways = false;
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.tesselateBlock(var1, var2);
        return true;
    }
}

