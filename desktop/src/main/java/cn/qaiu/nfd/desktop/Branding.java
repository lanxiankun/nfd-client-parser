package cn.qaiu.nfd.desktop;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** The cloud mark from docs/assets, rendered by desktop/scripts/generate-icons.py. */
final class Branding {

    static final int[] ICON_SIZES = {16, 20, 24, 32, 40, 48, 64, 128, 256};

    private static List<Image> windowIcons;

    private Branding() {
    }

    static String resource(int size) {
        return "/icons/nfd-client-" + size + ".png";
    }

    /** Every size, so each platform picks a crisp one for title bars, Alt+Tab and the taskbar. */
    static synchronized List<Image> windowIcons() {
        if (windowIcons == null) {
            List<Image> images = new ArrayList<>();
            for (int size : ICON_SIZES) {
                InputStream in = Branding.class.getResourceAsStream(resource(size));
                if (in != null) {
                    images.add(new Image(in));
                }
            }
            windowIcons = List.copyOf(images);
        }
        return windowIcons;
    }

    static void apply(Stage stage) {
        stage.getIcons().setAll(windowIcons());
    }

    static final String MARK = "/icons/nfd-client-mark-128.png";

    /** Edge-to-edge logo for the sidebar; 128 px keeps it sharp on 2x and 3x displays. */
    static ImageView logo(double size) {
        ImageView view = new ImageView(new Image(Branding.class.getResource(MARK).toExternalForm(), true));
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        view.getStyleClass().add("brand-logo");
        view.setAccessibleText("NFD 网盘直链");
        return view;
    }
}
