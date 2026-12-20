package com.panamatrix.memory;

import java.lang.foreign.MemorySegment;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OffHeapMemoryManagerTest {

    @Test
    void shouldWriteAndReadInteger() {

        try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

            MemorySegment segment = manager.allocate(1024);

            manager.writeInt(segment, 0, 100);

            int result = manager.readInt(segment, 0);

            assertEquals(100, result);
        }
    }
}