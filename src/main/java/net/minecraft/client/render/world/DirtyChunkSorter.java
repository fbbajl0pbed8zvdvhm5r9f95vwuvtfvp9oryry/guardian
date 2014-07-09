package net.minecraft.client.render.world;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class DirtyChunkSorter implements Comparator {
    private final Entity camera;

    public DirtyChunkSorter(Entity var1) {
        this.camera = var1;
    }

    public int compare(RenderChunk var1, RenderChunk var2) {
        if (var1.isVisible() && !var2.isVisible()) {
            return 1;
        } else if (var2.isVisible() && !var1.isVisible()) {
            return -1;
        } else {
            double var3 = var1.squaredDistanceToCenterDoubleHeight(this.camera);
            double var5 = var2.squaredDistanceToCenterDoubleHeight(this.camera);
            if (var3 < var5) {
                return 1;
            } else if (var3 > var5) {
                return -1;
            } else {
                return var1.getIndex() < var2.getIndex() ? 1 : -1;
            }
        }
    }
}

