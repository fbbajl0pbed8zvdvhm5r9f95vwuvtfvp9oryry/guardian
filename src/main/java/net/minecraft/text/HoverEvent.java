package net.minecraft.text;

public class HoverEvent {
    private final HoverEvent__Action action;
    private final Text value;

    public HoverEvent(HoverEvent__Action var1, Text var2) {
        this.action = var1;
        this.value = var2;
    }

    public HoverEvent__Action getAction() {
        return this.action;
    }

    public Text getValue() {
        return this.value;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (var1 != null && this.getClass() == var1.getClass()) {
            HoverEvent var2 = (HoverEvent)var1;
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
        return "HoverEvent{action=" + this.action + ", value='" + this.value + '\'' + '}';
    }

    @Override
    public int hashCode() {
        int var1 = this.action.hashCode();
        return 31 * var1 + (this.value != null ? this.value.hashCode() : 0);
    }
}

