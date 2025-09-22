package org.example.thread;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CounterWithProduceAndConsumerTest {

    @Test
    void run() {
        new CounterWithProduceAndConsumer().run();
    }
}