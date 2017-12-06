package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Objects;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class NbtString extends NbtElement {
    private String value;

    public NbtString() {
        this("");
    }

    public NbtString(String string) {
        Objects.requireNonNull(string, "Null string not allowed");
        this.value = string;
    }

    @Override
    void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeUTF(this.value);
    }

    @Override
    void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(288L);
        this.value = dataInput.readUTF();
        nbtReadLimiter.read(16 * this.value.length());
    }

    @Override
    public byte getType() {
        return 8;
    }

    @Override
    public String toString() {
        return of(this.value, true);
    }

    public NbtString copy() {
        return new NbtString(this.value);
    }

    @Override
    public boolean isEmpty() {
        return this.value.isEmpty();
    }

    @Override
    public boolean equals(Object object) {
        if (!super.equals(object)) {
            return false;
        }

        NbtString nbtString = (NbtString)object;
        return this.value == null && nbtString.value == null || Objects.equals(this.value, nbtString.value);
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.value.hashCode();
    }

    @Override
    public String asString() {
        return this.value;
    }

    @Override
    public Text getDisplayText(String string, int i) {
        LiteralText literalText = new LiteralText("\"");
        LiteralText literalText2 = new LiteralText(of(this.value, false));
        literalText2.getStyle().setColor(SYNTAX_HIGHLIGHT_STRING);
        literalText.append(literalText2);
        literalText.append("\"");
        return literalText;
    }

    public static String of(String string, boolean bl) {
        StringBuilder stringBuilder = new StringBuilder();
        if (bl) {
            stringBuilder.append('"');
        }

        for (int i = 0; i < string.length(); i++) {
            char c = string.charAt(i);
            if (c == '\\' || c == '"') {
                stringBuilder.append('\\');
            }

            stringBuilder.append(c);
        }

        if (bl) {
            stringBuilder.append('"');
        }

        return stringBuilder.toString();
    }
}

