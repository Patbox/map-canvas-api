package eu.pb4.mapcanvas.testmod.advancedgui;

import eu.pb4.mapcanvas.api.core.CanvasColor;
import eu.pb4.mapcanvas.api.core.DrawableCanvas;
import eu.pb4.mapcanvas.api.core.PlayerCanvas;
import eu.pb4.mapcanvas.api.font.DefaultFonts;
import eu.pb4.mapcanvas.api.utils.ViewUtils;
import eu.pb4.mapcanvas.api.utils.VirtualDisplay;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;


public class SurfaceRenderer implements ActiveRenderer {
    private final SimplexNoise noise;

    public SurfaceRenderer() {
        this.noise = new SimplexNoise(new XoroshiroRandomSource(1));
    }
    
    @Override
    public void setup(PlayerCanvas canvas) { }

    @Override
    public void render(PlayerCanvas outputCanvas, DrawableCanvas canvas, long time, int displayFps, int frame) {
        final var sin = Math.sin(time / 1000d) * 2;
        final var colorSize = (61 * 4 - 4);
        final var width = canvas.getWidth() / 2;
        final var height = canvas.getHeight() / 2;

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                var color = CanvasColor.values()[(int) ((
                                        (
                                                (this.noise.get((x / 80d + sin * 2) + Math.sin(y / 40d), y / 80d + (time / 1000d) % 3600 + Math.sin(x / 40d) * 2, (time / 600d) % 3600)
                                        ) * 8 + (float) time / 400) % colorSize) + 4)];


                canvas.set(x * 2, y * 2, color);
                canvas.set(x * 2, y * 2 + 1, color);
                canvas.set(x * 2 + 1, y * 2 + 1, color);
                canvas.set(x * 2 + 1, y * 2, color);
            }
        }

        var text = """
                Is this a boss battle?
                Idk
                """;


        var textView = ViewUtils.transform(canvas, new ViewUtils.Transformer() {
            @Override
            public Point transform(int x, int y) {
                return new ViewUtils.Transformer.Point((int) Math.floor(x + Math.sin(y / 10d + time / 500d) * 2), (int) Math.floor(y + Math.sin(x / 10d + time / 500d) * 2));
            }
        });

        var font = DefaultFonts.REGISTRY.getFontOrElse(Identifier.fromNamespaceAndPath("roboto", "bold/aa"), DefaultFonts.UNSANDED);

        font.drawText(textView, text, 17, 17, 32, CanvasColor.GRAY_HIGH);
        font.drawText(textView, text, 16, 16, 32, CanvasColor.WHITE_HIGH);
    }

    @Override
    public void onClick(ServerPlayer player, VirtualDisplay.ClickType type, int x, int y) {

    }
}
