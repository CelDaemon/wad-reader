package net.voidgroup.wad.wad;

import net.voidgroup.wad.wad.lump.Lump;
import net.voidgroup.wad.wad.lump.LumpChannel;
import net.voidgroup.wad.wad.lump.LumpRange;

import java.nio.channels.SeekableByteChannel;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class WAD implements AutoCloseable {
    private final Header.Type type;
    private final List<Lump> lumps;
    private final SeekableByteChannel channel;
    public WAD(Header.Type type, List<Lump> lumps, SeekableByteChannel channel) {
        this.type = type;
        this.lumps = lumps;
        this.channel = channel;
    }
    public static WAD read(Path path) {
        return WADReader.read(path);
    }

    public List<Lump> findLumps(LumpRange range) {
        final var foundLumps = new ArrayList<Lump>();
        final var state = range.newState();
        for (final var lump : lumps) {
            if(state.match(lump)) {
                continue;
            }

            if(state.isActive())
                foundLumps.add(lump);
        }

        return List.copyOf(foundLumps);
    }

    public List<Lump> findLumps(String name) {
        final var foundLumps = new ArrayList<Lump>();
        for (final var lump : lumps) {
            if(lump.name().equals(name))
                foundLumps.add(lump);
        }

        return List.copyOf(foundLumps);
    }

    public Lump findLump(String name) {
        final var foundLumps = findLumps(name);

        if(foundLumps.isEmpty())
            throw new WADException("No lump with name " + name + " was found.");

        if(foundLumps.size() > 1)
            throw new WADException("Lookup was ambiguous, multiple lumps with name " + name + " were found.");

        return foundLumps.getFirst();
    }

    public SeekableByteChannel openLump(Lump lump) {
        return new LumpChannel(lump.dataOffset(), lump.size(), channel);
    }

    public Header.Type getType() {
        return type;
    }

    @Override
    public void close() throws Exception {
        channel.close();
    }
}
