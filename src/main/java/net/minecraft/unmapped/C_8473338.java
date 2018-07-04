package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.datafixer.TypeReferences;

public abstract class C_8473338 extends DataFix {
    private final String f_3099365;

    public C_8473338(Schema schema, String string) {
        super(schema, false);
        this.f_3099365 = string;
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(TypeReferences.BLOCK_NAME);
        Type<Pair<String, String>> type2 = DSL.named(TypeReferences.BLOCK_NAME.typeName(), DSL.namespacedString());
        if (!Objects.equals(type, type2)) {
            throw new IllegalStateException("block type is not what was expected.");
        }

        TypeRewriteRule typeRewriteRule = this.fixTypeEverywhere(this.f_3099365 + " for block", type2, dynamicOps -> pair -> pair.mapSecond(this::m_3960166));
        TypeRewriteRule typeRewriteRule2 = this.fixTypeEverywhereTyped(
            this.f_3099365 + " for block_state",
            this.getInputSchema().getType(TypeReferences.BLOCK_STATE),
            typed -> typed.update(DSL.remainderFinder(), dynamic -> {
                Optional<String> optional = dynamic.get("Name").flatMap(Dynamic::getStringValue);
                return optional.isPresent() ? dynamic.set("Name", dynamic.createString(this.m_3960166(optional.get()))) : dynamic;
            })
        );
        return TypeRewriteRule.seq(typeRewriteRule, typeRewriteRule2);
    }

    protected abstract String m_3960166(String string);

    public static DataFix m_7519824(Schema schema, String string, final Function<String, String> function) {
        return new C_8473338(schema, string) {
            @Override
            protected String m_3960166(String string) {
                return function.apply(string);
            }
        };
    }
}

