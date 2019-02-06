package net.minecraft.unmapped;

import java.util.Arrays;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@FunctionalInterface
@Environment(EnvType.CLIENT)
public interface C_82176092 {
    C_89347655 m_25969236(Collection<Identifier> collection);

    default C_89347655 m_49994395(Identifier... identifiers) {
        return this.m_25969236(Arrays.asList(identifiers));
    }
}

