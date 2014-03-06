package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__LilyPadModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();

    public BlockRenderDispatcher__LilyPadModelProvider() {
        this.models.add(new ModelIdentifier("waterlily", "rot0"));
        this.models.add(new ModelIdentifier("waterlily", "rot1"));
        this.models.add(new ModelIdentifier("waterlily", "rot2"));
        this.models.add(new ModelIdentifier("waterlily", "rot3"));
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        int var3 = var2.getX();
        int var4 = var2.getY();
        int var5 = var2.getZ();
        long var6 = var3 * 3129871 ^ var5 * 116129781L ^ var4;
        var6 = var6 * var6 * 42317861L + var6 * 11L;
        int var8 = (int)(var6 >> 16 & 3L);
        return (ModelIdentifier)this.models.get(var8);
    }
}

