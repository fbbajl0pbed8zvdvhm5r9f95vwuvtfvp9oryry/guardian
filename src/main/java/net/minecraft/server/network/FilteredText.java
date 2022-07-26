package net.minecraft.server.network;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.network.chat.FilterMask;

public record FilteredText(String raw, FilterMask mask) {
    public static final FilteredText EMPTY = passThrough("");

    public FilteredText(String string, FilterMask filterMask) {
        this.raw = string;
        this.mask = filterMask;
    }

    public static FilteredText passThrough(String string) {
        return new FilteredText(string, FilterMask.PASS_THROUGH);
    }

    public static FilteredText fullyFiltered(String string) {
        return new FilteredText(string, FilterMask.FULLY_FILTERED);
    }

    @Nullable
    public String filtered() {
        return this.mask.apply(this.raw);
    }

    public String filteredOrEmpty() {
        return (String)Objects.requireNonNullElse(this.filtered(), "");
    }

    public boolean isFiltered() {
        return !this.mask.isEmpty();
    }

    public String raw() {
        return this.raw;
    }

    public FilterMask mask() {
        return this.mask;
    }
}

