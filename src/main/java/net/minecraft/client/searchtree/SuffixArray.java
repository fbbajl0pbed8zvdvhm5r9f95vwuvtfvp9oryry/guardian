package net.minecraft.client.searchtree;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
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
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class SuffixArray<T> {
    private static final boolean DEBUG_COMPARISONS = Boolean.parseBoolean(System.getProperty("SuffixArray.printComparisons", "false"));
    private static final boolean DEBUG_ARRAY = Boolean.parseBoolean(System.getProperty("SuffixArray.printArray", "false"));
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int END_OF_TEXT_MARKER = -1;
    private static final int END_OF_DATA = -2;
    protected final List<T> list = Lists.newArrayList();
    private final IntList chars = new IntArrayList();
    private final IntList wordStarts = new IntArrayList();
    private IntList suffixToT = new IntArrayList();
    private IntList offsets = new IntArrayList();
    private int maxStringLength;

    public void add(T object, String contents) {
        this.maxStringLength = Math.max(this.maxStringLength, contents.length());
        int i = this.list.size();
        this.list.add(object);
        this.wordStarts.add(this.chars.size());

        for (int j = 0; j < contents.length(); j++) {
            this.suffixToT.add(i);
            this.offsets.add(j);
            this.chars.add(contents.charAt(j));
        }

        this.suffixToT.add(i);
        this.offsets.add(contents.length());
        this.chars.add(-1);
    }

    public void generate() {
        int i = this.chars.size();
        int[] is = new int[i];
        int[] js = new int[i];
        int[] ks = new int[i];
        int[] ls = new int[i];
        IntComparator intComparator = (ix, j) -> js[ix] == js[j] ? Integer.compare(ks[ix], ks[j]) : Integer.compare(js[ix], js[j]);
        Swapper swapper = (ix, j) -> {
            if (ix != j) {
                int kx = js[ix];
                js[ix] = js[j];
                js[j] = kx;
                kx = ks[ix];
                ks[ix] = ks[j];
                ks[j] = kx;
                kx = ls[ix];
                ls[ix] = ls[j];
                ls[j] = kx;
            }
        };

        for (int j = 0; j < i; j++) {
            is[j] = this.chars.getInt(j);
        }

        int k = 1;

        for (int l = Math.min(i, this.maxStringLength); k * 2 < l; k *= 2) {
            for (int m = 0; m < i; ls[m] = m++) {
                js[m] = is[m];
                ks[m] = m + k < i ? is[m + k] : -2;
            }

            Arrays.quickSort(0, i, intComparator, swapper);

            for (int n = 0; n < i; n++) {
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

        for (int o = 0; o < i; o++) {
            int p = ls[o];
            this.suffixToT.add(intList.getInt(p));
            this.offsets.add(intList2.getInt(p));
        }

        if (DEBUG_ARRAY) {
            this.print();
        }
    }

    /**
     * Prints the entire array to the logger, on debug level
     */
    private void print() {
        for (int i = 0; i < this.suffixToT.size(); i++) {
            LOGGER.debug("{} {}", i, this.getString(i));
        }

        LOGGER.debug("");
    }

    private String getString(int index) {
        int i = this.offsets.getInt(index);
        int j = this.wordStarts.getInt(this.suffixToT.getInt(index));
        StringBuilder stringBuilder = new StringBuilder();

        for (int k = 0; j + k < this.chars.size(); k++) {
            if (k == i) {
                stringBuilder.append('^');
            }

            int l = this.chars.getInt(j + k);
            if (l == -1) {
                break;
            }

            stringBuilder.append((char)l);
        }

        return stringBuilder.toString();
    }

    private int compare(String string, int index) {
        int i = this.wordStarts.getInt(this.suffixToT.getInt(index));
        int j = this.offsets.getInt(index);

        for (int k = 0; k < string.length(); k++) {
            int l = this.chars.getInt(i + j + k);
            if (l == -1) {
                return 1;
            }

            char c = string.charAt(k);
            char d = (char)l;
            if (c < d) {
                return -1;
            }

            if (c > d) {
                return 1;
            }
        }

        return 0;
    }

    public List<T> search(String query) {
        int i = this.suffixToT.size();
        int j = 0;
        int k = i;

        while (j < k) {
            int l = j + (k - j) / 2;
            int m = this.compare(query, l);
            if (DEBUG_COMPARISONS) {
                LOGGER.debug("comparing lower \"{}\" with {} \"{}\": {}", query, l, this.getString(l), m);
            }

            if (m > 0) {
                j = l + 1;
            } else {
                k = l;
            }
        }

        if (j >= 0 && j < i) {
            int n = j;
            k = i;

            while (j < k) {
                int o = j + (k - j) / 2;
                int p = this.compare(query, o);
                if (DEBUG_COMPARISONS) {
                    LOGGER.debug("comparing upper \"{}\" with {} \"{}\": {}", query, o, this.getString(o), p);
                }

                if (p >= 0) {
                    j = o + 1;
                } else {
                    k = o;
                }
            }

            int q = j;
            IntSet intSet = new IntOpenHashSet();

            for (int r = n; r < q; r++) {
                intSet.add(this.suffixToT.getInt(r));
            }

            int[] is = intSet.toIntArray();
            java.util.Arrays.sort(is);
            Set<T> set = Sets.newLinkedHashSet();

            for (int s : is) {
                set.add(this.list.get(s));
            }

            return Lists.newArrayList(set);
        } else {
            return Collections.emptyList();
        }
    }
}

