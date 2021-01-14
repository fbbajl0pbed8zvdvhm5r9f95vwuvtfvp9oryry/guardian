package net.minecraft.nbt;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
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
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CompoundTag implements Tag {
    public static final Codec<CompoundTag> CODEC = Codec.PASSTHROUGH.comapFlatMap(dynamic -> {
        Tag tag = dynamic.convert(NbtOps.INSTANCE).getValue();
        return tag instanceof CompoundTag ? DataResult.success((CompoundTag)tag) : DataResult.error("Not a compound tag: " + tag);
    }, compoundTag -> new Dynamic<>(NbtOps.INSTANCE, compoundTag));
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Pattern SIMPLE_VALUE = Pattern.compile("[A-Za-z0-9._+-]+");
    public static final TagType<CompoundTag> TYPE = new TagType<CompoundTag>() {
        public CompoundTag load(DataInput input, int depth, NbtAccounter accounter) throws IOException {
            accounter.accountBits(384L);
            if (depth > 512) {
                throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
            }

            Map<String, Tag> map = Maps.newHashMap();

            byte b;
            while ((b = CompoundTag.readNamedTagType(input, accounter)) != 0) {
                String string = CompoundTag.readNamedTagName(input, accounter);
                accounter.accountBits(224 + 16 * string.length());
                Tag tag = CompoundTag.readNamedTagData(TagTypes.getType(b), string, input, depth + 1, accounter);
                if (map.put(string, tag) != null) {
                    accounter.accountBits(288L);
                }
            }

            return new CompoundTag(map);
        }

        @Override
        public String getName() {
            return "COMPOUND";
        }

        @Override
        public String getPrettyName() {
            return "TAG_Compound";
        }
    };
    private final Map<String, Tag> tags;

    protected CompoundTag(Map<String, Tag> tags) {
        this.tags = tags;
    }

    public CompoundTag() {
        this(Maps.newHashMap());
    }

    /**
     * Write the actual data contents of the tag, implemented in NBT extension classes
     */
    @Override
    public void write(DataOutput output) throws IOException {
        for (String string : this.tags.keySet()) {
            Tag tag = this.tags.get(string);
            writeNamedTag(string, tag, output);
        }

        output.writeByte(0);
    }

    /**
     * Gets a set with the names of the keys in the tag compound.
     */
    public Set<String> getAllKeys() {
        return this.tags.keySet();
    }

    /**
     * Gets the type byte for the tag.
     */
    @Override
    public byte getId() {
        return 10;
    }

    @Override
    public TagType<CompoundTag> getType() {
        return TYPE;
    }

    public int size() {
        return this.tags.size();
    }

    @Nullable
    public Tag put(String key, Tag value) {
        return this.tags.put(key, value);
    }

    /**
     * Stores a new NBTTagByte with the given byte value into the map with the given string key.
     */
    public void putByte(String key, byte value) {
        this.tags.put(key, ByteTag.valueOf(value));
    }

    /**
     * Stores a new NBTTagShort with the given short value into the map with the given string key.
     */
    public void putShort(String key, short value) {
        this.tags.put(key, ShortTag.valueOf(value));
    }

    /**
     * Stores a new NBTTagInt with the given integer value into the map with the given string key.
     */
    public void putInt(String key, int value) {
        this.tags.put(key, IntTag.valueOf(value));
    }

    /**
     * Stores a new NBTTagLong with the given long value into the map with the given string key.
     */
    public void putLong(String key, long value) {
        this.tags.put(key, LongTag.valueOf(value));
    }

    public void putUUID(String key, UUID value) {
        this.tags.put(key, NbtUtils.createUUID(value));
    }

    public UUID getUUID(String key) {
        return NbtUtils.loadUUID(this.get(key));
    }

    public boolean hasUUID(String key) {
        Tag tag = this.get(key);
        return tag != null && tag.getType() == IntArrayTag.TYPE && ((IntArrayTag)tag).getAsIntArray().length == 4;
    }

    /**
     * Stores a new NBTTagFloat with the given float value into the map with the given string key.
     */
    public void putFloat(String key, float value) {
        this.tags.put(key, FloatTag.valueOf(value));
    }

    /**
     * Stores a new NBTTagDouble with the given double value into the map with the given string key.
     */
    public void putDouble(String key, double value) {
        this.tags.put(key, DoubleTag.valueOf(value));
    }

    /**
     * Stores a new NBTTagString with the given string value into the map with the given string key.
     */
    public void putString(String key, String value) {
        this.tags.put(key, StringTag.valueOf(value));
    }

    /**
     * Stores a new NBTTagByteArray with the given array as data into the map with the given string key.
     */
    public void putByteArray(String key, byte[] value) {
        this.tags.put(key, new ByteArrayTag(value));
    }

    /**
     * Stores a new NBTTagIntArray with the given array as data into the map with the given string key.
     */
    public void putIntArray(String key, int[] value) {
        this.tags.put(key, new IntArrayTag(value));
    }

    public void putIntArray(String key, List<Integer> value) {
        this.tags.put(key, new IntArrayTag(value));
    }

    public void putLongArray(String key, long[] value) {
        this.tags.put(key, new LongArrayTag(value));
    }

    public void putLongArray(String key, List<Long> value) {
        this.tags.put(key, new LongArrayTag(value));
    }

    /**
     * Stores the given boolean value as a NBTTagByte, storing 1 for true and 0 for false, using the given string key.
     */
    public void putBoolean(String key, boolean value) {
        this.tags.put(key, ByteTag.valueOf(value));
    }

    /**
     * gets a generic tag with the specified name
     */
    @Nullable
    public Tag get(String key) {
        return this.tags.get(key);
    }

    /**
     * Gets the byte identifier of the tag of the specified {@code key}, or {@code 0} if no tag exists for the {@code key}.
     */
    public byte getTagType(String key) {
        Tag tag = this.tags.get(key);
        return tag == null ? 0 : tag.getId();
    }

    /**
     * Returns whether the given string has been previously stored as a key in the map.
     */
    public boolean contains(String key) {
        return this.tags.containsKey(key);
    }

    /**
     * Returns whether the tag of the specified {@code key} is a particular {@code tagType}. If the {@code tagType} is {@code 99}, all numeric tags will be checked against the type of the stored tag.
     */
    public boolean contains(String key, int tagType) {
        int i = this.getTagType(key);
        if (i == tagType) {
            return true;
        } else {
            return tagType != 99 ? false : i == 1 || i == 2 || i == 3 || i == 4 || i == 5 || i == 6;
        }
    }

    /**
     * Retrieves a byte value using the specified key, or 0 if no such key was stored.
     */
    public byte getByte(String key) {
        try {
            if (this.contains(key, 99)) {
                return ((NumericTag)this.tags.get(key)).getAsByte();
            }
        } catch (ClassCastException var3) {
        }

        return 0;
    }

    /**
     * Retrieves a short value using the specified key, or 0 if no such key was stored.
     */
    public short getShort(String key) {
        try {
            if (this.contains(key, 99)) {
                return ((NumericTag)this.tags.get(key)).getAsShort();
            }
        } catch (ClassCastException var3) {
        }

        return 0;
    }

    /**
     * Retrieves an integer value using the specified key, or 0 if no such key was stored.
     */
    public int getInt(String key) {
        try {
            if (this.contains(key, 99)) {
                return ((NumericTag)this.tags.get(key)).getAsInt();
            }
        } catch (ClassCastException var3) {
        }

        return 0;
    }

    /**
     * Retrieves a long value using the specified key, or 0 if no such key was stored.
     */
    public long getLong(String key) {
        try {
            if (this.contains(key, 99)) {
                return ((NumericTag)this.tags.get(key)).getAsLong();
            }
        } catch (ClassCastException var3) {
        }

        return 0L;
    }

    /**
     * Retrieves a float value using the specified key, or 0 if no such key was stored.
     */
    public float getFloat(String key) {
        try {
            if (this.contains(key, 99)) {
                return ((NumericTag)this.tags.get(key)).getAsFloat();
            }
        } catch (ClassCastException var3) {
        }

        return 0.0F;
    }

    /**
     * Retrieves a double value using the specified key, or 0 if no such key was stored.
     */
    public double getDouble(String key) {
        try {
            if (this.contains(key, 99)) {
                return ((NumericTag)this.tags.get(key)).getAsDouble();
            }
        } catch (ClassCastException var3) {
        }

        return 0.0;
    }

    /**
     * Retrieves a string value using the specified key, or an empty string if no such key was stored.
     */
    public String getString(String key) {
        try {
            if (this.contains(key, 8)) {
                return this.tags.get(key).getAsString();
            }
        } catch (ClassCastException var3) {
        }

        return "";
    }

    /**
     * Retrieves a byte array using the specified key, or a zero-length array if no such key was stored.
     */
    public byte[] getByteArray(String key) {
        try {
            if (this.contains(key, 7)) {
                return ((ByteArrayTag)this.tags.get(key)).getAsByteArray();
            }
        } catch (ClassCastException classCastException) {
            throw new ReportedException(this.createReport(key, ByteArrayTag.TYPE, classCastException));
        }

        return new byte[0];
    }

    /**
     * Retrieves an int array using the specified key, or a zero-length array if no such key was stored.
     */
    public int[] getIntArray(String key) {
        try {
            if (this.contains(key, 11)) {
                return ((IntArrayTag)this.tags.get(key)).getAsIntArray();
            }
        } catch (ClassCastException classCastException) {
            throw new ReportedException(this.createReport(key, IntArrayTag.TYPE, classCastException));
        }

        return new int[0];
    }

    public long[] getLongArray(String key) {
        try {
            if (this.contains(key, 12)) {
                return ((LongArrayTag)this.tags.get(key)).getAsLongArray();
            }
        } catch (ClassCastException classCastException) {
            throw new ReportedException(this.createReport(key, LongArrayTag.TYPE, classCastException));
        }

        return new long[0];
    }

    /**
     * Retrieves a NBTTagCompound subtag matching the specified key, or a new empty NBTTagCompound if no such key was stored.
     */
    public CompoundTag getCompound(String key) {
        try {
            if (this.contains(key, 10)) {
                return (CompoundTag)this.tags.get(key);
            }
        } catch (ClassCastException classCastException) {
            throw new ReportedException(this.createReport(key, TYPE, classCastException));
        }

        return new CompoundTag();
    }

    /**
     * Gets the NBTTagList object with the given name.
     */
    public ListTag getList(String key, int tagType) {
        try {
            if (this.getTagType(key) == 9) {
                ListTag listTag = (ListTag)this.tags.get(key);
                if (!listTag.isEmpty() && listTag.getElementType() != tagType) {
                    return new ListTag();
                }

                return listTag;
            }
        } catch (ClassCastException classCastException) {
            throw new ReportedException(this.createReport(key, ListTag.TYPE, classCastException));
        }

        return new ListTag();
    }

    /**
     * Retrieves a boolean value using the specified key, or false if no such key was stored. This uses the getByte method.
     */
    public boolean getBoolean(String key) {
        return this.getByte(key) != 0;
    }

    /**
     * Remove the specified tag.
     */
    public void remove(String key) {
        this.tags.remove(key);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder("{");
        Collection<String> collection = this.tags.keySet();
        if (LOGGER.isDebugEnabled()) {
            List<String> list = Lists.newArrayList(this.tags.keySet());
            Collections.sort(list);
            collection = list;
        }

        for (String string : collection) {
            if (stringBuilder.length() != 1) {
                stringBuilder.append(',');
            }

            stringBuilder.append(handleEscape(string)).append(':').append(this.tags.get(string));
        }

        return stringBuilder.append('}').toString();
    }

    public boolean isEmpty() {
        return this.tags.isEmpty();
    }

    private CrashReport createReport(String tagName, TagType<?> type, ClassCastException exception) {
        CrashReport crashReport = CrashReport.forThrowable(exception, "Reading NBT data");
        CrashReportCategory crashReportCategory = crashReport.addCategory("Corrupt NBT tag", 1);
        crashReportCategory.setDetail("Tag type found", () -> this.tags.get(tagName).getType().getName());
        crashReportCategory.setDetail("Tag type expected", type::getName);
        crashReportCategory.setDetail("Tag name", tagName);
        return crashReport;
    }

    /**
     * Creates a clone of the tag.
     */
    public CompoundTag copy() {
        Map<String, Tag> map = Maps.newHashMap(Maps.transformValues(this.tags, Tag::copy));
        return new CompoundTag(map);
    }

    @Override
    public boolean equals(Object other) {
        return this == other ? true : other instanceof CompoundTag && Objects.equals(this.tags, ((CompoundTag)other).tags);
    }

    @Override
    public int hashCode() {
        return this.tags.hashCode();
    }

    private static void writeNamedTag(String name, Tag tag, DataOutput output) throws IOException {
        output.writeByte(tag.getId());
        if (tag.getId() != 0) {
            output.writeUTF(name);
            tag.write(output);
        }
    }

    private static byte readNamedTagType(DataInput input, NbtAccounter accounter) throws IOException {
        return input.readByte();
    }

    private static String readNamedTagName(DataInput input, NbtAccounter accounter) throws IOException {
        return input.readUTF();
    }

    private static Tag readNamedTagData(TagType<?> type, String name, DataInput input, int depth, NbtAccounter accounter) {
        try {
            return type.load(input, depth, accounter);
        } catch (IOException iOException) {
            CrashReport crashReport = CrashReport.forThrowable(iOException, "Loading NBT data");
            CrashReportCategory crashReportCategory = crashReport.addCategory("NBT Tag");
            crashReportCategory.setDetail("Tag name", name);
            crashReportCategory.setDetail("Tag type", type.getName());
            throw new ReportedException(crashReport);
        }
    }

    /**
     * Copies all the tags of {@code other} into this tag, then returns itself.
     * @see #copy()
     */
    public CompoundTag merge(CompoundTag other) {
        for (String string : other.tags.keySet()) {
            Tag tag = other.tags.get(string);
            if (tag.getId() == 10) {
                if (this.contains(string, 10)) {
                    CompoundTag compoundTag = this.getCompound(string);
                    compoundTag.merge((CompoundTag)tag);
                } else {
                    this.put(string, tag.copy());
                }
            } else {
                this.put(string, tag.copy());
            }
        }

        return this;
    }

    protected static String handleEscape(String string) {
        return SIMPLE_VALUE.matcher(string).matches() ? string : StringTag.quoteAndEscape(string);
    }

    protected static Component handleEscapePretty(String string) {
        if (SIMPLE_VALUE.matcher(string).matches()) {
            return new TextComponent(string).withStyle(SYNTAX_HIGHLIGHTING_KEY);
        }

        String string2 = StringTag.quoteAndEscape(string);
        String string3 = string2.substring(0, 1);
        Component component = new TextComponent(string2.substring(1, string2.length() - 1)).withStyle(SYNTAX_HIGHLIGHTING_KEY);
        return new TextComponent(string3).append(component).append(string3);
    }

    @Override
    public Component getPrettyDisplay(String string, int i) {
        if (this.tags.isEmpty()) {
            return new TextComponent("{}");
        }

        MutableComponent mutableComponent = new TextComponent("{");
        Collection<String> collection = this.tags.keySet();
        if (LOGGER.isDebugEnabled()) {
            List<String> list = Lists.newArrayList(this.tags.keySet());
            Collections.sort(list);
            collection = list;
        }

        if (!string.isEmpty()) {
            mutableComponent.append("\n");
        }

        Iterator<String> iterator = collection.iterator();

        while (iterator.hasNext()) {
            String string2 = iterator.next();
            MutableComponent mutableComponent2 = new TextComponent(Strings.repeat(string, i + 1))
                .append(handleEscapePretty(string2))
                .append(String.valueOf(':'))
                .append(" ")
                .append(this.tags.get(string2).getPrettyDisplay(string, i + 1));
            if (iterator.hasNext()) {
                mutableComponent2.append(String.valueOf(',')).append(string.isEmpty() ? " " : "\n");
            }

            mutableComponent.append(mutableComponent2);
        }

        if (!string.isEmpty()) {
            mutableComponent.append("\n").append(Strings.repeat(string, i));
        }

        mutableComponent.append("}");
        return mutableComponent;
    }

    protected Map<String, Tag> entries() {
        return Collections.unmodifiableMap(this.tags);
    }
}

