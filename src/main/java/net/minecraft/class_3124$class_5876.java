package net.minecraft;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.BlockState;
import net.minecraft.structure.rule.RuleTest;

public class class_3124$class_5876 {
    public static final Codec<class_3124$class_5876> field_29067 = RecordCodecBuilder.create(
        instance -> instance.group(
                RuleTest.field_25012.fieldOf("target").forGetter(lvt0 -> lvt0.field_29068),
                BlockState.CODEC.fieldOf("state").forGetter(lvt0 -> lvt0.field_29069)
            )
            .apply(instance, class_3124$class_5876::new)
    );
    public final RuleTest field_29068;
    public final BlockState field_29069;

    private class_3124$class_5876(RuleTest ruleTest, BlockState blockState) {
        this.field_29068 = ruleTest;
        this.field_29069 = blockState;
    }
}

