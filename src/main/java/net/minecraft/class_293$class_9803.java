package net.minecraft;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormatElement;

@Environment(EnvType.CLIENT)
public class class_293$class_9803 {
    private final Builder<String, VertexFormatElement> field_52103 = ImmutableMap.builder();
    private final IntList field_52104 = new IntArrayList();
    private int field_52105;

    class_293$class_9803() {
    }

    public class_293$class_9803 method_60842(String string, VertexFormatElement vertexFormatElement) {
        this.field_52103.put(string, vertexFormatElement);
        this.field_52104.add(this.field_52105);
        this.field_52105 = this.field_52105 + vertexFormatElement.method_60847();
        return this;
    }

    public class_293$class_9803 method_60841(int i) {
        this.field_52105 += i;
        return this;
    }

    public VertexFormat method_60840() {
        ImmutableMap<String, VertexFormatElement> immutableMap = this.field_52103.buildOrThrow();
        ImmutableList<VertexFormatElement> immutableList = immutableMap.values().asList();
        ImmutableList<String> immutableList2 = immutableMap.keySet().asList();
        return new VertexFormat(immutableList, immutableList2, this.field_52104, this.field_52105);
    }
}

