class ew extends et {
    protected String b;

    public ew(String var1, String var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public ep a() {
        try {
            if (this.b.matches("[-+]?[0-9]*\\.?[0-9]+[d|D]")) {
                return new ed(Double.parseDouble(this.b.substring(0, this.b.length() - 1)));
            }

            if (this.b.matches("[-+]?[0-9]*\\.?[0-9]+[f|F]")) {
                return new ef(Float.parseFloat(this.b.substring(0, this.b.length() - 1)));
            }

            if (this.b.matches("[-+]?[0-9]+[b|B]")) {
                return new dz(Byte.parseByte(this.b.substring(0, this.b.length() - 1)));
            }

            if (this.b.matches("[-+]?[0-9]+[l|L]")) {
                return new ej(Long.parseLong(this.b.substring(0, this.b.length() - 1)));
            }

            if (this.b.matches("[-+]?[0-9]+[s|S]")) {
                return new en(Short.parseShort(this.b.substring(0, this.b.length() - 1)));
            }

            if (this.b.matches("[-+]?[0-9]+")) {
                return new eh(Integer.parseInt(this.b.substring(0, this.b.length())));
            }

            if (this.b.matches("[-+]?[0-9]*\\.?[0-9]+")) {
                return new ed(Double.parseDouble(this.b.substring(0, this.b.length())));
            }

            if (this.b.equalsIgnoreCase("true") || this.b.equalsIgnoreCase("false")) {
                return new dz((byte)(Boolean.parseBoolean(this.b) ? 1 : 0));
            }

            if (this.b.startsWith("[") && this.b.endsWith("]")) {
                if (this.b.length() > 2) {
                    String var1 = this.b.substring(1, this.b.length() - 1);
                    String[] var2 = var1.split(",");

                    try {
                        if (var2.length <= 1) {
                            return new eg(new int[]{Integer.parseInt(var1.trim())});
                        }

                        int[] var3 = new int[var2.length];

                        for (int var4 = 0; var4 < var2.length; var4++) {
                            var3[var4] = Integer.parseInt(var2[var4].trim());
                        }

                        return new eg(var3);
                    } catch (NumberFormatException var5) {
                        return new eo(this.b);
                    }
                } else {
                    return new eg();
                }
            } else {
                if (this.b.startsWith("\"") && this.b.endsWith("\"") && this.b.length() > 2) {
                    this.b = this.b.substring(1, this.b.length() - 1);
                }

                this.b = this.b.replaceAll("\\\\\"", "\"");
                return new eo(this.b);
            }
        } catch (NumberFormatException var6) {
            this.b = this.b.replaceAll("\\\\\"", "\"");
            return new eo(this.b);
        }
    }
}

