package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.mojang.datafixers.Dynamic;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.structure.template.BlockRotProcessor;
import net.minecraft.world.gen.structure.template.StructureProcessor;

public class C_8307205 {
    private static final Map<Identifier, Function<Dynamic<?>, ? extends StructureProcessor>> f_9832848 = Maps.newHashMap();

    public static <T> StructureProcessor m_4083903(Dynamic<T> dynamic) {
        return f_9832848.get(new Identifier(dynamic.getString("processor_type", ""))).apply(dynamic);
    }

    static {
        f_9832848.put(C_5922123.f_1293293, C_5922123::m_9715452);
        f_9832848.put(BlockRotProcessor.f_3156037, BlockRotProcessor::m_1997011);
        f_9832848.put(C_1189336.f_3682045, C_1189336::m_7358739);
        f_9832848.put(C_7692294.f_0812155, C_7692294::m_9230047);
    }
}

