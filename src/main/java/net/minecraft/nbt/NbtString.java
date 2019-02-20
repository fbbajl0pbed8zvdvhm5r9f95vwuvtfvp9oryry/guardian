package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Objects;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class NbtString implements NbtElement {
    private String value;

    public NbtString() {
        this("");
    }

    public NbtString(String string) {
        Objects.requireNonNull(string, "Null string not allowed");
        this.value = string;
    }

    @Override
    public void write(DataOutput dataOutput) throws IOException {
        dataOutput.writeUTF(this.value);
    }

    @Override
    public void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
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
        return of(this.value);
    }

    public NbtString copy() {
        return new NbtString(this.value);
    }

    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof NbtString && Objects.equals(this.value, ((NbtString)object).value);
    }

    @Override
    public int hashCode() {
        return this.value.hashCode();
    }

    @Override
    public String asString() {
        return this.value;
    }

    @Override
    public Text getDisplayText(String string, int i) {
        String string2 = of(this.value);
        String string3 = string2.substring(0, 1);
        Text text = new LiteralText(string2.substring(1, string2.length() - 1)).setFormatting(SYNTAX_HIGHLIGHT_STRING);
        return new LiteralText(string3).append(text).append(string3);
    }

    public static String of(String string) {
        StringBuilder stringBuilder = new StringBuilder(" ");
        char c = 0;

        for (int i = 0; i < string.length(); i++) {
            char d = string.charAt(i);
            if (d == '\\') {
                stringBuilder.append('\\');
            } else if (d == '"' || d == '\'') {
                if (c == 0) {
                    c = (char)(d == '"' ? 39 : 34);
                }

                if (c == d) {
                    stringBuilder.append('\\');
                }
            }

            stringBuilder.append(d);
        }

        if (c == 0) {
            c = '"';
        }

        stringBuilder.setCharAt(0, c);
        stringBuilder.append(c);
        return stringBuilder.toString();
    }
}

