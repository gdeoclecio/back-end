package com.ragassistant.application.port.outbound;

import com.ragassistant.domain.entity.Chunk;

@FunctionalInterface
public interface ChunkPostProcessor {

    void process(Chunk chunk);
}
