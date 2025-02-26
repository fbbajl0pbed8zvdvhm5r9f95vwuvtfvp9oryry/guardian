package net.minecraft.command.argument.packrat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_9390$class_9391$class_10840;
import net.minecraft.util.Util;

public interface ParseErrorList<S> {
    void add(int cursor, Suggestable<S> suggestions, Object reason);

    default void add(int cursor, Object reason) {
        this.add(cursor, Suggestable.empty(), reason);
    }

    void setCursor(int cursor);

    class Impl<S> implements ParseErrorList<S> {
        private class_9390$class_9391$class_10840<S>[] errors = new class_9390$class_9391$class_10840[16];
        private int field_57525;
        private int cursor = -1;

        private void moveCursor(int cursor) {
            if (cursor > this.cursor) {
                this.cursor = cursor;
                this.field_57525 = 0;
            }
        }

        @Override
        public void setCursor(int cursor) {
            this.moveCursor(cursor);
        }

        @Override
        public void add(int cursor, Suggestable<S> suggestions, Object reason) {
            this.moveCursor(cursor);
            if (cursor == this.cursor) {
                this.method_68216(suggestions, reason);
            }
        }

        private void method_68216(Suggestable<S> suggestable, Object object) {
            int i = this.errors.length;
            if (this.field_57525 >= i) {
                int j = Util.method_68172(i, this.field_57525 + 1);
                class_9390$class_9391$class_10840<S>[] lvt5 = new class_9390$class_9391$class_10840[j];
                System.arraycopy(this.errors, 0, lvt5, 0, i);
                this.errors = lvt5;
            }

            int k = this.field_57525++;
            class_9390$class_9391$class_10840<S> lvt5 = this.errors[k];
            if (lvt5 == null) {
                lvt5 = new class_9390$class_9391$class_10840<>();
                this.errors[k] = lvt5;
            }

            lvt5.field_57526 = suggestable;
            lvt5.field_57527 = object;
        }

        public List<ParseError<S>> getErrors() {
            int i = this.field_57525;
            if (i == 0) {
                return List.of();
            }

            List<ParseError<S>> list = new ArrayList<>(i);

            for (int j = 0; j < i; j++) {
                class_9390$class_9391$class_10840<S> lvt4 = this.errors[j];
                list.add(new ParseError<>(this.cursor, lvt4.field_57526, lvt4.field_57527));
            }

            return list;
        }

        public int getCursor() {
            return this.cursor;
        }
    }
}

