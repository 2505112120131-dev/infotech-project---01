package com.panamatrix.memory;

import java.lang.foreign.MemorySegment;

import java.lang.foreign.Arena;

public class OffHeapMemoryManager implements AutoCloseable {
    
    private final Arena arena;

    public OffHeapMemoryManager(){
        this.arena = Arena.ofConfined();
    }

    public MemorySegment  allocate(long sizebyte){
        if (sizebyte <= 0){
            throw new IllegalArgumentException("Memory Count Must Be Greater Then Zero");
        }

        return arena.allocate(sizebyte,8);
    }
        public void writeInt(MemorySegment segment, long offset, int value) {
        segment.set(java.lang.foreign.ValueLayout.JAVA_INT, offset, value);
    }
        public int readInt(MemorySegment segment, long offset) {
        return segment.get(java.lang.foreign.ValueLayout.JAVA_INT, offset);
    }
    @Override
    public void close(){
        arena.close();
    }
}
