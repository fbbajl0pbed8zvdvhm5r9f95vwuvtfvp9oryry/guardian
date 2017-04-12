package net.minecraft.unmapped;

import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;

public class C_1176553 extends SoundEvent {
    private int f_2362299;
    private Identifier f_0634412;

    public C_1176553(Identifier identifier, Identifier identifier2, int i) {
        super(identifier);
        this.f_0634412 = identifier2;
        this.f_2362299 = i;
    }

    public Identifier m_5541368() {
        return this.f_0634412;
    }

    public int m_4775904() {
        return this.f_2362299;
    }
}

