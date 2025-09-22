package org.example.thread;

import org.junit.jupiter.api.Test;

public class EcommerceMultiThreadTest {

    @Test
    public void test() {
        EcommerceMultiThread ecommerceMultiThread = new EcommerceMultiThread();
        ecommerceMultiThread.run(new String[]{});
    }
}