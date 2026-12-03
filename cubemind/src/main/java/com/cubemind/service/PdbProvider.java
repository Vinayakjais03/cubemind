package com.cubemind.service;

import com.cubemind.solver.CornerPdb;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

/** Builds/loads the IDA* corner table once; warmed up in the background after startup. */
@Component
public class PdbProvider {
    private final Path path;
    private volatile CornerPdb pdb;

    public PdbProvider(@Value("${cubemind.pdb.path:data/corner-pdb.bin}") String path) {
        this.path = Path.of(path);
    }

    public synchronized CornerPdb get() {
        if (pdb == null) pdb = CornerPdb.loadOrBuild(path);
        return pdb;
    }

    public boolean isReady() {
        return pdb != null;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void warmUp() {
        Thread t = new Thread(this::get, "corner-pdb-warmup");
        t.setDaemon(true);
        t.start();
    }
}
