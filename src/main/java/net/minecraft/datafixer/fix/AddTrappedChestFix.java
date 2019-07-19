package net.minecraft.datafixer.fix;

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
import net.minecraft.class_1215$class_1216;
import net.minecraft.datafixer.TypeReferences;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AddTrappedChestFix extends DataFix {
    private static final Logger LOGGER = LogManager.getLogger();

    public AddTrappedChestFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType);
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
            new ChoiceTypesFix(this.getOutputSchema(), "AddTrappedChestFix", TypeReferences.BLOCK_ENTITY).makeRule(),
            this.fixTypeEverywhereTyped("Trapped Chest fix", type4, typed -> typed.updateTyped(opticFinder2, typedx -> {
                Optional<? extends Typed<?>> optional = typedx.getOptionalTyped(opticFinder3);
                if (!optional.isPresent()) {
                    return typedx;
                }

                List<? extends Typed<?>> list = optional.get().getAllTyped(opticFinder4);
                IntSet intSet = new IntOpenHashSet();

                for (Typed<?> typed2 : list) {
                    class_1215$class_1216 lvt10 = new class_1215$class_1216(typed2, this.getInputSchema());
                    if (!lvt10.method_5079()) {
                        for (int i = 0; i < 4096; i++) {
                            int j = lvt10.method_5075(i);
                            if (lvt10.method_5180(j)) {
                                intSet.add(lvt10.method_5077() << 12 | i);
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
                    return intSet.contains(LeavesFix.method_5051(kx, lx, m)) ? typedxxx.update(taggedChoiceType.finder(), pair -> pair.mapFirst(string -> {
                        if (!Objects.equals(string, "minecraft:chest")) {
                            LOGGER.warn("Block Entity was expected to be a chest");
                        }

                        return "minecraft:trapped_chest";
                    })) : typedxxx;
                }));
            }))
        );
    }
}

