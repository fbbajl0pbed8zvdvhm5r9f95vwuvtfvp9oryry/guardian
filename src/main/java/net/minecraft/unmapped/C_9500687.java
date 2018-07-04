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

public abstract class C_9500687 extends DataFix {
    private final String f_7144340;

    public C_9500687(Schema schema, String string) {
        super(schema, false);
        this.f_7144340 = string;
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<Pair<String, String>> type = DSL.named(TypeReferences.ITEM_NAME.typeName(), DSL.namespacedString());
        if (!Objects.equals(this.getInputSchema().getType(TypeReferences.ITEM_NAME), type)) {
            throw new IllegalStateException("item name type is not what was expected.");
        } else {
            return this.fixTypeEverywhere(this.f_7144340, type, dynamicOps -> pair -> pair.mapSecond(this::m_2076170));
        }
    }

    protected abstract String m_2076170(String string);

    public static DataFix m_4073060(Schema schema, String string, final Function<String, String> function) {
        return new C_9500687(schema, string) {
            @Override
            protected String m_2076170(String string) {
                return function.apply(string);
            }
        };
    }
}

