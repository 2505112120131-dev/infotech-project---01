package com.panamatrix.memory;

import java.lang.foreign.MemorySegment;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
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
        assertTrue(result.contains("Total Allocated MiB:"));
        assertTrue(result.contains("Total Allocated GiB:"));
        assertTrue(result.contains("Maximum Allocation Bytes:"));
        assertTrue(result.contains("Remaining Allocation Bytes:"));
    }
}




@Test
void shouldWriteAndReadByte() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(8);

        manager.writeByte(segment, 0, (byte) 100);

        byte result = manager.readByte(segment, 0);

        assertEquals((byte) 100, result);
    }
}

@Test
void shouldWriteAndReadNegativeByte() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(8);

        manager.writeByte(segment, 0, (byte) -50);

        byte result = manager.readByte(segment, 0);

        assertEquals((byte) -50, result);
    }
}

@Test
void shouldRejectOutOfBoundsByteWrite() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(8);

        assertThrows(
            IndexOutOfBoundsException.class,
            () -> manager.writeByte(segment, 8, (byte) 10)
        );
    }
}


@Test
void shouldWriteAndReadDoubleArray() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(32);

        double[] original = {100.5, 102.3, 105.8, 108.2};

        manager.writeDoubleArray(segment, 0, original);

        double[] result = manager.readDoubleArray(segment, 0, 4);

        assertArrayEquals(original, result, 0.0001);
    }
}

@Test
void shouldRejectNegativeArrayLength() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(32);

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.readDoubleArray(segment, 0, -1)
        );
    }
}



@Test
void shouldWriteAndReadIntArray() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(20);

        int[] original = {10, 20, 30, 40, 50};

        manager.writeIntArray(segment, 0, original);

        int[] result = manager.readIntArray(segment, 0, 5);

        assertArrayEquals(original, result);
    }
}

@Test
void shouldWriteAndReadFloatArray() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(16);

        float[] original = {10.5f, 20.5f, 30.5f, 40.5f};

        manager.writeFloatArray(segment, 0, original);

        float[] result = manager.readFloatArray(segment, 0, 4);

        assertArrayEquals(original, result, 0.0001f);
    }
}

@Test
void shouldRejectNegativeIntArrayLength() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(16);

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.readIntArray(segment, 0, -1)
        );
    }
}

@Test
void shouldRejectNegativeFloatArrayLength() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(16);

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.readFloatArray(segment, 0, -1)
        );
    }
}


@Test
void shouldCopyMemoryBetweenSegments() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment source = manager.allocate(16);
        MemorySegment destination = manager.allocate(16);

        manager.writeInt(source, 0, 100);
        manager.writeInt(source, 4, 200);

        manager.copyMemory(source, 0, destination, 0, 8);

        assertEquals(100, manager.readInt(destination, 0));
        assertEquals(200, manager.readInt(destination, 4));
    }
}

@Test
void shouldFillMemoryWithZero() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(16);

        manager.writeInt(segment, 0, 12345);

        manager.fillMemory(segment, (byte) 0);

        assertEquals(0, manager.readInt(segment, 0));
    }
}

@Test
void shouldFillMemoryWithSpecificByte() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(8);

        manager.fillMemory(segment, (byte) 1);

        assertEquals((byte) 1, manager.readByte(segment, 0));
        assertEquals((byte) 1, manager.readByte(segment, 7));
    }
}

@Test
void shouldRejectNegativeMemoryCopySize() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment source = manager.allocate(8);
        MemorySegment destination = manager.allocate(8);

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.copyMemory(
                source, 0, destination, 0, -1
            )
        );
    }
}


@Test
void shouldRejectAllocationBeyondMaximumLimit() {

    try (OffHeapMemoryManager manager =
            new OffHeapMemoryManager(1024)) {

        manager.allocate(800);

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.allocate(300)
        );
    }
}

@Test
void shouldAllowAllocationWithinMaximumLimit() {

    try (OffHeapMemoryManager manager =
            new OffHeapMemoryManager(1024)) {

        MemorySegment segment = manager.allocate(512);

        assertEquals(512L, segment.byteSize());
        assertEquals(512L, manager.getTotalAllocatedBytes());
    }
}

