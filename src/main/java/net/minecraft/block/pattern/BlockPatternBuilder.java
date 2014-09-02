package net.minecraft.block.pattern;

import com.google.common.base.Joiner;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

public class BlockPatternBuilder {
    private static final Joiner JOINER = Joiner.on(",");
    private final List aisles = Lists.newArrayList();
    private final Map charMap = Maps.newHashMap();
    private int height;
    private int width;

    private BlockPatternBuilder() {
        this.charMap.put(' ', Predicates.alwaysTrue());
    }

    public BlockPatternBuilder aisle(String... var1) {
        if (!ArrayUtils.isEmpty(var1) && !StringUtils.isEmpty(var1[0])) {
            if (this.aisles.isEmpty()) {
                this.height = var1.length;
                this.width = var1[0].length();
            }

            if (var1.length != this.height) {
                throw new IllegalArgumentException("Expected aisle with height of " + this.height + ", but was given one with a height of " + var1.length + ")");
            }

            for (String var5 : var1) {
                if (var5.length() != this.width) {
                    throw new IllegalArgumentException(
                        "Not all rows in the given aisle are the correct width (expected " + this.width + ", found one with " + var5.length() + ")"
                    );
                }

                for (char var9 : var5.toCharArray()) {
                    if (!this.charMap.containsKey(var9)) {
                        this.charMap.put(var9, null);
                    }
                }
            }

            this.aisles.add(var1);
            return this;
        } else {
            throw new IllegalArgumentException("Empty pattern for aisle");
        }
    }

    public static BlockPatternBuilder start() {
        return new BlockPatternBuilder();
    }

    public BlockPatternBuilder where(char var1, Predicate var2) {
        this.charMap.put(var1, var2);
        return this;
    }

    public BlockPattern build() {
        return new BlockPattern(this.getResultPredicates());
    }

    private Predicate[][][] getResultPredicates() {
        this.validate();
        Predicate[][][] var1 = (Predicate[][][])Array.newInstance(Predicate.class, this.aisles.size(), this.height, this.width);

        for (int var2 = 0; var2 < this.aisles.size(); var2++) {
            for (int var3 = 0; var3 < this.height; var3++) {
                for (int var4 = 0; var4 < this.width; var4++) {
                    var1[var2][var3][var4] = (Predicate)this.charMap.get(((String[])this.aisles.get(var2))[var3].charAt(var4));
                }
            }
        }

        return var1;
    }

    private void validate() {
        ArrayList var1 = Lists.newArrayList();

        for (Entry var3 : this.charMap.entrySet()) {
            if (var3.getValue() == null) {
                var1.add(var3.getKey());
            }
        }

        if (!var1.isEmpty()) {
            throw new IllegalStateException("Predicates for character(s) " + JOINER.join(var1) + " are missing");
        }
    }
}

