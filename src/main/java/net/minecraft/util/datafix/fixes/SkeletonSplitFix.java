package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import net.minecraft.unmapped.C_5079365;

public class SkeletonSplitFix extends C_5079365 {
    public SkeletonSplitFix(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntitySkeletonSplitFix";
    }

    @Override
    protected Pair<String, Dynamic<?>> m_1505701(String string, Dynamic<?> dynamic) {
        if (Objects.equals(string, "Skeleton")) {
            int i = dynamic.getInt("SkeletonType");
            if (i == 1) {
                string = "WitherSkeleton";
            } else if (i == 2) {
                string = "Stray";
            }
        }

        return Pair.of(string, dynamic);
    }
}

