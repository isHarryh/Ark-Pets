/** Copyright (c) 2022-2026, Harry Huang
 * At GPL-3.0 License
 */
package cn.harryh.arkpets;

import cn.harryh.arkpets.platform.HWndCtrl.NumberedTitleManager;
import cn.harryh.arkpets.utils.IOUtils;
import cn.harryh.arkpets.utils.Logger;
import cn.harryh.arkpets.utils.Version;
import com.sun.jna.Platform;
import javafx.util.Duration;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;


/** Constants definition class.
 */
public final class Const {
    // App version
    public static final Version appVersion              = new Version(3, 14, 0);
    public static final Version datasetLowestVersion    = new Version(2, 2, 0);

    // App name
    public static final String appName                          = "ArkPets";
    public static final String desktopTitle                     = appName + " Launcher " + appVersion;
    public static final NumberedTitleManager coreTitleManager   = new NumberedTitleManager(appName);

    // IO presets
    public static final int zipBufferSizeDefault      = 16 * 1024;
    public static final int httpBufferSizeDefault     = 16 * 1024;
    public static final int httpTimeoutDefault        = 20 * 1000;
    public static final long diskFreeSpaceRecommended = 1024 * 1024 * 1024L;

    // Graphics presets
    public static final int fpsDefault          = 30;
    public static final int coreWidthDefault    = 150;
    public static final int coreHeightDefault   = 150;
    public static final int canvasReserveLength = 20;
    public static final int canvasMaxSize       = 4320;
    public static final float skelBaseScale     = 0.3f;

    // Behavior presets
    public static final float changeDirectionXThreshold = 4f;
    public static final float droppedYThreshold         = 10f;

    // Duration presets
    public static final Duration durationFast   = new Duration(150);
    public static final Duration durationNormal = new Duration(300);
    public static final Duration durationLong   = new Duration(1500);

    // Encoding presets
    public static final String charsetDefault   = "UTF-8";

    // Paths of static files and internal files
    public static final String configExternal   = "ArkPetsConfig.json";
    public static final String configInternal   = "/ArkPetsConfigDefault.json";
    public static final String iconFilePng      = "/icons/icon.png";
    public static final String fontDirInternal  = "/fonts/";
    public static final String pass1VShader     = "shaders/PlainVertex.glsl";
    public static final String pass1FShader     = "shaders/PlainFragment.glsl";
    public static final String pass2VShader     = "shaders/ComplexVertex.glsl";
    public static final String pass2FShader     = "shaders/ComplexFragment.glsl";
    public static final String pass2FShaderLow  = "shaders/ComplexFragmentLow.glsl";

    // Changeable constants
    public static boolean isUpdateAvailable     = false;
    public static boolean isNewcomer            = false;
    public static boolean isDebugEnabled        = false;

    // Socket C/S constants
    public static final String serverHost           = "localhost";
    public static final int[] serverPorts           = {8686, 8866, 8989, 8899, 8800};
    public static final int reconnectDelayMillis    = 5 * 1000;

    // Platform constants
    public static boolean isWindows  = Platform.isWindows();
    public static boolean isMac      = Platform.isMac();
    public static boolean isLinux    = Platform.isLinux();
    public static boolean isIntel    = Platform.isIntel();
    public static boolean isARM      = Platform.isARM();

    // Misc constants
    public static final Pattern ipPortRegex     = Pattern.compile(
            "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?):\\d{1,5}$");
    public static final Pattern hexColorRegex   = Pattern.compile(
            "^#([0-9a-fA-F]{3}|[0-9a-fA-F]{4}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8})$");
    public static final List<Pattern> titleBlacklist = Arrays.stream(new String[]{
            "KeyShowView",       // Carnac
            "keyviz",            // Keyviz
            "KeyCastOW"          // KeyCastOW
    }).map(Pattern::compile).toList();

    // Plugin require version
    public static final int gnomePluginVersion    = 2;
    public static final int kdePluginVersion      = 2;
    public static final String gnomePluginName    = "arkpets-integration@harryh.cn";
    public static final String kdePluginName      = "ArkPetsIntegration";

    // 3rd-party distribution constants
    public static final String mirrorChyanAID           = "ArkPetsGui";
    public static final String mirrorChyanRID           = "ArkPetsApp";
    public static final String mirrorChyanModelRepoRID  = "ArkModelsRepo";


