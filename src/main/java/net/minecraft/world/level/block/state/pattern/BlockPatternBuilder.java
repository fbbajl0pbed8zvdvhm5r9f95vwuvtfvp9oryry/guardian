package net.minecraft.world.level.block.state.pattern;

import com.google.common.base.Joiner;
import com.google.common.base.Predicates;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.lang.reflect.Array;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

public class BlockPatternBuilder {
    private static final Joiner COMMA_JOINED = Joiner.on(",");
    private final List<String[]> pattern = Lists.newArrayList();
    private final Map<Character, Predicate<BlockInWorld>> lookup = Maps.newHashMap();
    private int height;
    private int width;

    private BlockPatternBuilder() {
        this.lookup.put(' ', Predicates.alwaysTrue());
    }

    public BlockPatternBuilder aisle(String... strings) {
        if (!ArrayUtils.isEmpty((Object[])strings) && !StringUtils.isEmpty(strings[0])) {
            if (this.pattern.isEmpty()) {
                this.height = strings.length;
                this.width = strings[0].length();
            }

            if (strings.length != this.height) {
                throw new IllegalArgumentException("Expected aisle with height of " + this.height + ", but was given one with a height of " + strings.length + ")");
            } else {
                String[] var2 = strings;
                int var3 = strings.length;

                for(int var4 = 0; var4 < var3; ++var4) {
                    String string = var2[var4];
                    if (string.length() != this.width) {
                        int var10002 = this.width;
                        throw new IllegalArgumentException("Not all rows in the given aisle are the correct width (expected " + var10002 + ", found one with " + string.length() + ")");
                    }

                    char[] var6 = string.toCharArray();
                    int var7 = var6.length;

                    for(int var8 = 0; var8 < var7; ++var8) {
                        char c = var6[var8];
                        if (!this.lookup.containsKey(c)) {
                            this.lookup.put(c, (Object)null);
                        }
                    }
                }

                this.pattern.add(strings);
                return this;
            }
        } else {
            throw new IllegalArgumentException("Empty pattern for aisle");
        }
    }

    public static BlockPatternBuilder start() {
        return new BlockPatternBuilder();
    }

    public BlockPatternBuilder where(char c, Predicate<BlockInWorld> predicate) {
        this.lookup.put(c, predicate);
        return this;
    }

    public BlockPattern build() {
        return new BlockPattern(this.createPattern());
    }

    private Predicate<BlockInWorld>[][][] createPattern() {
        this.ensureAllCharactersMatched();
        Predicate<BlockInWorld>[][][] predicates = (Predicate[][][])Array.newInstance(Predicate.class, new int[]{this.pattern.size(), this.height, this.width});

        for(int i = 0; i < this.pattern.size(); ++i) {
            for(int j = 0; j < this.height; ++j) {
                for(int k = 0; k < this.width; ++k) {
                    predicates[i][j][k] = (Predicate)this.lookup.get(((String[])this.pattern.get(i))[j].charAt(k));
                }
            }
        }

        return predicates;
    }

    private void ensureAllCharactersMatched() {
        List<Character> list = Lists.newArrayList();
        Iterator var2 = this.lookup.entrySet().iterator();

        while(var2.hasNext()) {
            Map.Entry<Character, Predicate<BlockInWorld>> entry = (Map.Entry)var2.next();
            if (entry.getValue() == null) {
                list.add((Character)entry.getKey());
            }
        }

        if (!list.isEmpty()) {
            throw new IllegalStateException("Predicates for character(s) " + COMMA_JOINED.join((Iterable)list) + " are missing");
        }
    }
}

