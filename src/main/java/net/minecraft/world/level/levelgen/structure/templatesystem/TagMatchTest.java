package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.tags.SerializationTags;
import net.minecraft.tags.Tag;
import net.minecraft.tags.TagContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class TagMatchTest extends RuleTest {
    public static final Codec<TagMatchTest> CODEC;
    private final Tag<Block> tag;

    public TagMatchTest(Tag<Block> tag) {
        this.tag = tag;
    }

    public boolean test(BlockState blockState, Random random) {
        return blockState.is(this.tag);
    }

    protected RuleTestType<?> getType() {
        return RuleTestType.TAG_TEST;
    }

    static {
        TagContainer var10000 = SerializationTags.getInstance();
        var10000.getClass();
        CODEC = Tag.codec(var10000::getBlocks).fieldOf("tag").xmap(TagMatchTest::new, (tagMatchTest) -> {
            return tagMatchTest.tag;
        }).codec();
    }
}

