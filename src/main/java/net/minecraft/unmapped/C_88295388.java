package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.datafixer.TypeReferences;

public abstract class C_88295388 extends DataFix {
    private final String f_50230621;

    public C_88295388(Schema schema, String string) {
        super(schema, false);
        this.f_50230621 = string;
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<Pair<String, String>> type = DSL.named(TypeReferences.ITEM_NAME.typeName(), DSL.namespacedString());
        if (!Objects.equals(this.getInputSchema().getType(TypeReferences.ITEM_NAME), type)) {
            throw new IllegalStateException("item name type is not what was expected.");
        } else {
            return this.fixTypeEverywhere(this.f_50230621, type, dynamicOps -> pair -> pair.mapSecond(this::m_93065202));
        }
    }

    protected abstract String m_93065202(String string);

    public static DataFix m_25520958(Schema schema, String string, final Function<String, String> function) {
        return new C_88295388(schema, string) {
            @Override
            protected String m_93065202(String string) {
                return function.apply(string);
            }
        };
    }
}

