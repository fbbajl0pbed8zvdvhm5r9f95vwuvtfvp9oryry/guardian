package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GlDebug;

@Environment(EnvType.CLIENT)
class class_1008$class_6359 {
    private final int field_33673;
    private final int field_33674;
    private final int field_33675;
    private final int field_33676;
    private final String field_33677;
    private int field_33678 = 1;

    private class_1008$class_6359(int i, int j, int k, int l, String string) {
        this.field_33673 = k;
        this.field_33674 = i;
        this.field_33675 = j;
        this.field_33676 = l;
        this.field_33677 = string;
    }

    private boolean method_36480(int i, int j, int k, int l, String string) {
        return j == this.field_33675 && i == this.field_33674 && k == this.field_33673 && l == this.field_33676 && string.equals(this.field_33677);
    }

    @Override
    public String toString() {
        return "id="
            + this.field_33673
            + ", source="
            + GlDebug.getSource(this.field_33674)
            + ", type="
            + GlDebug.getType(this.field_33675)
            + ", severity="
            + GlDebug.getSeverity(this.field_33676)
            + ", message='"
            + this.field_33677
            + "'";
    }
}

