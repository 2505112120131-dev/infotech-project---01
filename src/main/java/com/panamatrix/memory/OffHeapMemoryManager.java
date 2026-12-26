
package com.panamatrix.memory;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

public class OffHeapMemoryManager implements AutoCloseable {

    // Default memory alignment: 8 bytes.
    private static final long DEFAULT_ALIGNMENT = 8;

    // Default maximum cumulative allocation: 2 GiB.
    private static final long DEFAULT_MAX_ALLOCATION =
            2L * 1024 * 1024 * 1024;

    // Controls native memory lifetime.
    private final Arena arena;

    // Scope identifies memory belonging to this Arena.
    private final MemorySegment.Scope managerScope;

    // Maximum cumulative allocation allowed.
    private final long maxAllocationBytes;

    // Total bytes allocated so far.
    private long totalAllocatedBytes = 0;

    // Tracks whether the manager has been closed.
    private boolean closed = false;

    // --------------------------------------------------
    // CONSTRUCTORS
    // --------------------------------------------------

    public OffHeapMemoryManager() {
        this(DEFAULT_MAX_ALLOCATION);
    }

    public OffHeapMemoryManager(long maxAllocationBytes) {

        if (maxAllocationBytes <= 0) {
            throw new IllegalArgumentException(
                    "Maximum allocation must be greater than zero"
            );
        }

        this.maxAllocationBytes = maxAllocationBytes;
        this.arena = Arena.ofConfined();
        this.managerScope = arena.scope();
    }

    // --------------------------------------------------
    // MEMORY ALLOCATION
    // --------------------------------------------------

    public MemorySegment allocate(long sizeBytes) {
        return allocate(sizeBytes, DEFAULT_ALIGNMENT);
    }

    public MemorySegment allocate(long sizeBytes, long alignment) {

        ensureOpen();

        if (sizeBytes <= 0) {
            throw new IllegalArgumentException(
                    "Memory size must be greater than zero"
            );
        }

        if (alignment <= 0 ||
                (alignment & (alignment - 1)) != 0) {

            throw new IllegalArgumentException(
                    "Alignment must be a positive power of two"
            );
        }

        if (sizeBytes > maxAllocationBytes - totalAllocatedBytes) {
            throw new IllegalArgumentException(
                    "Maximum memory allocation limit exceeded"
            );
        }

        long updatedTotal = Math.addExact(
                totalAllocatedBytes,
                sizeBytes
        );

        MemorySegment segment = arena.allocate(sizeBytes, alignment);

        totalAllocatedBytes = updatedTotal;

        return segment;
    }

    // --------------------------------------------------
    // LIFECYCLE VALIDATION
    // --------------------------------------------------

    private void ensureOpen() {

        if (closed) {
            throw new IllegalStateException(
                    "Memory manager is already closed"
            );
        }
    }

    // Validate segment ownership and lifetime.
    // Derived slices of owned segments share the Arena scope.

    private void validateSegment(MemorySegment segment) {

        ensureOpen();

        if (segment == null) {
            throw new IllegalArgumentException(
                    "Memory segment cannot be null"
            );
        }

        if (segment.scope() != managerScope) {
            throw new IllegalArgumentException(
                    "Memory segment does not belong to this manager"
            );
        }
    }

    // --------------------------------------------------
    // BYTE OPERATIONS
    // --------------------------------------------------

    public void writeByte(
            MemorySegment segment,
            long offset,
            byte value) {

        validateSegment(segment);

        segment.set(ValueLayout.JAVA_BYTE, offset, value);
    }

    public byte readByte(
            MemorySegment segment,
            long offset) {

        validateSegment(segment);

        return segment.get(ValueLayout.JAVA_BYTE, offset);
    }

    // --------------------------------------------------
    // INTEGER OPERATIONS
    // --------------------------------------------------

    public void writeInt(
            MemorySegment segment,
            long offset,
            int value) {

        validateSegment(segment);

        segment.set(ValueLayout.JAVA_INT, offset, value);
    }

    public int readInt(
            MemorySegment segment,
            long offset) {

        validateSegment(segment);

        return segment.get(ValueLayout.JAVA_INT, offset);
    }

