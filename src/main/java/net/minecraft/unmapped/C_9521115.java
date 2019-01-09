package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List.ListType;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.datafixer.TypeReferences;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_9521115 extends DataFix {
    private static final Logger f_0872248 = LogManager.getLogger();

    public C_9521115(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getOutputSchema().getType(TypeReferences.CHUNK);
        Type<?> type2 = type.findFieldType("Level");
        Type<?> type3 = type2.findFieldType("TileEntities");
        if (!(type3 instanceof ListType)) {
            throw new IllegalStateException("Tile entity type is not a list type.");
        }

        ListType<?> listType = (ListType<?>)type3;
        OpticFinder<? extends List<?>> opticFinder = DSL.fieldFinder("TileEntities", (Type<? extends List<?>>)listType);
        Type<?> type4 = this.getInputSchema().getType(TypeReferences.CHUNK);
        OpticFinder<?> opticFinder2 = type4.findField("Level");
        OpticFinder<?> opticFinder3 = opticFinder2.type().findField("Sections");
        Type<?> type5 = opticFinder3.type();
        if (!(type5 instanceof ListType)) {
            throw new IllegalStateException("Expecting sections to be a list.");
        }

        Type<?> type6 = ((ListType)type5).getElement();
        OpticFinder<?> opticFinder4 = DSL.typeFinder(type6);
        return TypeRewriteRule.seq(
            new C_5756237(this.getOutputSchema(), "AddTrappedChestFix", TypeReferences.BLOCK_ENTITY).makeRule(),
            this.fixTypeEverywhereTyped("Trapped Chest fix", type4, typed -> typed.updateTyped(opticFinder2, typedx -> {
                Optional<? extends Typed<?>> optional = typedx.getOptionalTyped(opticFinder3);
                if (!optional.isPresent()) {
                    return typedx;
                }

                List<? extends Typed<?>> list = optional.get().getAllTyped(opticFinder4);
                IntSet intSet = new IntOpenHashSet();

                for (Typed<?> typed2 : list) {
                    C_9521115.C_3888450 c_3888450 = new C_9521115.C_3888450(typed2, this.getInputSchema());
                    if (!c_3888450.m_0797500()) {
                        for (int i = 0; i < 4096; i++) {
                            int j = c_3888450.m_2094978(i);
                            if (c_3888450.m_3693706(j)) {
                                intSet.add(c_3888450.m_6321563() << 12 | i);
                            }
                        }
                    }
                }

                Dynamic<?> dynamic = typedx.get(DSL.remainderFinder());
                int k = dynamic.get("xPos").asInt(0);
                int l = dynamic.get("zPos").asInt(0);
                TaggedChoiceType<String> taggedChoiceType = (TaggedChoiceType<String>)this.getInputSchema().findChoiceType(TypeReferences.BLOCK_ENTITY);
                return typedx.updateTyped(opticFinder, typedxx -> typedxx.updateTyped(taggedChoiceType.finder(), typedxxx -> {
                    Dynamic<?> dynamicx = typedxxx.getOrCreate(DSL.remainderFinder());
                    int kx = dynamicx.get("x").asInt(0) - (k << 4);
                    int lx = dynamicx.get("y").asInt(0);
                    int m = dynamicx.get("z").asInt(0) - (l << 4);
                    return intSet.contains(C_0841880.m_2369680(kx, lx, m)) ? typedxxx.update(taggedChoiceType.finder(), pair -> pair.mapFirst(string -> {
                        if (!Objects.equals(string, "minecraft:chest")) {
                            f_0872248.warn("Block Entity was expected to be a chest");
                        }

                        return "minecraft:trapped_chest";
                    })) : typedxxx;
                }));
            }))
        );
    }

    public static final class C_3888450 extends C_0841880.C_0626363 {
        @Nullable
        private IntSet f_6773672;

        public C_3888450(Typed<?> typed, Schema schema) {
            super(typed, schema);
        }

        @Override
        protected boolean m_0324872() {
            this.f_6773672 = new IntOpenHashSet();

            for (int i = 0; i < this.f_7668342.size(); i++) {
                Dynamic<?> dynamic = this.f_7668342.get(i);
                String string = dynamic.get("Name").asString("");
                if (Objects.equals(string, "minecraft:trapped_chest")) {
                    this.f_6773672.add(i);
                }
            }

            return this.f_6773672.isEmpty();
        }

        public boolean m_3693706(int i) {
            return this.f_6773672.contains(i);
        }
    }
}