    /** Paths presets definition class.
     */
    public static class PathConfig {
        public static final String urlOfficialApi           = "https://arkpets.harryh.cn/api/client";
        public static final String urlOfficialDownloadPage  = "https://arkpets.harryh.cn/downloads?from=client";
        public static final String urlOfficialHelpPage      = "https://arkpets.harryh.cn/help?from=client";
        public static final String urlOfficialHomePage      = "https://arkpets.harryh.cn/?from=client";
        public static final String urlRepoPage              = "https://github.com/isHarryh/Ark-Pets";
        public static final String urlRepoReadmePage        = "https://github.com/isHarryh/Ark-Pets#readme";
        public static final String urlModelsRepoPage        = "https://github.com/isHarryh/Ark-Models";
        public static final String urlMirrorChyan           = "https://mirrorchyan.com/";
        public static final String urlWikiPrefix            = "https://prts.wiki/w/";
        public static final String tempDirPath              = "temp/";
        public static final String fileModelsZipName        = "ArkModels";
        public static final String fileModelsDataPath       = "models_data.json";
        public static final String tempModelsUnzipDirPath   = tempDirPath + "models_unzipped/";
    }


    /** Logging presets definition class.
     */
    public static class LogConfig {
        public static final int logCoreMaxKeep      = 32;
        public static final int logDesktopMaxKeep   = 8;

        public static final String logDir           = "logs/";
        public static final String logCorePath      = logDir + "core";
        public static final String logDesktopPath   = logDir + "desktop";
        public static final String logWalPattern    = "core.%d.wal";

        public static final String error    = "ERROR";
        public static final String warn     = "WARN";
        public static final String info     = "INFO";
        public static final String debug    = "DEBUG";
        public static final String errorArg = "--quiet";
        public static final String warnArg  = "--warn";
        public static final String infoArg  = "--info";
        public static final String debugArg = "--debug";
    }


    /** Fonts provider enum.
     */
    public enum FontsConfig {
        REGULAR("SourceHanSansCN-Regular.otf", 8331636),
        BOLD("SourceHanSansCN-Bold.otf", 8543504);

        private final String name;
        private final int fileSize;

        FontsConfig(String name, int fileSize) {
            this.name = name;
            this.fileSize = fileSize;
        }

        /** Loads the font into JavaFX.
         * <p>
         * Note: The font is loaded through an {@link InputStream} instead of a file URL on purpose.
         * {@code Font.loadFont(String, double)} keeps the URL-encoded characters (e.g. {@code %20})
         * of the given URL as-is, thus it silently fails when the temp directory path contains
         * characters that require encoding, such as the space in "Application Support" on macOS.
         */
        public void loadFontToJavafx() {
            if (isForceSystemFont())
                return;
            File fontFile = Objects.requireNonNull(extractFont());
            try (InputStream stream = new FileInputStream(fontFile)) {
                if (javafx.scene.text.Font.loadFont(stream, javafx.scene.text.Font.getDefault().getSize()) == null)
                    Logger.warn("System", "Failed to load font " + name + " into JavaFX");
            } catch (IOException e) {
                Logger.error("System", "Failed to load font " + name + " into JavaFX, details see below.", e);
            }
        }

        public void loadFontToSwing() {
            if (!isForceSystemFont()) {
                try {
                    File fontFile = Objects.requireNonNull(extractFont());
                    java.awt.Font font = java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, fontFile);
                    UIManager.put("Label.font", font.deriveFont(10f).deriveFont(Font.ITALIC));
                    UIManager.put("Menu.font", font.deriveFont(11f));
                    UIManager.put("MenuItem.font", font.deriveFont(11f));
                } catch (FontFormatException | IOException e) {
                    Logger.error("System", "Failed to load tray menu font, details see below.", e);
                }
            }
        }

        private boolean isForceSystemFont() {
            return Boolean.getBoolean("arkpets.useSystemFont") // Since 3.14
                    || Boolean.getBoolean("arkpets.usesystemfont"); // Since 3.10
        }

        private File extractFont() {
            try {
                File tempFont = new File(PathConfig.tempDirPath, name);
                if (tempFont.exists() && tempFont.length() == fileSize)
                    return tempFont;
                Logger.debug("System", "Extracting font " + name + " into " + tempFont.getAbsolutePath());
                InputStream stream = Objects.requireNonNull(FontsConfig.class.getResourceAsStream(fontDirInternal + name));
                IOUtils.FileUtil.writeStream(tempFont, stream, false);
                stream.close();
                return tempFont;
            } catch (IOException e) {
                Logger.error("System", "Failed to extract font " + name + ", details see below.", e);
            }
            return null;
        }
    }

}
