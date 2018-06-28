package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class EquipmentToArmorAndHandFix extends DataFix {
    public EquipmentToArmorAndHandFix(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    public TypeRewriteRule makeRule() {
        return this.m_62485462(this.getInputSchema().getTypeRaw(DSL.ITEM_STACK));
    }

    private <IS> TypeRewriteRule m_62485462(Type<IS> type) {
        Type<Pair<Either<List<IS>, Unit>, Dynamic<?>>> type2 = DSL.and(DSL.optional(DSL.field("Equipment", DSL.list(type))), DSL.remainderType());
        Type<Pair<Either<List<IS>, Unit>, Pair<Either<List<IS>, Unit>, Dynamic<?>>>> type3 = DSL.and(
            DSL.optional(DSL.field("ArmorItems", DSL.list(type))), DSL.optional(DSL.field("HandItems", DSL.list(type))), DSL.remainderType()
        );
        OpticFinder<Pair<Either<List<IS>, Unit>, Dynamic<?>>> opticFinder = DSL.typeFinder(type2);
        OpticFinder<List<IS>> opticFinder2 = DSL.fieldFinder("Equipment", DSL.list(type));
        return this.fixTypeEverywhereTyped(
            "EntityEquipmentToArmorAndHandFix",
            this.getInputSchema().getType(DSL.ENTITY),
            this.getOutputSchema().getType(DSL.ENTITY),
            typed -> {
                Either<List<IS>, Unit> either = Either.right(DSL.unit());
                Either<List<IS>, Unit> either2 = Either.right(DSL.unit());
                Optional<List<IS>> optional = typed.getOptional(opticFinder2);
                if (optional.isPresent()) {
                    List<IS> list = optional.get();
                    IS object = type.read(new Dynamic<>(typed.getOps()))
                        .getSecond()
                        .orElseThrow(() -> new IllegalStateException("Could not parse newly created empty itemstack."));
                    if (!list.isEmpty()) {
                        either = Either.left(Lists.newArrayList(list.get(0), object));
                    }

                    if (list.size() > 1) {
                        List<IS> list2 = Lists.newArrayList(object, object, object, object);

                        for (int i = 1; i < Math.min(list.size(), 5); i++) {
                            list2.set(i - 1, list.get(i));
                        }

                        either2 = Either.left(list2);
                    }
                }

                Dynamic<?> dynamic = typed.getOrCreate(DSL.remainderFinder());
                Optional<? extends Stream<? extends Dynamic<?>>> optional2 = dynamic.get("DropChances").flatMap(Dynamic::getStream);
                if (optional2.isPresent()) {
                    Iterator<? extends Dynamic<?>> iterator = Stream.concat((Stream<? extends Dynamic<?>>)optional2.get(), Stream.generate(dynamic::empty))
                        .iterator();
                    float f = iterator.next().getNumberValue(0).floatValue();
                    if (!dynamic.get("HandDropChances").isPresent()) {
                        Dynamic<?> dynamic2 = dynamic.empty().merge(dynamic.createFloat(f)).merge(dynamic.createFloat(0.0F));
                        dynamic = dynamic.set("HandDropChances", dynamic2);
                    }

                    if (!dynamic.get("ArmorDropChances").isPresent()) {
                        Dynamic<?> dynamic3 = dynamic.empty()
                            .merge(dynamic.createFloat(iterator.next().getNumberValue(0).floatValue()))
                            .merge(dynamic.createFloat(iterator.next().getNumberValue(0).floatValue()))
                            .merge(dynamic.createFloat(iterator.next().getNumberValue(0).floatValue()))
                            .merge(dynamic.createFloat(iterator.next().getNumberValue(0).floatValue()));
                        dynamic = dynamic.set("ArmorDropChances", dynamic3);
                    }

                    dynamic = dynamic.remove("DropChances");
                }

                return typed.set(opticFinder, type3, Pair.of(either, Pair.of(either2, dynamic)));
            }
        );
    }
}

