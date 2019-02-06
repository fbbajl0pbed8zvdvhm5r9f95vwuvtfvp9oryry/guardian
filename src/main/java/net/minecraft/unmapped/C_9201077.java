package net.minecraft.unmapped;

import java.util.Arrays;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@FunctionalInterface
@Environment(EnvType.CLIENT)
public interface C_9201077 {
    C_9875924 register(Collection<Identifier> collection);

    default C_9875924 m_6444482(Identifier... identifiers) {
        return this.register(Arrays.asList(identifiers));
    }
}

