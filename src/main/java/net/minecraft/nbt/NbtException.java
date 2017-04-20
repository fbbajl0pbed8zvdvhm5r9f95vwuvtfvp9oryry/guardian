package net.minecraft.nbt;

public class NbtException extends Exception {
    public NbtException(String string, String string2, int i) {
        super(string + " at: " + buildContext(string2, i));
    }

    private static String buildContext(String string, int i) {
        StringBuilder stringBuilder = new StringBuilder();
        int j = Math.min(string.length(), i);
        if (j > 35) {
            stringBuilder.append("...");
        }

        stringBuilder.append(string.substring(Math.max(0, j - 35), j));
        stringBuilder.append("<--[HERE]");
        return stringBuilder.toString();
    }
}

