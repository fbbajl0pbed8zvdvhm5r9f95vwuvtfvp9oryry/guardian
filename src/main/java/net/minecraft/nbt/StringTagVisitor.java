package net.minecraft.nbt;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

public class StringTagVisitor implements TagVisitor {
    private static final Pattern SIMPLE_VALUE = Pattern.compile("[A-Za-z0-9._+-]+");
    private final StringBuilder builder = new StringBuilder();

    public String visit(Tag tag) {
        tag.accept((TagVisitor)this);
        return this.builder.toString();
    }

    public void visitString(StringTag stringTag) {
        this.builder.append(StringTag.quoteAndEscape(stringTag.getAsString()));
    }

    public void visitByte(ByteTag byteTag) {
        this.builder.append(byteTag.getAsNumber()).append('b');
    }

    public void visitShort(ShortTag shortTag) {
        this.builder.append(shortTag.getAsNumber()).append('s');
    }

    public void visitInt(IntTag intTag) {
        this.builder.append(intTag.getAsNumber());
    }

    public void visitLong(LongTag longTag) {
        this.builder.append(longTag.getAsNumber()).append('L');
    }

    public void visitFloat(FloatTag floatTag) {
        this.builder.append(floatTag.getAsFloat()).append('f');
    }

    public void visitDouble(DoubleTag doubleTag) {
        this.builder.append(doubleTag.getAsDouble()).append('d');
    }

    public void visitByteArray(ByteArrayTag byteArrayTag) {
        this.builder.append("[B;");
        byte[] bs = byteArrayTag.getAsByteArray();

        for(int i = 0; i < bs.length; ++i) {
            if (i != 0) {
                this.builder.append(',');
            }

            this.builder.append(bs[i]).append('B');
        }

        this.builder.append(']');
    }

    public void visitIntArray(IntArrayTag intArrayTag) {
        this.builder.append("[I;");
        int[] is = intArrayTag.getAsIntArray();

        for(int i = 0; i < is.length; ++i) {
            if (i != 0) {
                this.builder.append(',');
            }

            this.builder.append(is[i]);
        }

        this.builder.append(']');
    }

    public void visitLongArray(LongArrayTag longArrayTag) {
        this.builder.append("[L;");
        long[] ls = longArrayTag.getAsLongArray();

        for(int i = 0; i < ls.length; ++i) {
            if (i != 0) {
                this.builder.append(',');
            }

            this.builder.append(ls[i]).append('L');
        }

        this.builder.append(']');
    }

    public void visitList(ListTag listTag) {
        this.builder.append('[');

        for(int i = 0; i < listTag.size(); ++i) {
            if (i != 0) {
                this.builder.append(',');
            }

            this.builder.append((new StringTagVisitor()).visit(listTag.get(i)));
        }

        this.builder.append(']');
    }

    public void visitCompound(CompoundTag compoundTag) {
        this.builder.append('{');
        List<String> list = Lists.newArrayList((Iterable)compoundTag.getAllKeys());
        Collections.sort(list);

        String string;
        for(Iterator var3 = list.iterator(); var3.hasNext(); this.builder.append(handleEscape(string)).append(':').append((new StringTagVisitor()).visit(compoundTag.get(string)))) {
            string = (String)var3.next();
            if (this.builder.length() != 1) {
                this.builder.append(',');
            }
        }

        this.builder.append('}');
    }

    protected static String handleEscape(String string) {
        return SIMPLE_VALUE.matcher(string).matches() ? string : StringTag.quoteAndEscape(string);
    }

    public void visitEnd(EndTag endTag) {
        this.builder.append("END");
    }
}

