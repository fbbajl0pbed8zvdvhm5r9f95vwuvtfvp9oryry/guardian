package net.minecraft.data;

import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;
import java.io.IOException;

public interface DataProvider {
    HashFunction SHA1 = Hashing.sha1();

    void run(HashCache hashCache) throws IOException;

    String getName();
}

