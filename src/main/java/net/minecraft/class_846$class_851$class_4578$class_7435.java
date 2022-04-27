package net.minecraft;

import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.chunk.ChunkOcclusionData;

@Environment(EnvType.CLIENT)
final class class_846$class_851$class_4578$class_7435 {
    public final List<BlockEntity> field_39079 = new ArrayList<>();
    public final List<BlockEntity> field_39080 = new ArrayList<>();
    public final Map<RenderLayer, class_287$class_7433> field_39081 = new Reference2ObjectArrayMap<>();
    public ChunkOcclusionData field_39082 = new ChunkOcclusionData();
    @Nullable
    public BufferBuilder.State field_39083;
}

