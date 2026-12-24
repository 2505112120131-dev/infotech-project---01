package com.panamatrix.memory;

import java.lang.foreign.MemorySegment;

import java.lang.foreign.Arena;

public class OffHeapMemoryManager implements AutoCloseable {
    
    private final Arena arena;

    private long totalAllocatedBytes = 0;

    public OffHeapMemoryManager(){
        this.arena = Arena.ofConfined();
    }

public MemorySegment allocate(long sizebyte) {

    if (sizebyte <= 0) {
        throw new IllegalArgumentException("Memory Count Must Be Greater Then Zero");
    }

    MemorySegment segment = arena.allocate(sizebyte, 8);

    totalAllocatedBytes += sizebyte;

    return segment;
    }

        public long getTotalAllocatedBytes() {
            return totalAllocatedBytes;
        }

        public double getTotalAllocatedMegabytes() {
            return totalAllocatedBytes / (1024.0 * 1024.0);
        }
        
        public double getTotalAllocatedGigabytes() {
            return totalAllocatedBytes / (1024.0 * 1024.0 * 1024.0);
        }

    public void printMemoryStats() {

        System.out.println("========== Memory Statistics ==========");

        System.out.println("Total Allocated Bytes: " + getTotalAllocatedBytes());

        System.out.println("Total Allocated MB: " + getTotalAllocatedMegabytes());

        System.out.println("Total Allocated GB: " + getTotalAllocatedGigabytes());

        System.out.println("========================================");
    }

        public void writeInt(MemorySegment segment, long offset, int value) {
        segment.set(java.lang.foreign.ValueLayout.JAVA_INT, offset, value);
    }
        public int readInt(MemorySegment segment, long offset) {
        return segment.get(java.lang.foreign.ValueLayout.JAVA_INT, offset);
    }
        public void writeLong(MemorySegment segment, long offset, long value) {
        segment.set(java.lang.foreign.ValueLayout.JAVA_LONG, offset, value);
    }
        public long readLong(MemorySegment segment, long offset) {
            return segment.get(java.lang.foreign.ValueLayout.JAVA_LONG, offset);
    }
        public void writeFloat(MemorySegment segment, long offset, float value) {
        segment.set(java.lang.foreign.ValueLayout.JAVA_FLOAT, offset, value);
    }
    public float readFloat(MemorySegment segment, long offset) {
    return segment.get(java.lang.foreign.ValueLayout.JAVA_FLOAT, offset);
    }
    public void writeDouble(MemorySegment segment, long offset, double value) {
    segment.set(java.lang.foreign.ValueLayout.JAVA_DOUBLE, offset, value);
        }
        public double readDouble(MemorySegment segment, long offset) {
    return segment.get(java.lang.foreign.ValueLayout.JAVA_DOUBLE, offset);
        }

    @Override
    public void close(){
        arena.close();
    }
}
