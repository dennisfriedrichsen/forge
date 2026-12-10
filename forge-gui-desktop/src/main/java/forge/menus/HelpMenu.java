package forge.menus;

import java.awt.Desktop;
import java.awt.Image;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.image.BaseMultiResolutionImage;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import forge.GuiDesktop;
import forge.error.ExceptionHandler;
import forge.localinstance.properties.ForgeConstants;
import forge.screens.home.welcome.WelcomeWizardDialog;
import forge.toolbox.FOptionPane;
import forge.toolbox.FSkin;
import forge.toolbox.FSkin.SkinImage;
import forge.util.BuildInfo;
import forge.util.FileUtil;
import forge.util.Localizer;
import forge.util.LogExporter;
import forge.view.KeyboardShortcutsDialog;

import static forge.localinstance.properties.ForgeConstants.GITHUB_FORGE_URL;

public final class HelpMenu {
    private HelpMenu() { }

    public static JMenu getMenu() {
        final Localizer localizer = Localizer.getInstance();
        JMenu menu = new JMenu(localizer.getMessage("lblHelp"));
        menu.setMnemonic(KeyEvent.VK_H);
        menu.add(getMenu_GettingStarted());
        menu.add(getMenuItem_KeyboardShortcuts());
        menu.add(getMenuItem_ReplayWelcomeWizard());
        menu.addSeparator();
        menu.add(getMenuItem_OpenLogFile());
        menu.add(getMenuItem_OpenLogFileDirectory());
        menu.add(getMenuItem_ExportLogs());
        menu.addSeparator();
        menu.add(getMenuItem_ReleaseNotes());
        menu.add(getMenuItem_License());
        menu.addSeparator();
        menu.add(getMenuItem_About());
        return menu;
    }

    private static JMenuItem getMenuItem_About() {
        final Localizer localizer = Localizer.getInstance();
        JMenuItem menuItem = new JMenuItem(localizer.getMessage("lblAboutForge")+ "...");
        menuItem.addActionListener(getAboutForgeAction());
        return menuItem;
    }

    private static ActionListener getAboutForgeAction() {
        return e -> showAboutDialog();
    }

    public static void showAboutDialog() {
        final Localizer localizer = Localizer.getInstance();
        FOptionPane.showMessageDialog(
                "Version : " + BuildInfo.getVersionString(),
                localizer.getMessage("lblAboutForge"),
                getAppIcon());
    }

    private static SkinImage appIcon;

    /**
     * The app icon (same art as the macOS Forge.icns), from res/icons. The @2x file is offered as a
     * high-resolution variant so it stays sharp on Retina/HiDPI screens. Null if the files are missing,
     * in which case the About dialog just shows no icon.
     */
    private static SkinImage getAppIcon() {
        if (appIcon == null) {
            final List<Image> variants = new ArrayList<>();
            for (final String name : new String[] { "forge-app-icon.png", "forge-app-icon@2x.png" }) {
                final File file = new File(ForgeConstants.RES_DIR + "icons" + File.separator + name);
                try {
                    final BufferedImage image = file.isFile() ? ImageIO.read(file) : null;
                    if (image != null) {
                        variants.add(image);
                    }
                } catch (final IOException e) {
                    // fall through: use whatever variants loaded
                }
            }
            if (variants.isEmpty()) {
                return null;
            }
            appIcon = FSkin.getImage(new BaseMultiResolutionImage(variants.toArray(new Image[0])));
        }
        return appIcon;
    }

    /**
     * Makes the system's "About Forge" item (the app menu on macOS) open Forge's own About dialog,
     * which shows the full version; the system one only knows the bundle's numeric version.
     */
    public static void installSystemAboutHandler() {
        if (!Desktop.isDesktopSupported()) {
            return;
        }
        final Desktop desktop = Desktop.getDesktop();
        if (desktop.isSupported(Desktop.Action.APP_ABOUT)) {
            desktop.setAboutHandler(e -> SwingUtilities.invokeLater(HelpMenu::showAboutDialog));
        }
    }

