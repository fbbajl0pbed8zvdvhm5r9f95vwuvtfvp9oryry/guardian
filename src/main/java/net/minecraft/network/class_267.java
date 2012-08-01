package net.minecraft.network;

import java.security.Permission;

class class_267 implements class_262 {
    private static Permission field_827 = new class_263(EncryptionCert.field_818, "threadLocalEcImplicitlyCa");
    private static Permission field_828 = new class_263(EncryptionCert.field_818, "ecImplicitlyCa");
    private static Permission field_829 = new class_263(EncryptionCert.field_818, "threadLocalDhDefaultParams");
    private static Permission field_830 = new class_263(EncryptionCert.field_818, "DhDefaultParams");
    private ThreadLocal field_831 = new ThreadLocal();
    private ThreadLocal field_832 = new ThreadLocal();
}

