package net.minecraft;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.IOException;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.ChatSerializer;
import net.minecraft.util.Formatting;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class class_4465 {
    private static final Logger field_21910 = LogManager.getLogger();
    private static final class_4458 field_21911 = new class_4458(
        new TranslatableText("resourcePack.broken_assets").formatted(Formatting.RED, Formatting.ITALIC), 4
    );
    private final String field_21912;
    private final Supplier<class_4454> field_21913;
    private final Text field_21914;
    private final Text field_21915;
    private final class_4461 field_21916;
    private final class_4465.class_4466 field_21917;
    private final boolean field_21918;
    private final boolean field_21919;

    @Nullable
    public static <T extends class_4465> T method_21359(
        String string, boolean bl, Supplier<class_4454> supplier, class_4465.class_4467<T> lvt3, class_4465.class_4466 enum_
    ) {
        try (class_4454 closeable = supplier.get()) {
            class_4458 lvt7 = closeable.method_21329(class_4458.field_21894);
            if (bl && lvt7 == null) {
                field_21910.error(
                    "Broken/missing pack.mcmeta detected, fudging it into existance. Please check that your launcher has downloaded all assets for the game correctly!"
                );
                lvt7 = field_21911;
            }

            if (lvt7 != null) {
                return lvt3.create(string, bl, supplier, closeable, lvt7, enum_);
            }

            field_21910.warn("Couldn't find pack meta for pack {}", string);
        } catch (IOException iOException) {
            field_21910.warn("Couldn't get pack info for: {}", iOException.toString());
        }

        return null;
    }

    public class_4465(
        String string, boolean bl, Supplier<class_4454> supplier, Text text, Text text2, class_4461 enum_, class_4465.class_4466 enum_2, boolean bl2
    ) {
        this.field_21912 = string;
        this.field_21913 = supplier;
        this.field_21914 = text;
        this.field_21915 = text2;
        this.field_21916 = enum_;
        this.field_21918 = bl;
        this.field_21917 = enum_2;
        this.field_21919 = bl2;
    }

    public class_4465(String string, boolean bl, Supplier<class_4454> supplier, class_4454 closeable, class_4458 lvt5, class_4465.class_4466 enum_) {
        this(string, bl, supplier, new LiteralText(closeable.method_5899()), lvt5.method_21336(), class_4461.method_21344(lvt5.method_21337()), enum_, false);
    }

    @Environment(EnvType.CLIENT)
    public Text method_21358() {
        return this.field_21914;
    }

    @Environment(EnvType.CLIENT)
    public Text method_21362() {
        return this.field_21915;
    }

    public Text method_21360(boolean bl) {
        return ChatSerializer.method_20188(new LiteralText(this.field_21912))
            .styled(
                style -> style.setFormatting(bl ? Formatting.GREEN : Formatting.RED)
                    .setInsertion(StringArgumentType.escapeIfRequired(this.field_21912))
                    .setHoverEvent(
                        new HoverEvent(HoverEvent.Action.SHOW_TEXT, new LiteralText("").append(this.field_21914).append("\n").append(this.field_21915))
                    )
            );
    }

    public class_4461 method_21363() {
        return this.field_21916;
    }

    public class_4454 method_21364() {
        return this.field_21913.get();
    }

    public String method_21365() {
        return this.field_21912;
    }

    public boolean method_21366() {
        return this.field_21918;
    }

    public boolean method_21367() {
        return this.field_21919;
    }

    public class_4465.class_4466 method_21368() {
        return this.field_21917;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof class_4465)) {
            return false;
        }

        class_4465 lvt2 = (class_4465)object;
        return this.field_21912.equals(lvt2.field_21912);
    }

    @Override
    public int hashCode() {
        return this.field_21912.hashCode();
    }

    public enum class_4466 {
        TOP,
        BOTTOM;

        public <T, P extends class_4465> int method_21370(List<T> list, T object, Function<T, P> function, boolean bl) {
            class_4465.class_4466 enum_ = bl ? this.method_21369() : this;
            if (enum_ == BOTTOM) {
                int i;
                for (i = 0; i < list.size(); i++) {
                    P lvt7 = (P)function.apply(list.get(i));
                    if (!lvt7.method_21367() || lvt7.method_21368() != this) {
                        break;
                    }
                }

                list.add(i, object);
                return i;
            } else {
                int j;
                for (j = list.size() - 1; j >= 0; j--) {
                    P lvt7 = (P)function.apply(list.get(j));
                    if (!lvt7.method_21367() || lvt7.method_21368() != this) {
                        break;
                    }
                }

                list.add(j + 1, object);
                return j + 1;
            }
        }

        public class_4465.class_4466 method_21369() {
            return this == TOP ? BOTTOM : TOP;
        }
    }

    @FunctionalInterface
    public interface class_4467<T extends class_4465> {
        @Nullable
        T create(String string, boolean bl, Supplier<class_4454> supplier, class_4454 closeable, class_4458 var5, class_4465.class_4466 enum_);
    }
}