    // --------------------------------------------------
    // LONG OPERATIONS
    // --------------------------------------------------

    public void writeLong(
            MemorySegment segment,
            long offset,
            long value) {

        validateSegment(segment);

        segment.set(ValueLayout.JAVA_LONG, offset, value);
    }

    public long readLong(
            MemorySegment segment,
            long offset) {

        validateSegment(segment);

        return segment.get(ValueLayout.JAVA_LONG, offset);
    }

    // --------------------------------------------------
    // FLOAT OPERATIONS
    // --------------------------------------------------

    public void writeFloat(
            MemorySegment segment,
            long offset,
            float value) {

        validateSegment(segment);

        segment.set(ValueLayout.JAVA_FLOAT, offset, value);
    }

    public float readFloat(
            MemorySegment segment,
            long offset) {

        validateSegment(segment);

        return segment.get(ValueLayout.JAVA_FLOAT, offset);
    }

    // --------------------------------------------------
    // DOUBLE OPERATIONS
    // --------------------------------------------------

    public void writeDouble(
            MemorySegment segment,
            long offset,
            double value) {

        validateSegment(segment);

        segment.set(ValueLayout.JAVA_DOUBLE, offset, value);
    }

    public double readDouble(
            MemorySegment segment,
            long offset) {

        validateSegment(segment);

        return segment.get(ValueLayout.JAVA_DOUBLE, offset);
    }

    // --------------------------------------------------
    // DOUBLE ARRAY OPERATIONS
    // --------------------------------------------------

    public void writeDoubleArray(
            MemorySegment segment,
            long offset,
            double[] values) {

        validateSegment(segment);

        if (values == null) {
            throw new IllegalArgumentException(
                    "Array cannot be null"
            );
        }

        long byteCount = (long) values.length * Double.BYTES;

        // Validate the complete memory range before writing.
        segment.asSlice(offset, byteCount);

        for (int i = 0; i < values.length; i++) {

            long currentOffset =
                    offset + ((long) i * Double.BYTES);

            segment.set(
                    ValueLayout.JAVA_DOUBLE,
                    currentOffset,
                    values[i]
            );
        }
    }

    public double[] readDoubleArray(
            MemorySegment segment,
            long offset,
            int length) {

        validateSegment(segment);

        if (length < 0) {
            throw new IllegalArgumentException(
                    "Array length cannot be negative"
            );
        }

        long byteCount = (long) length * Double.BYTES;

        segment.asSlice(offset, byteCount);

        double[] values = new double[length];

        for (int i = 0; i < length; i++) {

            long currentOffset =
                    offset + ((long) i * Double.BYTES);

            values[i] = segment.get(
                    ValueLayout.JAVA_DOUBLE,
                    currentOffset
            );
        }

        return values;
    }

    // --------------------------------------------------
    // INTEGER ARRAY OPERATIONS
    // --------------------------------------------------

    public void writeIntArray(
            MemorySegment segment,
            long offset,
            int[] values) {

        validateSegment(segment);

        if (values == null) {
            throw new IllegalArgumentException(
                    "Array cannot be null"
            );
        }

        long byteCount = (long) values.length * Integer.BYTES;

        segment.asSlice(offset, byteCount);

        for (int i = 0; i < values.length; i++) {

            long currentOffset =
                    offset + ((long) i * Integer.BYTES);

            segment.set(
                    ValueLayout.JAVA_INT,
                    currentOffset,
                    values[i]
            );
        }
    }

    public int[] readIntArray(
            MemorySegment segment,
            long offset,
            int length) {

        validateSegment(segment);

        if (length < 0) {
            throw new IllegalArgumentException(
                    "Array length cannot be negative"
            );
        }

        long byteCount = (long) length * Integer.BYTES;

        segment.asSlice(offset, byteCount);

        int[] values = new int[length];

        for (int i = 0; i < length; i++) {

            long currentOffset =
                    offset + ((long) i * Integer.BYTES);

            values[i] = segment.get(
                    ValueLayout.JAVA_INT,
                    currentOffset
            );
        }

        return values;
    }