    private static JMenu getMenu_GettingStarted() {
        final Localizer localizer = Localizer.getInstance();
        JMenu mnu = new JMenu(localizer.getMessage("lblGettingStarted"));
        mnu.add(getMenuItem_HowToPlayFile());
        mnu.addSeparator();
        mnu.add(getMenuItem_UrlLink("Forge Wiki", GITHUB_FORGE_URL + "wiki", KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0)));
        return mnu;
    }

    private static JMenuItem getMenuItem_KeyboardShortcuts() {
        final Localizer localizer = Localizer.getInstance();
        JMenuItem menuItem = new JMenuItem(localizer.getMessage("lblKeyboardShortcuts"));
        menuItem.addActionListener(e -> new KeyboardShortcutsDialog().setVisible(true));
        return menuItem;
    }

    private static JMenuItem getMenuItem_ReplayWelcomeWizard() {
        final Localizer localizer = Localizer.getInstance();
        JMenuItem menuItem = new JMenuItem(localizer.getMessage("btnReplayWelcomeWizard"));
        menuItem.addActionListener(e -> WelcomeWizardDialog.replay());
        return menuItem;
    }

    private static JMenuItem getMenuItem_HowToPlayFile() {
        final Localizer localizer = Localizer.getInstance();
        JMenuItem menuItem = new JMenuItem(localizer.getMessage("lblHowtoPlay"));
        menuItem.addActionListener(getOpenFileAction(getFile(ForgeConstants.HOWTO_FILE)));
        return menuItem;
    }

    private static JMenuItem getMenuItem_OpenLogFile() {
        final Localizer localizer = Localizer.getInstance();
        JMenuItem menuItem = new JMenuItem(localizer.getMessage("lblOpenLogFile"));
        menuItem.addActionListener(getOpenFileAction(ExceptionHandler.getActiveLogFile()));
        return menuItem;
    }

    private static JMenuItem getMenuItem_OpenLogFileDirectory() {
        final Localizer localizer = Localizer.getInstance();
        JMenuItem menuItem = new JMenuItem(localizer.getMessage("lblOpenLogFileDirectory"));
        menuItem.addActionListener(getOpenFileAction(new File(ForgeConstants.LOG_FILE).getParentFile()));
        return menuItem;
    }

    private static JMenuItem getMenuItem_ExportLogs() {
        final Localizer localizer = Localizer.getInstance();
        JMenuItem menuItem = new JMenuItem(localizer.getMessage("lblExportLogs"));
        menuItem.addActionListener(e -> exportLogs());
        return menuItem;
    }

    private static void exportLogs() {
        final Localizer localizer = Localizer.getInstance();
        File downloads = new File(System.getProperty("user.home"), "Downloads");
        if (!downloads.isDirectory()) {
            downloads = new File(System.getProperty("user.home"));
        }
        try {
            File zipFile = LogExporter.exportLogs(downloads);
            if (zipFile == null) {
                FOptionPane.showMessageDialog(localizer.getMessage("lblNoLogFilesFound"), localizer.getMessage("lblExportLogs"));
                return;
            }
            FOptionPane.showMessageDialog(localizer.getMessage("lblSuccess") + "\n" + zipFile.getAbsolutePath(), localizer.getMessage("lblExportLogs"));
        } catch (IOException ex) {
            FOptionPane.showMessageDialog(ex.toString(), localizer.getMessage("lblError"));
        }
    }

    private static JMenuItem getMenuItem_License() {
        final Localizer localizer = Localizer.getInstance();
        JMenuItem menuItem = new JMenuItem(localizer.getMessage("lblForgeLicense"));
        menuItem.addActionListener(getOpenFileAction(getFile(ForgeConstants.LICENSE_FILE)));
        return menuItem;
    }

    private static JMenuItem getMenuItem_ReleaseNotes() {
        final Localizer localizer = Localizer.getInstance();
        JMenuItem menuItem = new JMenuItem(localizer.getMessage("lblReleaseNotes"));
        menuItem.addActionListener(getOpenFileAction(getFile(ForgeConstants.CHANGES_FILE)));
        return menuItem;
    }

    private static ActionListener getOpenFileAction(final File file) {
        return e -> {
            try {
                openFile(file);
            } catch (IOException e1) {
                // Auto-generated catch block ignores the exception, but sends it to System.err and probably forge.log.
                e1.printStackTrace();
            }
        };
    }

    protected static File getFile(String filename) {
        // !! Linux is case-sensitive so file name and extension need to match exactly !!
        File file = null;
        String filePath = GuiDesktop.resolveInstallPath(filename);
        if (FileUtil.doesFileExist(filePath)) {
            file = new File(filePath);
        }
        return file;
    }

    protected static File getAbsoluteFile(String filename) {
        File file = null;
        if (FileUtil.doesFileExist(filename)) {
            file = new File(filename);
        }
        return file;
    }

    /**
     * @see http://stackoverflow.com/questions/6273221/open-a-text-file-in-the-default-text-editor-via-java
     */
    private static void openFile(File file) throws IOException {
        if (file == null)
            return;
        if (System.getProperty("os.name").toLowerCase().contains("windows")) {
            String cmd = "rundll32 url.dll,FileProtocolHandler " + file.getCanonicalPath();
            Runtime.getRuntime().exec(cmd);
        }
        else {
            Desktop.getDesktop().open(file);
        }
    }

    private static JMenuItem getMenuItem_UrlLink(String caption, String url) {
        JMenuItem menuItem = new JMenuItem(caption);
        menuItem.addActionListener(getLaunchUrlAction(url));
        return menuItem;
    }

    private static JMenuItem getMenuItem_UrlLink(String caption, String url, KeyStroke accelerator) {
        JMenuItem menuItem = getMenuItem_UrlLink(caption, url);
        menuItem.setAccelerator(accelerator);
        return menuItem;
    }

    private static ActionListener getLaunchUrlAction(final String url) {
        return e -> MenuUtil.openUrlInBrowser(url);
    }

}
