package net.minecraft;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

public class class_11873 extends DataFix {
    private final String field_62422;
    private final TypeReference field_62423;
    private final String field_62424;
    private final String[] field_62425;
    private final Function<Dynamic<?>, Dynamic<?>> field_62426;

    public class_11873(Schema schema, TypeReference typeReference, String string, Function<Dynamic<?>, Dynamic<?>> function, String... strings) {
        super(schema, false);
        this.field_62422 = String.format(Locale.ROOT, "Adding field `%s` to type `%s`", string, typeReference.typeName().toLowerCase());
        this.field_62423 = typeReference;
        this.field_62424 = string;
        this.field_62425 = strings;
        this.field_62426 = function;
    }

    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped(
            this.field_62422,
            this.getInputSchema().getType(this.field_62423),
            this.getOutputSchema().getType(this.field_62423),
            typed -> typed.update(DSL.remainderFinder(), dynamic -> this.method_74015(dynamic, 0))
        );
    }

    private Dynamic<?> method_74015(Dynamic<?> dynamic, int i) {
        if (i >= this.field_62425.length) {
            return dynamic.set(this.field_62424, this.field_62426.apply(dynamic));
        }

        Optional<? extends Dynamic<?>> optional = dynamic.get(this.field_62425[i]).result();
        return optional.isEmpty() ? dynamic : this.method_74015((Dynamic<?>)optional.get(), i + 1);
    }
}

