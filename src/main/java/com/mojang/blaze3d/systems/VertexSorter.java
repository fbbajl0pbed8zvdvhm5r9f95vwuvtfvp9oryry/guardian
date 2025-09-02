package com.mojang.blaze3d.systems;

import com.google.common.primitives.Floats;
import it.unimi.dsi.fastutil.ints.IntArrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11899;
import org.joml.Vector3f;
import org.joml.Vector3fc;

@Environment(EnvType.CLIENT)
public interface VertexSorter {
    VertexSorter BY_DISTANCE = byDistance(0.0F, 0.0F, 0.0F);
    VertexSorter BY_Z = of(vec -> -vec.z());

    static VertexSorter byDistance(float originX, float originY, float originZ) {
        return byDistance(new Vector3f(originX, originY, originZ));
    }

    static VertexSorter byDistance(Vector3fc vector3fc) {
        return of(vector3fc::distanceSquared);
    }

    static VertexSorter of(VertexSorter.SortKeyMapper mapper) {
        return lvt1 -> {
            Vector3f vector3f = new Vector3f();
            float[] fs = new float[lvt1.method_74170()];
            int[] is = new int[lvt1.method_74170()];

            for (int i = 0; i < lvt1.method_74170(); is[i] = i++) {
                fs[i] = mapper.apply(lvt1.method_74173(i, vector3f));
            }

            IntArrays.mergeSort(is, (a, b) -> Floats.compare(fs[b], fs[a]));
            return is;
        };
    }

    int[] sort(class_11899 var1);

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    interface SortKeyMapper {
        float apply(Vector3f vec);
    }
}

