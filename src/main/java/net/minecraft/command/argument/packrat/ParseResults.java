package net.minecraft.command.argument.packrat;

import com.google.common.annotations.VisibleForTesting;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.util.Util;

public final class ParseResults {
    private static final int field_57529 = -1;
    private static final Object field_57530 = new Object() {
        @Override
        public String toString() {
            return "frame";
        }
    };
    private static final int field_57531 = 2;
    private Object[] field_57532 = new Object[128];
    private int field_57533 = 0;
    private int field_57534 = 0;

    public ParseResults() {
        this.field_57532[0] = field_57530;
        this.field_57532[1] = null;
    }

    private int method_68223(Symbol<?> symbol) {
        for (int i = this.field_57533; i > this.field_57534; i -= 2) {
            Object object = this.field_57532[i];
            assert object instanceof Symbol;
            if (object == symbol) {
                return i + 1;
            }
        }

        return -1;
    }

    public int method_68219(Symbol<?>... symbols) {
        for (int i = this.field_57533; i > this.field_57534; i -= 2) {
            Object object = this.field_57532[i];
            assert object instanceof Symbol;

            for (Symbol<?> symbol : symbols) {
                if (symbol == object) {
                    return i + 1;
                }
            }
        }

        return -1;
    }

    private void method_68218(int i) {
        int j = this.field_57532.length;
        int k = this.field_57533 + 1;
        int l = k + i * 2;
        if (l >= j) {
            int m = Util.method_68172(j, l + 1);
            Object[] objects = new Object[m];
            System.arraycopy(this.field_57532, 0, objects, 0, j);
            this.field_57532 = objects;
        }

        assert this.method_68229();
    }

    private void method_68228() {
        this.field_57533 += 2;
        this.field_57532[this.field_57533] = field_57530;
        this.field_57532[this.field_57533 + 1] = this.field_57534;
        this.field_57534 = this.field_57533;
    }

    public void method_68217() {
        this.method_68218(1);
        this.method_68228();
        assert this.method_68229();
    }

    private int method_68221(int i) {
        return (Integer)this.field_57532[i + 1];
    }

    public void method_68220() {
        assert this.field_57534 != 0;
        this.field_57533 = this.field_57534 - 2;
        this.field_57534 = this.method_68221(this.field_57534);
        assert this.method_68229();
    }

    public void method_68222() {
        int i = this.field_57534;
        int j = (this.field_57533 - this.field_57534) / 2;
        this.method_68218(j + 1);
        this.method_68228();
        int k = i + 2;
        int l = this.field_57533;

        for (int m = 0; m < j; m++) {
            l += 2;
            Object object = this.field_57532[k];
            assert object != null;
            this.field_57532[l] = object;
            this.field_57532[l + 1] = null;
            k += 2;
        }

        this.field_57533 = l;
        assert this.method_68229();
    }

    public void method_68224() {
        for (int i = this.field_57533; i > this.field_57534; i -= 2) {
            assert this.field_57532[i] instanceof Symbol;
            this.field_57532[i + 1] = null;
        }

        assert this.method_68229();
    }

    public void method_68225() {
        int i = this.method_68221(this.field_57534);
        int j = i;
        int k = this.field_57534;

        while (k < this.field_57533) {
            j += 2;
            k += 2;
            Object object = this.field_57532[k];
            assert object instanceof Symbol;
            Object object2 = this.field_57532[k + 1];
            Object object3 = this.field_57532[j];
            if (object3 != object) {
                this.field_57532[j] = object;
                this.field_57532[j + 1] = object2;
            } else if (object2 != null) {
                this.field_57532[j + 1] = object2;
            }
        }

        this.field_57533 = j;
        this.field_57534 = i;
        assert this.method_68229();
    }

    public <T> void put(Symbol<T> symbol, @Nullable T value) {
        int i = this.method_68223(symbol);
        if (i != -1) {
            this.field_57532[i] = value;
        } else {
            this.method_68218(1);
            this.field_57533 += 2;
            this.field_57532[this.field_57533] = symbol;
            this.field_57532[this.field_57533 + 1] = value;
        }

        assert this.method_68229();
    }

    @Nullable
    public <T> T get(Symbol<T> symbol) {
        int i = this.method_68223(symbol);
        return (T)(i != -1 ? this.field_57532[i] : null);
    }

    public <T> T getOrThrow(Symbol<T> symbol) {
        int i = this.method_68223(symbol);
        if (i == -1) {
            throw new IllegalArgumentException("No value for atom " + symbol);
        } else {
            return (T)this.field_57532[i];
        }
    }

    public <T> T getOrDefault(Symbol<T> symbol, T object) {
        int i = this.method_68223(symbol);
        return (T)(i != -1 ? this.field_57532[i] : object);
    }

    @Nullable
    @SafeVarargs
    public final <T> T getAny(Symbol<? extends T>... symbols) {
        int i = this.method_68219(symbols);
        return (T)(i != -1 ? this.field_57532[i] : null);
    }

    @SafeVarargs
    public final <T> T getAnyOrThrow(Symbol<? extends T>... symbols) {
        int i = this.method_68219(symbols);
        if (i == -1) {
            throw new IllegalArgumentException("No value for atoms " + Arrays.toString(symbols));
        } else {
            return (T)this.field_57532[i];
        }
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        boolean bl = true;

        for (int i = 0; i <= this.field_57533; i += 2) {
            Object object = this.field_57532[i];
            Object object2 = this.field_57532[i + 1];
            if (object == field_57530) {
                stringBuilder.append('|');
                bl = true;
            } else {
                if (!bl) {
                    stringBuilder.append(',');
                }

                bl = false;
                stringBuilder.append(object).append(':').append(object2);
            }
        }

        return stringBuilder.toString();
    }

    @VisibleForTesting
    public Map<Symbol<?>, ?> method_68226() {
        HashMap<Symbol<?>, Object> hashMap = new HashMap<>();

        for (int i = this.field_57533; i > this.field_57534; i -= 2) {
            Object object = this.field_57532[i];
            Object object2 = this.field_57532[i + 1];
            hashMap.put((Symbol<?>)object, object2);
        }

        return hashMap;
    }

    public boolean method_68227() {
        for (int i = this.field_57533; i > 0; i--) {
            if (this.field_57532[i] == field_57530) {
                return false;
            }
        }

        if (this.field_57532[0] != field_57530) {
            throw new IllegalStateException("Corrupted stack");
        } else {
            return true;
        }
    }

    private boolean method_68229() {
        assert this.field_57534 >= 0;
        assert this.field_57533 >= this.field_57534;

        for (int i = 0; i <= this.field_57533; i += 2) {
            Object object = this.field_57532[i];
            if (object != field_57530 && !(object instanceof Symbol)) {
                return false;
            }
        }

        for (int j = this.field_57534; j != 0; j = this.method_68221(j)) {
            Object object2 = this.field_57532[j];
            if (object2 != field_57530) {
                return false;
            }
        }

        return true;
    }
}

