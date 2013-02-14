package net.minecraft.client.render.world;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.mob.MobEntity;

@Environment(EnvType.CLIENT)
public class DirtyChunkSorter implements Comparator<RenderChunk> {
    private MobEntity camera;

    public DirtyChunkSorter(MobEntity var1) {
        this.camera = var1;
    }

    public int compare(RenderChunk var1, RenderChunk var2) {
        if (var1.visible && !var2.visible) {
            return 1;
        } else if (var2.visible && !var1.visible) {
            return -1;
        } else {
            double var3 = var1.squaredDistanceToCenter(this.camera);
            double var5 = var2.squaredDistanceToCenter(this.camera);
            if (var3 < var5) {
                return 1;
            } else if (var3 > var5) {
                return -1;
            } else {
                return var1.id < var2.id ? 1 : -1;
            }
        }
    }
}

