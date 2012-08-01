package org.bouncycastle.crypto;

public interface StreamCipher {
    byte returnByte(byte b);

    void processBytes(byte[] bs, int i, int j, byte[] cs, int k);
}

