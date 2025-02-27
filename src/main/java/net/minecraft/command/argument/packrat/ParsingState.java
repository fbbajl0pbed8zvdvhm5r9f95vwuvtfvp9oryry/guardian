package net.minecraft.command.argument.packrat;

import java.util.Optional;
import javax.annotation.Nullable;

public interface ParsingState<S> {
    ParseResults getResults();

    ParseErrorList<S> getErrors();

    default <T> Optional<T> startParsing(ParsingRuleEntry<S, T> rule) {
        T object = this.method_68188(rule);
        if (object != null) {
            this.getErrors().setCursor(this.getCursor());
        }

        if (!this.getResults().method_68227()) {
            throw new IllegalStateException("Malformed scope: " + this.getResults());
        } else {
            return Optional.ofNullable(object);
        }
    }

    @Nullable
    <T> T method_68188(ParsingRuleEntry<S, T> parsingRuleEntry);

    S getReader();

    int getCursor();

    void setCursor(int cursor);

    Cut method_68190();

    void method_68191();

    ParsingState<S> method_68192();
}

