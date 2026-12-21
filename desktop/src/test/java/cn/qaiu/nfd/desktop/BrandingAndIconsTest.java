package cn.qaiu.nfd.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.qaiu.nfd.core.FileKind;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class BrandingAndIconsTest {

    @Test
    void windowIconsAreSquareTransparentPngsOfTheirNominalSize() throws Exception {
        for (int size : Branding.ICON_SIZES) {
            try (InputStream in = Branding.class.getResourceAsStream(Branding.resource(size))) {
                assertNotNull(in, "missing " + Branding.resource(size));
                BufferedImage image = ImageIO.read(in);
                assertEquals(size, image.getWidth());
                assertEquals(size, image.getHeight());
                assertTrue(image.getColorModel().hasAlpha());
                assertEquals(0, image.getRGB(0, 0) >>> 24, "corner must stay transparent");
            }
        }
    }

    @Test
    void sidebarLogoIsBundled() throws Exception {
        try (InputStream in = Branding.class.getResourceAsStream(Branding.MARK)) {
            assertNotNull(in);
            assertEquals(128, ImageIO.read(in).getWidth());
        }
    }

    @Test
    void everyFileKindHasAStyleWithItsOwnColour() {
        Set<String> colours = new HashSet<>();
        for (FileKind kind : FileKind.values()) {
            FileIcons.Style style = FileIcons.STYLES.get(kind);
            assertNotNull(style, kind.name());
            assertTrue(colours.add(style.color()), "colour reused by " + kind);
        }
    }
}
