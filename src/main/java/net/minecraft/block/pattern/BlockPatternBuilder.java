package net.minecraft.block.pattern;

import com.google.common.base.Joiner;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.lang.reflect.Array;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

public class BlockPatternBuilder {
    private static final Joiner CHAR_JOINER = Joiner.on(",");
    private final List<String[]> pattern = Lists.newArrayList();
    private final Map<Character, Predicate<BlockPointer>> chars = Maps.newHashMap();
    private int height;
    private int width;

    private BlockPatternBuilder() {
        this.chars.put(' ', Predicates.alwaysTrue());
    }

    public BlockPatternBuilder aisle(String... strings) {
        if (!ArrayUtils.isEmpty(strings) && !StringUtils.isEmpty(strings[0])) {
            if (this.pattern.isEmpty()) {
                this.height = strings.length;
                this.width = strings[0].length();
            }

            if (strings.length != this.height) {
                throw new IllegalArgumentException(
                    "Expected aisle with height of " + this.height + ", but was given one with a height of " + strings.length + ")"
                );
            }

            for (String string : strings) {
                if (string.length() != this.width) {
                    throw new IllegalArgumentException(
                        "Not all rows in the given aisle are the correct width (expected " + this.width + ", found one with " + string.length() + ")"
                    );
                }

                for (char c : string.toCharArray()) {
                    if (!this.chars.containsKey(c)) {
                        this.chars.put(c, null);
                    }
                }
            }

            this.pattern.add(strings);
            return this;
        } else {
            throw new IllegalArgumentException("Empty pattern for aisle");
        }
    }

    public static BlockPatternBuilder start() {
        return new BlockPatternBuilder();
    }

    public BlockPatternBuilder with(char c, Predicate<BlockPointer> predicate) {
        this.chars.put(c, predicate);
        return this;
    }

    public BlockPattern build() {
        return new BlockPattern(this.buildPattern());
    }

    private Predicate<BlockPointer>[][][] buildPattern() {
        this.validate();
        Predicate<BlockPointer>[][][] predicates = (Predicate<BlockPointer>[][][])Array.newInstance(
            Predicate.class, this.pattern.size(), this.height, this.width
        );

        for (int i = 0; i < this.pattern.size(); i++) {
            for (int j = 0; j < this.height; j++) {
                for (int k = 0; k < this.width; k++) {
                    predicates[i][j][k] = this.chars.get(this.pattern.get(i)[j].charAt(k));
                }
            }
        }

        return predicates;
    }

    private void validate() {
        List<Character> list = Lists.newArrayList();

        for (Entry<Character, Predicate<BlockPointer>> entry : this.chars.entrySet()) {
            if (entry.getValue() == null) {
                list.add(entry.getKey());
            }
        }

        if (!list.isEmpty()) {
            throw new IllegalStateException("Predicates for character(s) " + CHAR_JOINER.join(list) + " are missing");
        }
    }
}

