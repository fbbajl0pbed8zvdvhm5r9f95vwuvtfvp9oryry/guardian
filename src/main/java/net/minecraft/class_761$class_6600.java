package net.minecraft;

import java.util.LinkedHashSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.WorldRenderer;

@Environment(EnvType.CLIENT)
class class_761$class_6600 {
    public final WorldRenderer.ChunkInfoList field_34818;
    public final LinkedHashSet<WorldRenderer.ChunkInfo> field_34819;

    public class_761$class_6600(int i) {
        this.field_34818 = new WorldRenderer.ChunkInfoList(i);
        this.field_34819 = new LinkedHashSet<>(i);
    }
}

