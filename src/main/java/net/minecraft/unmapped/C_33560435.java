package net.minecraft.unmapped;

import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;

public class C_33560435 extends SoundEvent {
    private int f_45850079;
    private Identifier f_25884306;

    public C_33560435(Identifier identifier, Identifier identifier2, int i) {
        super(identifier);
        this.f_25884306 = identifier2;
        this.f_45850079 = i;
    }

    public Identifier m_79742190() {
        return this.f_25884306;
    }

    public int m_33984840() {
        return this.f_45850079;
    }
}

