package net.voidgroup.wad;

import net.voidgroup.wad.wad.lump.KnownLumps;
import net.voidgroup.wad.wad.lump.LumpRange;
import net.voidgroup.wad.wad.palette.Palette;
import net.voidgroup.wad.wad.WAD;
import net.voidgroup.wad.wad.sprite.Sprite;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Main {
    private final Path outputPath;
    private final WAD wad;

    public Main(Path outputPath,WAD wad) {
        this.outputPath = outputPath;
        this.wad = wad;
    }

    private static void exitWithUsage() {
        IO.println("doomdump [WAD] [OUTPUT]");
        System.exit(1);
    }
    static void main(String[] args) throws Exception {
        if(args.length < 1) {
            IO.println("Please provide the path to a valid WAD");
            exitWithUsage();
        }
        if(args.length < 2) {
            IO.println("Please provide an output directory");
            exitWithUsage();
        }
        final var path = Path.of(args[0]);
        try(final var wad = WAD.read(path)) {
            new Main(Path.of(args[1]), wad).dump();
        }
    }

    private void dump() throws Exception {
        Files.createDirectories(outputPath);
        final var palette = getPalette(wad);
        dumpPalette(palette);
        dumpSprites(wad, palette);
    }

    private static Palette getPalette(WAD wad) throws Exception {
        final var paletteLump = wad.findLump(KnownLumps.PALETTE);
        final var reader = wad.openLump(paletteLump);
        return Palette.read(reader);
    }

    private void dumpPalette(Palette palette) throws Exception {
        final var pixels = new int[Palette.COLOR_COUNT];
        for(int i = 0; i < 16; i++) {
            for(int ii = 0; ii < 16; ii++) {
                pixels[i * 16 + ii] = palette.get(ii * 16 + i);
            }
        }
        try(final var ppm = PPMWriter.open(outputPath.resolve("palette.ppm"), 16, 16)) {
            ppm.writePixels(pixels);
        }
    }

    private void dumpSprites(WAD wad, Palette palette) throws Exception {
        final var lumps = wad.findLumps(LumpRange.SPRITES);

        for (final var lump : lumps) {
            final var reader = wad.openLump(lump);
            final var sprite = Sprite.read(reader, palette);
            try(final var ppm = PPMWriter.open(outputPath.resolve(lump.name() + ".ppm"), sprite.getWidth(), sprite.getHeight())) {
                ppm.writePixels(sprite.getPixels());
            }
        }
    }
}
