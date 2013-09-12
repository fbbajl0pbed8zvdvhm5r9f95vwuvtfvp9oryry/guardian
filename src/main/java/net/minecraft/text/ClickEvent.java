package net.minecraft.text;

public class ClickEvent {
    private final ClickEvent__Action action;
    private final String value;

    public ClickEvent(ClickEvent__Action var1, String var2) {
        this.action = var1;
        this.value = var2;
    }

    public ClickEvent__Action getAction() {
        return this.action;
    }

    public String getValue() {
        return this.value;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (var1 != null && this.getClass() == var1.getClass()) {
            ClickEvent var2 = (ClickEvent)var1;
            if (this.action != var2.action) {
                return false;
            } else {
                return this.value != null ? this.value.equals(var2.value) : var2.value == null;
            }
        } else {
            return false;
        }
    }

    @Override
    public String toString() {
        return "ClickEvent{action=" + this.action + ", value='" + this.value + '\'' + '}';
    }

    @Override
    public int hashCode() {
        int var1 = this.action.hashCode();
        return 31 * var1 + (this.value != null ? this.value.hashCode() : 0);
    }
}

