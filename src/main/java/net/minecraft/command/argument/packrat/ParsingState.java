package net.minecraft.command.argument.packrat;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.class_10842;

public interface ParsingState<S> {
    ParseResults method_68187();

    ParseErrorList<S> getErrors();

    default <T> Optional<T> startParsing(class_10842<S, T> lvt1) {
        T object = this.method_68188(lvt1);
        if (object != null) {
            this.getErrors().setCursor(this.getCursor());
        }

        if (!this.method_68187().method_68227()) {
            throw new IllegalStateException("Malformed scope: " + this.method_68187());
        } else {
            return Optional.ofNullable(object);
        }
    }

    @Nullable
    <T> T method_68188(class_10842<S, T> var1);

    S getReader();

    int getCursor();

    void setCursor(int cursor);

    Cut method_68190();

    void method_68191();

    ParsingState<S> method_68192();
}

