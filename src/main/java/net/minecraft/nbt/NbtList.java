package net.minecraft.nbt;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NbtList extends NbtCollection<NbtElement> {
    private static final Logger LOGGER = LogManager.getLogger();
    private List<NbtElement> elements = Lists.newArrayList();
    private byte type = 0;

    @Override
    public void write(DataOutput dataOutput) throws IOException {
        if (this.elements.isEmpty()) {
            this.type = 0;
        } else {
            this.type = this.elements.get(0).getType();
        }

        dataOutput.writeByte(this.type);
        dataOutput.writeInt(this.elements.size());

        for (int i = 0; i < this.elements.size(); i++) {
            this.elements.get(i).write(dataOutput);
        }
    }

    @Override
    public void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(296L);
        if (i > 512) {
            throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
        }

        this.type = dataInput.readByte();
        int j = dataInput.readInt();
        if (this.type == 0 && j > 0) {
            throw new RuntimeException("Missing type on ListTag");
        }

        nbtReadLimiter.read(32L * j);
        this.elements = Lists.newArrayListWithCapacity(j);

        for (int k = 0; k < j; k++) {
            NbtElement nbtElement = NbtElement.create(this.type);
            nbtElement.read(dataInput, i + 1, nbtReadLimiter);
            this.elements.add(nbtElement);
        }
    }

    @Override
    public byte getType() {
        return 9;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder("[");

        for (int i = 0; i < this.elements.size(); i++) {
            if (i != 0) {
                stringBuilder.append(',');
            }

            stringBuilder.append(this.elements.get(i));
        }

        return stringBuilder.append(']').toString();
    }

    public boolean add(NbtElement nbtElement) {
        if (this.updateType(nbtElement)) {
            this.elements.add(nbtElement);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public NbtElement set(int i, NbtElement nbtElement) {
        if (nbtElement.getType() == 0) {
            LOGGER.warn("Invalid TagEnd added to ListTag");
            return this.elements.get(i);
        }

        if (i >= 0 && i < this.elements.size()) {
            if (this.type == 0) {
                this.type = nbtElement.getType();
            } else if (this.type != nbtElement.getType()) {
                LOGGER.warn("Adding mismatching tag types to tag list");
                return this.elements.get(i);
            }

            return this.elements.set(i, nbtElement);
        } else {
            LOGGER.warn("index out of bounds to set tag in tag list");
            return null;
        }
    }

    public NbtElement remove(int i) {
        return this.elements.remove(i);
    }

    @Override
    public boolean isEmpty() {
        return this.elements.isEmpty();
    }

    public NbtCompound getCompound(int i) {
        if (i >= 0 && i < this.elements.size()) {
            NbtElement nbtElement = this.elements.get(i);
            if (nbtElement.getType() == 10) {
                return (NbtCompound)nbtElement;
            }
        }

        return new NbtCompound();
    }

    public NbtList getList(int i) {
        if (i >= 0 && i < this.elements.size()) {
            NbtElement nbtElement = this.elements.get(i);
            if (nbtElement.getType() == 9) {
                return (NbtList)nbtElement;
            }
        }

        return new NbtList();
    }

    public short getShort(int i) {
        if (i >= 0 && i < this.elements.size()) {
            NbtElement nbtElement = this.elements.get(i);
            if (nbtElement.getType() == 2) {
                return ((NbtShort)nbtElement).getShort();
            }
        }

        return 0;
    }

    public int getInt(int i) {
        if (i >= 0 && i < this.elements.size()) {
            NbtElement nbtElement = this.elements.get(i);
            if (nbtElement.getType() == 3) {
                return ((NbtInt)nbtElement).getInt();
            }
        }

        return 0;
    }

    public int[] getIntArray(int i) {
        if (i >= 0 && i < this.elements.size()) {
            NbtElement nbtElement = this.elements.get(i);
            if (nbtElement.getType() == 11) {
                return ((NbtIntArray)nbtElement).getIntArray();
            }
        }

        return new int[0];
    }

    public double getDouble(int i) {
        if (i >= 0 && i < this.elements.size()) {
            NbtElement nbtElement = this.elements.get(i);
            if (nbtElement.getType() == 6) {
                return ((NbtDouble)nbtElement).getDouble();
            }
        }

        return 0.0;
    }

    public float getFloat(int i) {
        if (i >= 0 && i < this.elements.size()) {
            NbtElement nbtElement = this.elements.get(i);
            if (nbtElement.getType() == 5) {
                return ((NbtFloat)nbtElement).getFloat();
            }
        }

        return 0.0F;
    }

    public String getString(int i) {
        if (i >= 0 && i < this.elements.size()) {
            NbtElement nbtElement = this.elements.get(i);
            return nbtElement.getType() == 8 ? nbtElement.asString() : nbtElement.toString();
        } else {
            return "";
        }
    }

    @Override
    public NbtElement get(int i) {
        return i >= 0 && i < this.elements.size() ? this.elements.get(i) : new NbtEnd();
    }

    @Override
    public int size() {
        return this.elements.size();
    }

    @Override
    public NbtElement getUnchecked(int i) {
        return this.elements.get(i);
    }

    @Override
    public void setUnchecked(int i, NbtElement nbtElement) {
        this.elements.set(i, nbtElement);
    }

    @Override
    public void addUnchecked(int i, NbtElement nbtElement) {
        if (this.updateType(nbtElement)) {
            this.elements.add(i, nbtElement);
        }
    }

    private boolean updateType(NbtElement nbtElement) {
        if (nbtElement.getType() == 0) {
            LOGGER.warn("Invalid TagEnd added to ListTag");
            return false;
        }

        if (this.type == 0) {
            this.type = nbtElement.getType();
        } else if (this.type != nbtElement.getType()) {
            LOGGER.warn("Adding mismatching tag types to tag list");
            return false;
        }

        return true;
    }

    @Override
    public void removeUnchecked(int i) {
        this.elements.remove(i);
    }

    public NbtList copy() {
        NbtList nbtList = new NbtList();
        nbtList.type = this.type;

        for (NbtElement nbtElement : this.elements) {
            NbtElement nbtElement2 = nbtElement.copy();
            nbtList.elements.add(nbtElement2);
        }

        return nbtList;
    }

    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof NbtList && Objects.equals(this.elements, ((NbtList)object).elements);
    }

    @Override
    public int hashCode() {
        return this.elements.hashCode();
    }

    @Override
    public Text getDisplayText(String string, int i) {
        if (this.isEmpty()) {
            return new LiteralText("[]");
        }

        Text text = new LiteralText("[");
        if (!string.isEmpty()) {
            text.append("\n");
        }

        for (int j = 0; j < this.elements.size(); j++) {
            Text text2 = new LiteralText(Strings.repeat(string, i + 1));
            text2.append(this.elements.get(j).getDisplayText(string, i + 1));
            if (j != this.elements.size() - 1) {
                text2.append(String.valueOf(',')).append(string.isEmpty() ? " " : "\n");
            }

            text.append(text2);
        }

        if (!string.isEmpty()) {
            text.append("\n").append(Strings.repeat(string, i));
        }

        text.append("]");
        return text;
    }

    public int getElementType() {
        return this.type;
    }

    @Override
    public void clear() {
        this.elements.clear();
    }
}

