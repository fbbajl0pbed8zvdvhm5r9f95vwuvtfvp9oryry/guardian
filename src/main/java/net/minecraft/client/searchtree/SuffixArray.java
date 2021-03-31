package net.minecraft.client.searchtree;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.Arrays;
import it.unimi.dsi.fastutil.Swapper;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntComparator;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SuffixArray<T> {
    private static final boolean DEBUG_COMPARISONS = Boolean.parseBoolean(System.getProperty("SuffixArray.printComparisons", "false"));
    private static final boolean DEBUG_ARRAY = Boolean.parseBoolean(System.getProperty("SuffixArray.printArray", "false"));
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int END_OF_TEXT_MARKER = -1;
    private static final int END_OF_DATA = -2;
    protected final List<T> list = Lists.newArrayList();
    private final IntList chars = new IntArrayList();
    private final IntList wordStarts = new IntArrayList();
    private IntList suffixToT = new IntArrayList();
    private IntList offsets = new IntArrayList();
    private int maxStringLength;

    public void add(T object, String string) {
        this.maxStringLength = Math.max(this.maxStringLength, string.length());
        int i = this.list.size();
        this.list.add(object);
        this.wordStarts.add(this.chars.size());

        for(int j = 0; j < string.length(); ++j) {
            this.suffixToT.add(i);
            this.offsets.add(j);
            this.chars.add(string.charAt(j));
        }

        this.suffixToT.add(i);
        this.offsets.add(string.length());
        this.chars.add(-1);
    }

    public void generate() {
        int i = this.chars.size();
        int[] is = new int[i];
        final int[] js = new int[i];
        final int[] ks = new int[i];
        int[] ls = new int[i];
        IntComparator intComparator = new IntComparator() {
            public int compare(int i, int j) {
                return js[i] == js[j] ? Integer.compare(ks[i], ks[j]) : Integer.compare(js[i], js[j]);
            }

            public int compare(Integer integer, Integer integer2) {
                return this.compare(integer, integer2);
            }
        };
        Swapper swapper = (ix, j) -> {
            if (ix != j) {
                int k = js[ix];
                js[ix] = js[j];
                js[j] = k;
                k = ks[ix];
                ks[ix] = ks[j];
                ks[j] = k;
                k = ls[ix];
                ls[ix] = ls[j];
                ls[j] = k;
            }

        };

        int k;
        for(k = 0; k < i; ++k) {
            is[k] = this.chars.getInt(k);
        }

        k = 1;

        for(int l = Math.min(i, this.maxStringLength); k * 2 < l; k *= 2) {
            int n;
            for(n = 0; n < i; ls[n] = n++) {
                js[n] = is[n];
                ks[n] = n + k < i ? is[n + k] : -2;
            }

            Arrays.quickSort(0, i, intComparator, swapper);

            for(n = 0; n < i; ++n) {
                if (n > 0 && js[n] == js[n - 1] && ks[n] == ks[n - 1]) {
                    is[ls[n]] = is[ls[n - 1]];
                } else {
                    is[ls[n]] = n;
                }
            }
        }

        IntList intList = this.suffixToT;
        IntList intList2 = this.offsets;
        this.suffixToT = new IntArrayList(intList.size());
        this.offsets = new IntArrayList(intList2.size());

        for(int o = 0; o < i; ++o) {
            int p = ls[o];
            this.suffixToT.add(intList.getInt(p));
            this.offsets.add(intList2.getInt(p));
        }

        if (DEBUG_ARRAY) {
            this.print();
        }

    }

    private void print() {
        for(int i = 0; i < this.suffixToT.size(); ++i) {
            LOGGER.debug((String)"{} {}", (Object)i, (Object)this.getString(i));
        }

        LOGGER.debug("");
    }

    private String getString(int i) {
        int j = this.offsets.getInt(i);
        int k = this.wordStarts.getInt(this.suffixToT.getInt(i));
        StringBuilder stringBuilder = new StringBuilder();

        for(int l = 0; k + l < this.chars.size(); ++l) {
            if (l == j) {
                stringBuilder.append('^');
            }

            int m = this.chars.get(k + l);
            if (m == -1) {
                break;
            }

            stringBuilder.append((char)m);
        }

        return stringBuilder.toString();
    }

    private int compare(String string, int i) {
        int j = this.wordStarts.getInt(this.suffixToT.getInt(i));
        int k = this.offsets.getInt(i);

        for(int l = 0; l < string.length(); ++l) {
            int m = this.chars.getInt(j + k + l);
            if (m == -1) {
                return 1;
            }

            char c = string.charAt(l);
            char d = (char)m;
            if (c < d) {
                return -1;
            }

            if (c > d) {
                return 1;
            }
        }

        return 0;
    }

    public List<T> search(String string) {
        int i = this.suffixToT.size();
        int j = 0;
        int k = i;

        int n;
        int o;
        while(j < k) {
            n = j + (k - j) / 2;
            o = this.compare(string, n);
            if (DEBUG_COMPARISONS) {
                LOGGER.debug((String)"comparing lower \"{}\" with {} \"{}\": {}", (Object)string, n, this.getString(n), o);
            }

            if (o > 0) {
                j = n + 1;
            } else {
                k = n;
            }
        }

        if (j >= 0 && j < i) {
            n = j;
            k = i;

            while(j < k) {
                o = j + (k - j) / 2;
                int p = this.compare(string, o);
                if (DEBUG_COMPARISONS) {
                    LOGGER.debug((String)"comparing upper \"{}\" with {} \"{}\": {}", (Object)string, o, this.getString(o), p);
                }

                if (p >= 0) {
                    j = o + 1;
                } else {
                    k = o;
                }
            }

            o = j;
            IntSet intSet = new IntOpenHashSet();

            for(int r = n; r < o; ++r) {
                intSet.add(this.suffixToT.getInt(r));
            }

            int[] is = intSet.toIntArray();
            java.util.Arrays.sort(is);
            Set<T> set = Sets.newLinkedHashSet();
            int[] var10 = is;
            int var11 = is.length;

            for(int var12 = 0; var12 < var11; ++var12) {
                int s = var10[var12];
                set.add(this.list.get(s));
            }

            return Lists.newArrayList((Iterable)set);
        } else {
            return Collections.emptyList();
        }
    }
}

