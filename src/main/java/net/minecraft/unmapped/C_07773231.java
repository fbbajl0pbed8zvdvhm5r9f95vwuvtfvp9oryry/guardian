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

public class C_07773231 extends C_39791074 {
    private final Tag<Block> f_14112828;

    public C_07773231(Tag<Block> tag) {
        this.f_14112828 = tag;
    }

    public <T> C_07773231(Dynamic<T> dynamic) {
        this(BlockTags.getAll().get(new Identifier(dynamic.get("tag").asString(""))));
    }

    @Override
    public boolean m_40270976(BlockState blockState, Random random) {
        return blockState.is(this.f_14112828);
    }

    @Override
    protected C_69358602 m_54572700() {
        return C_69358602.f_28333691;
    }

    @Override
    protected <T> Dynamic<T> m_38138481(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("tag"), dynamicOps.createString(this.f_14112828.getId().toString())))
        );
    }
}

