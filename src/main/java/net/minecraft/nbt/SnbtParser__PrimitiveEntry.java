package net.minecraft.nbt;

class SnbtParser__PrimitiveEntry extends SnbtParser__Entry {
    protected String rawValue;

    public SnbtParser__PrimitiveEntry(String var1, String var2) {
        this.key = var1;
        this.rawValue = var2;
    }

    @Override
    public NbtElement getValue() {
        try {
            if (this.rawValue.matches("[-+]?[0-9]*\\.?[0-9]+[d|D]")) {
                return new NbtDouble(this.key, Double.parseDouble(this.rawValue.substring(0, this.rawValue.length() - 1)));
            }

            if (this.rawValue.matches("[-+]?[0-9]*\\.?[0-9]+[f|F]")) {
                return new NbtFloat(this.key, Float.parseFloat(this.rawValue.substring(0, this.rawValue.length() - 1)));
            }

            if (this.rawValue.matches("[-+]?[0-9]+[b|B]")) {
                return new NbtByte(this.key, Byte.parseByte(this.rawValue.substring(0, this.rawValue.length() - 1)));
            }

            if (this.rawValue.matches("[-+]?[0-9]+[l|L]")) {
                return new NbtLong(this.key, Long.parseLong(this.rawValue.substring(0, this.rawValue.length() - 1)));
            }

            if (this.rawValue.matches("[-+]?[0-9]+[s|S]")) {
                return new NbtShort(this.key, Short.parseShort(this.rawValue.substring(0, this.rawValue.length() - 1)));
            }

            if (this.rawValue.matches("[-+]?[0-9]+")) {
                return new NbtInt(this.key, Integer.parseInt(this.rawValue.substring(0, this.rawValue.length())));
            }

            if (this.rawValue.matches("[-+]?[0-9]*\\.?[0-9]+")) {
                return new NbtDouble(this.key, Double.parseDouble(this.rawValue.substring(0, this.rawValue.length())));
            }

            if (this.rawValue.equalsIgnoreCase("true") || this.rawValue.equalsIgnoreCase("false")) {
                return new NbtByte(this.key, (byte)(Boolean.parseBoolean(this.rawValue) ? 1 : 0));
            }

            if (this.rawValue.startsWith("[") && this.rawValue.endsWith("]")) {
                if (this.rawValue.length() > 2) {
                    String var1 = this.rawValue.substring(1, this.rawValue.length() - 1);
                    String[] var2 = var1.split(",");

                    try {
                        if (var2.length <= 1) {
                            return new NbtIntArray(this.key, new int[]{Integer.parseInt(var1.trim())});
                        }

                        int[] var3 = new int[var2.length];

                        for (int var4 = 0; var4 < var2.length; var4++) {
                            var3[var4] = Integer.parseInt(var2[var4].trim());
                        }

                        return new NbtIntArray(this.key, var3);
                    } catch (NumberFormatException var5) {
                        return new NbtString(this.key, this.rawValue);
                    }
                } else {
                    return new NbtIntArray(this.key);
                }
            } else {
                if (this.rawValue.startsWith("\"") && this.rawValue.endsWith("\"") && this.rawValue.length() > 2) {
                    this.rawValue = this.rawValue.substring(1, this.rawValue.length() - 1);
                }

                this.rawValue = this.rawValue.replaceAll("\\\\\"", "\"");
                return new NbtString(this.key, this.rawValue);
            }
        } catch (NumberFormatException var6) {
            this.rawValue = this.rawValue.replaceAll("\\\\\"", "\"");
            return new NbtString(this.key, this.rawValue);
        }
    }
}

