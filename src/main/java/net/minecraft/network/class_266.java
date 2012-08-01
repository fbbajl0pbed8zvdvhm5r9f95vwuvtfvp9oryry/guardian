package net.minecraft.network;

import java.security.PrivilegedAction;

class class_266 implements PrivilegedAction {
    class_266(EncryptionCert var1) {
        this.field_826 = var1;
    }

    @Override
    public Object run() {
        EncryptionCert.method_677(this.field_826);
        return null;
    }
}

