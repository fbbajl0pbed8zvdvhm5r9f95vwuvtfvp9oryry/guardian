package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public abstract class BlockRenameFixWithJigsaw extends BlockRenameFix {
    private final String name;

    public BlockRenameFixWithJigsaw(Schema schema, String string) {
        super(schema, string);
        this.name = string;
    }

    public TypeRewriteRule makeRule() {
        DSL.TypeReference typeReference = References.BLOCK_ENTITY;
        String string = "minecraft:jigsaw";
        OpticFinder<?> opticFinder = DSL.namedChoice("minecraft:jigsaw", this.getInputSchema().getChoiceType(typeReference, "minecraft:jigsaw"));
        TypeRewriteRule typeRewriteRule = this.fixTypeEverywhereTyped(this.name + " for jigsaw state", this.getInputSchema().getType(typeReference), this.getOutputSchema().getType(typeReference), (typed) -> {
            return typed.updateTyped(opticFinder, this.getOutputSchema().getChoiceType(typeReference, "minecraft:jigsaw"), (typedx) -> {
                return typedx.update(DSL.remainderFinder(), (dynamic) -> {
                    return dynamic.update("final_state", (dynamic2) -> {
                        Optional var10000 = dynamic2.asString().result().map((string) -> {
                            int i = string.indexOf(91);
                            int j = string.indexOf(123);
                            int k = string.length();
                            if (i > 0) {
                                k = Math.min(k, i);
                            }

                            if (j > 0) {
                                k = Math.min(k, j);
                            }

                            String string2 = string.substring(0, k);
                            String string3 = this.fixBlock(string2);
                            return string3 + string.substring(k);
                        });
                        Objects.requireNonNull(dynamic);
                        return (Dynamic)DataFixUtils.orElse(var10000.map(dynamic::createString), dynamic2);
                    });
                });
            });
        });
        return TypeRewriteRule.seq(super.makeRule(), typeRewriteRule);
    }

    public static DataFix create(Schema schema, String string, final Function<String, String> function) {
        return new BlockRenameFixWithJigsaw(schema, string) {
            protected String fixBlock(String string) {
                return (String)function.apply(string);
            }
        };
    }
}

