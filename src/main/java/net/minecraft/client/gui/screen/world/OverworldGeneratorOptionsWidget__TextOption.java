package net.minecraft.client.gui.screen.world;

import com.google.common.base.Objects;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class OverworldGeneratorOptionsWidget__TextOption extends OverworldGeneratorOptionsWidget__GeneratorOption {
    private final Predicate validator;

    public OverworldGeneratorOptionsWidget__TextOption(int var1, String var2, boolean var3, Predicate var4) {
        super(var1, var2, var3);
        this.validator = (Predicate)Objects.firstNonNull(var4, Predicates.alwaysTrue());
    }

    public Predicate getValidator() {
        return this.validator;
    }
}

