package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.Tag;

public class C_0093569 extends C_9760061 {
    private final Tag<Block> f_6328077;

    public C_0093569(Tag<Block> tag) {
        this.f_6328077 = tag;
    }

    public <T> C_0093569(Dynamic<T> dynamic) {
        this(BlockTags.getAll().get(new Identifier(dynamic.get("tag").asString(""))));
    }

    @Override
    public boolean m_6214299(BlockState blockState, Random random) {
        return blockState.is(this.f_6328077);
    }

    @Override
    protected C_5703211 m_2147460() {
        return C_5703211.f_7529788;
    }

    @Override
    protected <T> Dynamic<T> m_7320141(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("tag"), dynamicOps.createString(this.f_6328077.getId().toString())))
        );
    }
}

