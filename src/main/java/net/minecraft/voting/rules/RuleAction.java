package net.minecraft.voting.rules;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum RuleAction implements StringRepresentable {
    APPROVE("approve"),
    REPEAL("repeal");

    public static final Codec<RuleAction> CODEC = StringRepresentable.fromEnum(RuleAction::values);
    private final String id;

    RuleAction(String string) {
        this.id = string;
    }

    @Override
    public String getSerializedName() {
        return this.id;
    }
}

