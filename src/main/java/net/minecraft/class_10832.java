package net.minecraft;

import javax.annotation.Nullable;
import net.minecraft.command.argument.packrat.Cut;
import net.minecraft.command.argument.packrat.ParseErrorList;
import net.minecraft.command.argument.packrat.ParseResults;
import net.minecraft.command.argument.packrat.ParsingRuleEntry;
import net.minecraft.command.argument.packrat.ParsingState;
import net.minecraft.command.argument.packrat.Symbol;
import net.minecraft.util.Util;

public abstract class class_10832<S> implements ParsingState<S> {
    private class_10832.class_10834[] field_57509 = new class_10832.class_10834[256];
    private final ParseErrorList<S> field_57510;
    private final ParseResults field_57511 = new ParseResults();
    private class_10832.class_10836[] field_57512 = new class_10832.class_10836[16];
    private int field_57513;
    private final class_10832<S>.class_10835 field_57514 = new class_10832.class_10835();

    protected class_10832(ParseErrorList<S> parseErrorList) {
        this.field_57510 = parseErrorList;
    }

    @Override
    public ParseResults getResults() {
        return this.field_57511;
    }

    @Override
    public ParseErrorList<S> getErrors() {
        return this.field_57510;
    }

    @Nullable
    @Override
    public <T> T method_68188(ParsingRuleEntry<S, T> parsingRuleEntry) {
        int i = this.getCursor();
        class_10832.class_10834 lvt3 = this.method_68189(i);
        int j = lvt3.method_68196(parsingRuleEntry.getSymbol());
        if (j != -1) {
            class_10832.class_10833<T> record = lvt3.method_68194(j);
            if (record != null) {
                if (record == class_10832.class_10833.field_57515) {
                    return null;
                }

                this.setCursor(record.markAfterParse);
                return record.value;
            }
        } else {
            j = lvt3.method_68197(parsingRuleEntry.getSymbol());
        }

        T object = parsingRuleEntry.getRule().parse(this);
        class_10832.class_10833<T> record2;
        if (object == null) {
            record2 = class_10832.class_10833.method_68193();
        } else {
            int k = this.getCursor();
            record2 = new class_10832.class_10833<>(object, k);
        }

        lvt3.method_68195(j, record2);
        return object;
    }

    private class_10832.class_10834 method_68189(int i) {
        int j = this.field_57509.length;
        if (i >= j) {
            int k = Util.nextCapacity(j, i + 1);
            class_10832.class_10834[] lvt4 = new class_10832.class_10834[k];
            System.arraycopy(this.field_57509, 0, lvt4, 0, j);
            this.field_57509 = lvt4;
        }

        class_10832.class_10834 lvt3 = this.field_57509[i];
        if (lvt3 == null) {
            lvt3 = new class_10832.class_10834();
            this.field_57509[i] = lvt3;
        }

        return lvt3;
    }

    @Override
    public Cut method_68190() {
        int i = this.field_57512.length;
        if (this.field_57513 >= i) {
            int j = Util.nextCapacity(i, this.field_57513 + 1);
            class_10832.class_10836[] cuts = new class_10832.class_10836[j];
            System.arraycopy(this.field_57512, 0, cuts, 0, i);
            this.field_57512 = cuts;
        }

        int k = this.field_57513++;
        class_10832.class_10836 cut = this.field_57512[k];
        if (cut == null) {
            cut = new class_10832.class_10836();
            this.field_57512[k] = cut;
        } else {
            cut.method_68200();
        }

        return cut;
    }

    @Override
    public void method_68191() {
        this.field_57513--;
    }

    @Override
    public ParsingState<S> method_68192() {
        return this.field_57514;
    }

    record class_10833<T>(@Nullable T value, int markAfterParse) {
        public static final class_10832.class_10833<?> field_57515 = new class_10832.class_10833(null, -1);

        public static <T> class_10832.class_10833<T> method_68193() {
            return (class_10832.class_10833<T>)field_57515;
        }
    }

    static class class_10834 {
        public static final int field_57516 = 2;
        private static final int field_57517 = -1;
        private Object[] field_57518 = new Object[16];
        private int field_57519;

        public int method_68196(Symbol<?> symbol) {
            for (int i = 0; i < this.field_57519; i += 2) {
                if (this.field_57518[i] == symbol) {
                    return i;
                }
            }

            return -1;
        }

        public int method_68197(Symbol<?> symbol) {
            int i = this.field_57519;
            this.field_57519 += 2;
            int j = i + 1;
            int k = this.field_57518.length;
            if (j >= k) {
                int l = Util.nextCapacity(k, j + 1);
                Object[] objects = new Object[l];
                System.arraycopy(this.field_57518, 0, objects, 0, k);
                this.field_57518 = objects;
            }

            this.field_57518[i] = symbol;
            return i;
        }

        @Nullable
        public <T> class_10832.class_10833<T> method_68194(int i) {
            return (class_10832.class_10833<T>)this.field_57518[i + 1];
        }

        public void method_68195(int i, class_10832.class_10833<?> record) {
            this.field_57518[i + 1] = record;
        }
    }

    class class_10835 implements ParsingState<S> {
        private final ParseErrorList<S> field_57521 = new class_9390$class_10841<>();

        @Override
        public ParseErrorList<S> getErrors() {
            return this.field_57521;
        }

        @Override
        public ParseResults getResults() {
            return class_10832.this.getResults();
        }

        @Nullable
        @Override
        public <T> T method_68188(ParsingRuleEntry<S, T> parsingRuleEntry) {
            return class_10832.this.method_68188(parsingRuleEntry);
        }

        @Override
        public S getReader() {
            return class_10832.this.getReader();
        }

        @Override
        public int getCursor() {
            return class_10832.this.getCursor();
        }

        @Override
        public void setCursor(int cursor) {
            class_10832.this.setCursor(cursor);
        }

        @Override
        public Cut method_68190() {
            return class_10832.this.method_68190();
        }

        @Override
        public void method_68191() {
            class_10832.this.method_68191();
        }

        @Override
        public ParsingState<S> method_68192() {
            return this;
        }
    }

    static class class_10836 implements Cut {
        private boolean field_57522;

        @Override
        public void cut() {
            this.field_57522 = true;
        }

        @Override
        public boolean method_68199() {
            return this.field_57522;
        }

        public void method_68200() {
            this.field_57522 = false;
        }
    }
}

