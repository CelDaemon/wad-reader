package net.voidgroup.wad;

import net.voidgroup.wad.wad.lump.KnownLumps;
import net.voidgroup.wad.wad.lump.LumpRange;
import net.voidgroup.wad.wad.palette.Palette;
import net.voidgroup.wad.wad.WAD;
import net.voidgroup.wad.wad.picture.Picture;

import java.nio.file.Path;

public final class Main {
    static void main(String[] args) {
        if(args.length < 1) {
            IO.println("Please provide a path");
            System.exit(1);
        }
        final var path = Path.of(args[0]);
        try(final var wad = WAD.read(path)) {
            dumpPalette(wad);
            dumpSprites(wad);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void dumpPalette(WAD wad) throws Exception {
        final var paletteLump = wad.findLump(KnownLumps.PALETTE);
        final var reader = wad.readLump(paletteLump);
        final var palette = Palette.read(reader);
        IO.println("Palette: " + palette);
        final var pixels = new int[palette.colors().size()];
        for(int i = 0; i < 16; i++) {
            for(int ii = 0; ii < 16; ii++) {
                pixels[i * 16 + ii] = palette.colors().getPrimitive(ii * 16 + i);
            }
        }
        try(final var ppm = PPMWriter.open(Path.of("DOOM_palette.ppm"), 16, 16)) {
            ppm.writePixels(pixels);
        }
    }

    private static void dumpSprites(WAD wad) throws Exception {
        final var lumps = wad.findLumps(LumpRange.SPRITES);
        final var firstLump = lumps.getFirst();
        final var reader = wad.readLump(firstLump);
        Picture.read(reader);
    }
}
