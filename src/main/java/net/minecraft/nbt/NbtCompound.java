package net.minecraft.nbt;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NbtCompound implements NbtElement {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Pattern SIMPLE_VALUE_PATTERN = Pattern.compile("[A-Za-z0-9._+-]+");
    private final Map<String, NbtElement> elements = Maps.newHashMap();

    @Override
    public void write(DataOutput dataOutput) throws IOException {
        for (String string : this.elements.keySet()) {
            NbtElement nbtElement = this.elements.get(string);
            writeElement(string, nbtElement, dataOutput);
        }

        dataOutput.writeByte(0);
    }

    @Override
    public void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(384L);
        if (i > 512) {
            throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
        }

        this.elements.clear();

        byte b;
        while ((b = readByte(dataInput, nbtReadLimiter)) != 0) {
            String string = readString(dataInput, nbtReadLimiter);
            nbtReadLimiter.read(224 + 16 * string.length());
            NbtElement nbtElement = createElement(b, string, dataInput, i + 1, nbtReadLimiter);
            if (this.elements.put(string, nbtElement) != null) {
                nbtReadLimiter.read(288L);
            }
        }
    }

    public Set<String> getKeys() {
        return this.elements.keySet();
    }

    @Override
    public byte getType() {
        return 10;
    }

    public int getSize() {
        return this.elements.size();
    }

    public void put(String string, NbtElement nbtElement) {
        this.elements.put(string, nbtElement);
    }

    public void putByte(String string, byte b) {
        this.elements.put(string, new NbtByte(b));
    }

    public void putShort(String string, short s) {
        this.elements.put(string, new NbtShort(s));
    }

    public void putInt(String string, int i) {
        this.elements.put(string, new NbtInt(i));
    }

    public void putLong(String string, long l) {
        this.elements.put(string, new NbtLong(l));
    }

    public void putUuid(String string, UUID uUID) {
        this.putLong(string + "Most", uUID.getMostSignificantBits());
        this.putLong(string + "Least", uUID.getLeastSignificantBits());
    }

    @Nullable
    public UUID getUuid(String string) {
        return new UUID(this.getLong(string + "Most"), this.getLong(string + "Least"));
    }

    public boolean hasUuid(String string) {
        return this.contains(string + "Most", 99) && this.contains(string + "Least", 99);
    }

    public void putFloat(String string, float f) {
        this.elements.put(string, new NbtFloat(f));
    }

    public void putDouble(String string, double d) {
        this.elements.put(string, new NbtDouble(d));
    }

    public void putString(String string, String string2) {
        this.elements.put(string, new NbtString(string2));
    }

    public void putByteArray(String string, byte[] bs) {
        this.elements.put(string, new NbtByteArray(bs));
    }

    public void putIntArray(String string, int[] is) {
        this.elements.put(string, new NbtIntArray(is));
    }

    public void putIntArray(String string, List<Integer> list) {
        this.elements.put(string, new NbtIntArray(list));
    }

    public void putLongArray(String string, long[] ls) {
        this.elements.put(string, new NbtLongArray(ls));
    }

    public void putLongArray(String string, List<Long> list) {
        this.elements.put(string, new NbtLongArray(list));
    }

    public void putBoolean(String string, boolean bl) {
        this.putByte(string, (byte)(bl ? 1 : 0));
    }

    public NbtElement get(String string) {
        return this.elements.get(string);
    }

    public byte getType(String string) {
        NbtElement nbtElement = this.elements.get(string);
        return nbtElement == null ? 0 : nbtElement.getType();
    }

    public boolean contains(String string) {
        return this.elements.containsKey(string);
    }

    public boolean contains(String string, int i) {
        int j = this.getType(string);
        if (j == i) {
            return true;
        } else {
            return i != 99 ? false : j == 1 || j == 2 || j == 3 || j == 4 || j == 5 || j == 6;
        }
    }

    public byte getByte(String string) {
        try {
            if (this.contains(string, 99)) {
                return ((NbtNumber)this.elements.get(string)).getByte();
            }
        } catch (ClassCastException var3) {
        }

        return 0;
    }

    public short getShort(String string) {
        try {
            if (this.contains(string, 99)) {
                return ((NbtNumber)this.elements.get(string)).getShort();
            }
        } catch (ClassCastException var3) {
        }

        return 0;
    }

    public int getInt(String string) {
        try {
            if (this.contains(string, 99)) {
                return ((NbtNumber)this.elements.get(string)).getInt();
            }
        } catch (ClassCastException var3) {
        }

        return 0;
    }

    public long getLong(String string) {
        try {
            if (this.contains(string, 99)) {
                return ((NbtNumber)this.elements.get(string)).getLong();
            }
        } catch (ClassCastException var3) {
        }

        return 0L;
    }

    public float getFloat(String string) {
        try {
            if (this.contains(string, 99)) {
                return ((NbtNumber)this.elements.get(string)).getFloat();
            }
        } catch (ClassCastException var3) {
        }

        return 0.0F;
    }

    public double getDouble(String string) {
        try {
            if (this.contains(string, 99)) {
                return ((NbtNumber)this.elements.get(string)).getDouble();
            }
        } catch (ClassCastException var3) {
        }

        return 0.0;
    }

    public String getString(String string) {
        try {
            if (this.contains(string, 8)) {
                return this.elements.get(string).asString();
            }
        } catch (ClassCastException var3) {
        }

        return "";
    }

    public byte[] getByteArray(String string) {
        try {
            if (this.contains(string, 7)) {
                return ((NbtByteArray)this.elements.get(string)).getByteArray();
            }
        } catch (ClassCastException classCastException) {
            throw new CrashException(this.createCrashReport(string, 7, classCastException));
        }

        return new byte[0];
    }

    public int[] getIntArray(String string) {
        try {
            if (this.contains(string, 11)) {
                return ((NbtIntArray)this.elements.get(string)).getIntArray();
            }
        } catch (ClassCastException classCastException) {
            throw new CrashException(this.createCrashReport(string, 11, classCastException));
        }

        return new int[0];
    }

    public long[] getLongArray(String string) {
        try {
            if (this.contains(string, 12)) {
                return ((NbtLongArray)this.elements.get(string)).getLongArray();
            }
        } catch (ClassCastException classCastException) {
            throw new CrashException(this.createCrashReport(string, 12, classCastException));
        }

        return new long[0];
    }

    public NbtCompound getCompound(String string) {
        try {
            if (this.contains(string, 10)) {
                return (NbtCompound)this.elements.get(string);
            }
        } catch (ClassCastException classCastException) {
            throw new CrashException(this.createCrashReport(string, 10, classCastException));
        }

        return new NbtCompound();
    }

    public NbtList getList(String string, int i) {
        try {
            if (this.getType(string) == 9) {
                NbtList nbtList = (NbtList)this.elements.get(string);
                if (!nbtList.isEmpty() && nbtList.getElementType() != i) {
                    return new NbtList();
                }

                return nbtList;
            }
        } catch (ClassCastException classCastException) {
            throw new CrashException(this.createCrashReport(string, 9, classCastException));
        }

        return new NbtList();
    }

    public boolean getBoolean(String string) {
        return this.getByte(string) != 0;
    }

    public void remove(String string) {
        this.elements.remove(string);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder("{");
        Collection<String> collection = this.elements.keySet();
        if (LOGGER.isDebugEnabled()) {
            List<String> list = Lists.newArrayList(this.elements.keySet());
            Collections.sort(list);
            collection = list;
        }

        for (String string : collection) {
            if (stringBuilder.length() != 1) {
                stringBuilder.append(',');
            }

            stringBuilder.append(handleQuotesAndEscapes(string)).append(':').append(this.elements.get(string));
        }

        return stringBuilder.append('}').toString();
    }

    public boolean isEmpty() {
        return this.elements.isEmpty();
    }

    private CrashReport createCrashReport(final String string, final int i, ClassCastException classCastException) {
        CrashReport crashReport = CrashReport.of(classCastException, "Reading NBT data");
        CrashReportCategory crashReportCategory = crashReport.addCategory("Corrupt NBT tag", 1);
        crashReportCategory.add("Tag type found", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return NbtElement.TYPE_NAMES[NbtCompound.this.elements.get(string).getType()];
            }
        });
        crashReportCategory.add("Tag type expected", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return NbtElement.TYPE_NAMES[i];
            }
        });
        crashReportCategory.add("Tag name", string);
        return crashReport;
    }

    public NbtCompound copy() {
        NbtCompound nbtCompound = new NbtCompound();

        for (String string : this.elements.keySet()) {
            nbtCompound.put(string, this.elements.get(string).copy());
        }

        return nbtCompound;
    }

    @Override
    public boolean equals(Object object) {
        return super.equals(object) && Objects.equals(this.elements.entrySet(), ((NbtCompound)object).elements.entrySet());
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.elements.hashCode();
    }

    private static void writeElement(String string, NbtElement nbtElement, DataOutput dataOutput) throws IOException {
        dataOutput.writeByte(nbtElement.getType());
        if (nbtElement.getType() != 0) {
            dataOutput.writeUTF(string);
            nbtElement.write(dataOutput);
        }
    }

    private static byte readByte(DataInput dataInput, NbtReadLimiter nbtReadLimiter) throws IOException {
        return dataInput.readByte();
    }

    private static String readString(DataInput dataInput, NbtReadLimiter nbtReadLimiter) throws IOException {
        return dataInput.readUTF();
    }

    static NbtElement createElement(byte b, String string, DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        NbtElement nbtElement = NbtElement.create(b);

        try {
            nbtElement.read(dataInput, i, nbtReadLimiter);
            return nbtElement;
        } catch (IOException iOException) {
            CrashReport crashReport = CrashReport.of(iOException, "Loading NBT data");
            CrashReportCategory crashReportCategory = crashReport.addCategory("NBT Tag");
            crashReportCategory.add("Tag name", string);
            crashReportCategory.add("Tag type", b);
            throw new CrashException(crashReport);
        }
    }

    public NbtCompound merge(NbtCompound nbtCompound) {
        for (String string : nbtCompound.elements.keySet()) {
            NbtElement nbtElement = nbtCompound.elements.get(string);
            if (nbtElement.getType() == 10) {
                if (this.contains(string, 10)) {
                    NbtCompound nbtCompound2 = this.getCompound(string);
                    nbtCompound2.merge((NbtCompound)nbtElement);
                } else {
                    this.put(string, nbtElement.copy());
                }
            } else {
                this.put(string, nbtElement.copy());
            }
        }

        return this;
    }

    protected static String handleQuotesAndEscapes(String string) {
        return SIMPLE_VALUE_PATTERN.matcher(string).matches() ? string : NbtString.of(string, true);
    }

    protected static Text handleQuotesAndEscapesPretty(String string) {
        if (SIMPLE_VALUE_PATTERN.matcher(string).matches()) {
            LiteralText literalText = new LiteralText(string);
            literalText.getStyle().setColor(SYNTAX_HIGHLIGHT_KEY);
            return literalText;
        } else {
            LiteralText literalText2 = new LiteralText("\"");
            LiteralText literalText3 = new LiteralText(NbtString.of(string, false));
            literalText3.getStyle().setColor(SYNTAX_HIGHLIGHT_KEY);
            literalText2.append(literalText3);
            literalText2.append("\"");
            return literalText2;
        }
    }

    @Override
    public Text getDisplayText(String string, int i) {
        if (this.elements.isEmpty()) {
            return new LiteralText("{}");
        }

        LiteralText literalText = new LiteralText("{");
        Collection<String> collection = this.elements.keySet();
        if (LOGGER.isDebugEnabled()) {
            List<String> list = Lists.newArrayList(this.elements.keySet());
            Collections.sort(list);
            collection = list;
        }

        if (!string.isEmpty()) {
            literalText.append("\n");
        }

        Iterator<String> iterator = collection.iterator();

        while (iterator.hasNext()) {
            String string2 = iterator.next();
            LiteralText literalText2 = new LiteralText(Strings.repeat(string, i + 1));
            literalText2.append(handleQuotesAndEscapesPretty(string2));
            literalText2.append(": ");
            literalText2.append(this.elements.get(string2).getDisplayText(string, i + 1));
            if (iterator.hasNext()) {
                literalText2.append(',' + (string.isEmpty() ? " " : "\n"));
            }

            literalText.append(literalText2);
        }

        if (!string.isEmpty()) {
            literalText.append("\n" + Strings.repeat(string, i));
        }

        literalText.append("}");
        return literalText;
    }
}

