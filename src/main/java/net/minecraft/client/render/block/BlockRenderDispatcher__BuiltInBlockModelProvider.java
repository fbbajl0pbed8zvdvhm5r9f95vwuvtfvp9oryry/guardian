package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;

@Environment(EnvType.CLIENT)
abstract class BlockRenderDispatcher__BuiltInBlockModelProvider implements BlockModelProvider {
    protected final List models = Lists.newArrayList();

    private BlockRenderDispatcher__BuiltInBlockModelProvider() {
    }

    @Override
    public ModelIdentifier provide(int var1) {
        return (ModelIdentifier)this.models.get(0);
    }
}

