package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class BlockEntitySignDoubleSidedEditableTextFix extends NamedEntityFix {
    public BlockEntitySignDoubleSidedEditableTextFix(Schema outputSchema, String name, String entityName) {
        super(outputSchema, false, name, References.BLOCK_ENTITY, entityName);
    }

    private static Dynamic<?> fixTag(Dynamic<?> tag) {
        String string = "black";
        Dynamic<?> dynamic = tag.emptyMap();
        dynamic = dynamic.set("messages", getTextList(tag, "Text"));
        dynamic = dynamic.set("filtered_messages", getTextList(tag, "FilteredText"));
        Optional<? extends Dynamic<?>> optional = tag.get("Color").result();
        dynamic = dynamic.set("color", (Dynamic<?>)(optional.isPresent() ? optional.get() : dynamic.createString("black")));
        Optional<? extends Dynamic<?>> optional2 = tag.get("GlowingText").result();
        dynamic = dynamic.set("has_glowing_text", (Dynamic<?>)(optional2.isPresent() ? optional2.get() : dynamic.createBoolean(false)));
        Dynamic<?> dynamic2 = tag.emptyMap();
        Dynamic<?> dynamic3 = getEmptyTextList(tag);
        dynamic2 = dynamic2.set("messages", dynamic3);
        dynamic2 = dynamic2.set("filtered_messages", dynamic3);
        dynamic2 = dynamic2.set("color", dynamic2.createString("black"));
        dynamic2 = dynamic2.set("has_glowing_text", dynamic2.createBoolean(false));
        tag = tag.set("front_text", dynamic);
        return tag.set("back_text", dynamic2);
    }

    private static <T> Dynamic<T> getTextList(Dynamic<T> tag, String key) {
        Dynamic<T> dynamic = tag.createString(getEmptyComponent());
        return tag.createList(
            Stream.of(
                tag.get(key + "1").result().orElse(dynamic),
                tag.get(key + "2").result().orElse(dynamic),
                tag.get(key + "3").result().orElse(dynamic),
                tag.get(key + "4").result().orElse(dynamic)
            )
        );
    }

    private static <T> Dynamic<T> getEmptyTextList(Dynamic<T> tag) {
        Dynamic<T> dynamic = tag.createString(getEmptyComponent());
        return tag.createList(Stream.of(dynamic, dynamic, dynamic, dynamic));
    }

    private static String getEmptyComponent() {
        return Component.Serializer.toJson(CommonComponents.EMPTY);
    }

    @Override
    protected Typed<?> fix(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), BlockEntitySignDoubleSidedEditableTextFix::fixTag);
    }
}