    // --------------------------------------------------
    // FLOAT ARRAY OPERATIONS
    // --------------------------------------------------

    public void writeFloatArray(
            MemorySegment segment,
            long offset,
            float[] values) {

        validateSegment(segment);

        if (values == null) {
            throw new IllegalArgumentException(
                    "Array cannot be null"
            );
        }

        long byteCount = (long) values.length * Float.BYTES;

        segment.asSlice(offset, byteCount);

        for (int i = 0; i < values.length; i++) {

            long currentOffset =
                    offset + ((long) i * Float.BYTES);

            segment.set(
                    ValueLayout.JAVA_FLOAT,
                    currentOffset,
                    values[i]
            );
        }
    }

    public float[] readFloatArray(
            MemorySegment segment,
            long offset,
            int length) {

        validateSegment(segment);

        if (length < 0) {
            throw new IllegalArgumentException(
                    "Array length cannot be negative"
            );
        }

        long byteCount = (long) length * Float.BYTES;

        segment.asSlice(offset, byteCount);

        float[] values = new float[length];

        for (int i = 0; i < length; i++) {

            long currentOffset =
                    offset + ((long) i * Float.BYTES);

            values[i] = segment.get(
                    ValueLayout.JAVA_FLOAT,
                    currentOffset
            );
        }

        return values;
    }

    // --------------------------------------------------
    // MEMORY COPY
    // --------------------------------------------------

    public void copyMemory(
            MemorySegment source,
            long sourceOffset,
            MemorySegment destination,
            long destinationOffset,
            long bytes) {

        validateSegment(source);
        validateSegment(destination);

        if (bytes < 0) {
            throw new IllegalArgumentException(
                    "Copy size cannot be negative"
            );
        }

        // Validate both ranges before copying.
        source.asSlice(sourceOffset, bytes);
        destination.asSlice(destinationOffset, bytes);

        MemorySegment.copy(
                source,
                sourceOffset,
                destination,
                destinationOffset,
                bytes
        );
    }

    // --------------------------------------------------
    // MEMORY FILL
    // --------------------------------------------------

    public void fillMemory(
            MemorySegment segment,
            byte value) {

        validateSegment(segment);

        segment.fill(value);
    }

    // --------------------------------------------------
    // MEMORY STATISTICS
    // --------------------------------------------------

    public long getTotalAllocatedBytes() {
        return totalAllocatedBytes;
    }

    public double getTotalAllocatedMegabytes() {

        return totalAllocatedBytes / (1024.0 * 1024.0);
    }

    public double getTotalAllocatedGigabytes() {

        return totalAllocatedBytes /
                (1024.0 * 1024.0 * 1024.0);
    }

    public long getMaxAllocationBytes() {
        return maxAllocationBytes;
    }

    public long getRemainingAllocationBytes() {

        return maxAllocationBytes - totalAllocatedBytes;
    }

    public boolean isAllocationLimitReached() {

        return totalAllocatedBytes >= maxAllocationBytes;
    }

    // --------------------------------------------------
    // MEMORY STATISTICS DISPLAY
    // --------------------------------------------------

    public void printMemoryStats() {

        System.out.println("========== Memory Statistics ==========");

        System.out.println(
                "Total Allocated Bytes: " +
                        getTotalAllocatedBytes()
        );

        System.out.println(
                "Total Allocated MiB: " +
                        getTotalAllocatedMegabytes()
        );

        System.out.println(
                "Total Allocated GiB: " +
                        getTotalAllocatedGigabytes()
        );

        System.out.println(
                "Maximum Allocation Bytes: " +
                        getMaxAllocationBytes()
        );

        System.out.println(
                "Remaining Allocation Bytes: " +
                        getRemainingAllocationBytes()
        );

        System.out.println("========================================");
    }

    // --------------------------------------------------
    // LIFECYCLE STATUS
    // --------------------------------------------------

    public boolean isClosed() {
        return closed;
    }

    public boolean isOpen() {
        return !closed;
    }

    // --------------------------------------------------
    // CLOSE AND RELEASE MEMORY
    // --------------------------------------------------

    @Override
    public void close() {

        if (!closed) {

            arena.close();

            closed = true;
        }
    }
}
