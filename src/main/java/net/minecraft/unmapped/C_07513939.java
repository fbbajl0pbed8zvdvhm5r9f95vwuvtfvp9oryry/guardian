package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.mojang.datafixers.Dynamic;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.structure.template.BlockRotProcessor;
import net.minecraft.world.gen.structure.template.StructureProcessor;

public class C_07513939 {
    private static final Map<Identifier, Function<Dynamic<?>, ? extends StructureProcessor>> f_12367387 = Maps.newHashMap();

    public static <T> StructureProcessor m_21215787(Dynamic<T> dynamic) {
        return f_12367387.get(new Identifier(dynamic.getString("processor_type", ""))).apply(dynamic);
    }

    static {
        f_12367387.put(C_53712645.f_89922718, C_53712645::m_42198368);
        f_12367387.put(BlockRotProcessor.f_56323655, BlockRotProcessor::m_90427579);
        f_12367387.put(C_64783930.f_45570725, C_64783930::m_03049928);
        f_12367387.put(C_95901371.f_08847215, C_95901371::m_47903242);
    }
}

