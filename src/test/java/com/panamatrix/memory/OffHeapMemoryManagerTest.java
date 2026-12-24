package com.panamatrix.memory;

import java.lang.foreign.MemorySegment;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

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
     @Test
        void shouldWriteAndReadLong() {

            try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

                MemorySegment segment = manager.allocate(1024);

                manager.writeLong(segment, 0, 9876543210L);

                long result = manager.readLong(segment, 0);

                assertEquals(9876543210L, result);
            }
        }
        @Test
        void shouldWriteAndReadFloat() {

            try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

             MemorySegment segment = manager.allocate(1024);

                manager.writeFloat(segment, 0, 98.75f);

                float result = manager.readFloat(segment, 0);

                assertEquals(98.75f, result, 0.0001f);
            }
        }
        @Test
        void shouldWriteAndReadDouble() {

            try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

            MemorySegment segment = manager.allocate(1024);

            manager.writeDouble(segment, 0, 12345.678912345);

            double result = manager.readDouble(segment, 0);

            assertEquals(12345.678912345, result, 0.0000001);
            }   
        }
        @Test
        void shouldRejectZeroMemoryAllocation() {

            try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

             assertThrows(
                 IllegalArgumentException.class,
                () -> manager.allocate(0)
                 );
            }
        }

        @Test
        void shouldRejectNegativeMemoryAllocation() {

            try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

                assertThrows(
                    IllegalArgumentException.class,
                    () -> manager.allocate(-100)
                );

            }
        }

        @Test
        void shouldRejectOutOfBoundsRead() {

            try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

                MemorySegment segment = manager.allocate(8);

                assertThrows(
                    IndexOutOfBoundsException.class,
                    () -> manager.readLong(segment, 4)
                );

            }
        }

        @Test
        void shouldRejectOutOfBoundsWrite() {

            try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

                MemorySegment segment = manager.allocate(8);

                assertThrows(
                    IndexOutOfBoundsException.class,
                    () -> manager.writeLong(segment, 4, 9876543210L)
                );

            }
        }

        @Test
        void shouldRejectAccessAfterClosingManager() {

            OffHeapMemoryManager manager = new OffHeapMemoryManager();

            MemorySegment segment = manager.allocate(1024);

            manager.close();

            assertThrows(
                IllegalStateException.class,
                () -> manager.readInt(segment, 0)
            );
}

@Test
void shouldTrackTotalAllocatedMemory() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        manager.allocate(1024);
        manager.allocate(2048);
        manager.allocate(4096);

        assertEquals(7168L, manager.getTotalAllocatedBytes());
    }
}


@Test
void shouldKeepTotalAllocatedBytesAfterClosing() {

    OffHeapMemoryManager manager = new OffHeapMemoryManager();

    manager.allocate(1024);
    manager.allocate(2048);

    manager.close();

    assertEquals(3072L, manager.getTotalAllocatedBytes());
}

@Test
void shouldConvertAllocatedBytesToMegabytes() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        manager.allocate(1048576);

        assertEquals(1.0, manager.getTotalAllocatedMegabytes(), 0.0001);
    }
}


@Test
void shouldConvertAllocatedBytesToGigabytes() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        manager.allocate(1073741824L);

        assertEquals(1.0, manager.getTotalAllocatedGigabytes(), 0.0001);
    }
}

@Test
void shouldPrintMemoryStatistics() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        manager.allocate(1024);

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        PrintStream originalOutput = System.out;

        try {
            System.setOut(new PrintStream(output));

            manager.printMemoryStats();

        } finally {
            System.setOut(originalOutput);
        }

        String result = output.toString();

        assertTrue(result.contains("Total Allocated Bytes: 1024"));
        assertTrue(result.contains("Total Allocated MB:"));
        assertTrue(result.contains("Total Allocated GB:"));
    }
}

}