@Test
void shouldRejectZeroMaximumAllocationLimit() {

    assertThrows(
        IllegalArgumentException.class,
        () -> new OffHeapMemoryManager(0)
    );
}

@Test
void shouldRejectNegativeMaximumAllocationLimit() {

    assertThrows(
        IllegalArgumentException.class,
        () -> new OffHeapMemoryManager(-100)
    );
}


@Test
void shouldReportManagerAsOpenInitially() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        assertTrue(manager.isOpen());
        assertFalse(manager.isClosed());
    }
}

@Test
void shouldReportManagerAsClosedAfterClosing() {

    OffHeapMemoryManager manager = new OffHeapMemoryManager();

    manager.close();

    assertTrue(manager.isClosed());
    assertFalse(manager.isOpen());
}

@Test
void shouldRejectAllocationAfterClosing() {

    OffHeapMemoryManager manager = new OffHeapMemoryManager();

    manager.close();

    assertThrows(
        IllegalStateException.class,
        () -> manager.allocate(1024)
    );
}

@Test
void shouldAllowMultipleCloseCalls() {

    OffHeapMemoryManager manager = new OffHeapMemoryManager();

    manager.close();

    assertDoesNotThrow(manager::close);
}


@Test
void shouldReturnMaximumAllocationLimit() {

    try (OffHeapMemoryManager manager =
            new OffHeapMemoryManager(1024)) {

        assertEquals(1024L, manager.getMaxAllocationBytes());
    }
}

@Test
void shouldReturnRemainingAllocationCapacity() {

    try (OffHeapMemoryManager manager =
            new OffHeapMemoryManager(1024)) {

        manager.allocate(400);

        assertEquals(624L, manager.getRemainingAllocationBytes());
    }
}

@Test
void shouldReturnZeroRemainingCapacityAtLimit() {

    try (OffHeapMemoryManager manager =
            new OffHeapMemoryManager(1024)) {

        manager.allocate(1024);

        assertEquals(0L, manager.getRemainingAllocationBytes());
    }
}

@Test
void shouldDetectAllocationLimitReached() {

    try (OffHeapMemoryManager manager =
            new OffHeapMemoryManager(1024)) {

        assertFalse(manager.isAllocationLimitReached());

        manager.allocate(1024);

        assertTrue(manager.isAllocationLimitReached());
    }
}



@Test
void shouldAllocateMemoryWith32ByteAlignment() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(128, 32);

        assertEquals(128L, segment.byteSize());

        assertEquals(
            0L,
            segment.address() % 32,
            "Memory address should be divisible by 32"
        );
    }
}

@Test
void shouldRejectInvalidAlignment() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.allocate(128, 3)
        );
    }
}

@Test
void shouldRejectZeroAlignment() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.allocate(128, 0)
        );
    }
}

@Test
void shouldRejectNegativeAlignment() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.allocate(128, -8)
        );
    }
}


@Test
void shouldRejectNullMemorySegment() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.readInt(null, 0)
        );
    }
}

@Test
void shouldRejectSegmentFromAnotherManager() {

    try (
        OffHeapMemoryManager manager1 = new OffHeapMemoryManager();
        OffHeapMemoryManager manager2 = new OffHeapMemoryManager()
    ) {

        MemorySegment segment = manager1.allocate(16);

        assertThrows(
            IllegalArgumentException.class,
            () -> manager2.readInt(segment, 0)
        );
    }
}


@Test
void shouldSupportMemorySlices() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(32);

        MemorySegment slice = segment.asSlice(8, 16);

        manager.writeInt(slice, 0, 500);

        assertEquals(500, manager.readInt(slice, 0));
    }
}

@Test
void shouldRejectNullByteSegment() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.readByte(null, 0)
        );
    }
}

@Test
void shouldRejectNullDoubleArray() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(32);

        assertThrows(
            IllegalArgumentException.class,
            () -> manager.writeDoubleArray(segment, 0, null)
        );
    }
}

@Test
void shouldRejectBulkWriteOutsideMemoryBounds() {

    try (OffHeapMemoryManager manager = new OffHeapMemoryManager()) {

        MemorySegment segment = manager.allocate(16);

        double[] values = {10.5, 20.5, 30.5};

        assertThrows(
            IndexOutOfBoundsException.class,
            () -> manager.writeDoubleArray(segment, 0, values)
        );
    }
}


}