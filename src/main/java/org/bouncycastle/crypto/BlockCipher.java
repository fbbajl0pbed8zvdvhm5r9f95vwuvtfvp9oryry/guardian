package org.bouncycastle.crypto;

public interface BlockCipher {
    void init(boolean bl, CipherParameters cipherParameters);

    String getAlgorithmName();

    int getBlockSize();

    int processBlock(byte[] bs, int i, byte[] cs, int j);

    void reset();
}

