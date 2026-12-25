import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Locale;
import java.util.Set;

final class StartupLauncher {
  private StartupLauncher() {
  }

  static Path getDesktopLauncherPath(Path applicationDirectory) throws IOException {
    String osName = System.getProperty("os.name").toLowerCase(Locale.ROOT);
    boolean windows = osName.contains("windows");
    if (!windows && !osName.contains("linux")
        && !osName.contains("mac") && !osName.contains("darwin"))
      throw new IOException("Dieses Betriebssystem wird für Desktop-Startdateien nicht unterstützt.");

    Path projectDirectory = applicationDirectory.toAbsolutePath().normalize().getParent();
    if (projectDirectory == null)
      throw new IOException("Das Programmverzeichnis konnte nicht bestimmt werden.");
    Path startScript = projectDirectory.resolve(windows ? "Miniplaner.bat" : "Miniplaner.sh");
    if (!Files.isRegularFile(startScript))
      throw new IOException("Die Startdatei wurde nicht gefunden: " + startScript);

    Path desktopDirectory = windows || osName.contains("mac") || osName.contains("darwin")
        ? Paths.get(System.getProperty("user.home"), "Desktop")
        : getLinuxDesktopDirectory();
    if (!Files.isDirectory(desktopDirectory))
      throw new IOException("Der Desktop-Ordner wurde nicht gefunden: " + desktopDirectory);
    return desktopDirectory.resolve(windows ? "Miniplaner.bat" : "Miniplaner.sh");
  }

  static boolean createOnDesktop(Path applicationDirectory) throws IOException {
    Path launcher = getDesktopLauncherPath(applicationDirectory);
    Path projectDirectory = applicationDirectory.toAbsolutePath().normalize().getParent();
    String osName = System.getProperty("os.name").toLowerCase(Locale.ROOT);
    boolean windows = osName.contains("windows");
    String script = windows
        ? createWindowsScript(projectDirectory)
        : createUnixScript(projectDirectory);
    Path temporaryLauncher = null;
    IOException creationFailure = null;
    try {
      temporaryLauncher = Files.createTempFile(launcher.getParent(), ".miniplaner-", ".tmp");
      Files.write(temporaryLauncher, script.getBytes(StandardCharsets.UTF_8));
      if (!windows)
        makeExecutable(temporaryLauncher);
      Files.move(temporaryLauncher, launcher);
    } catch (java.nio.file.FileAlreadyExistsException alreadyExists) {
      return false;
    } catch (IOException failure) {
      creationFailure = failure;
      throw failure;
    } finally {
      if (temporaryLauncher != null) {
        try {
          Files.deleteIfExists(temporaryLauncher);
        } catch (IOException cleanupFailure) {
          if (creationFailure != null)
            creationFailure.addSuppressed(cleanupFailure);
          else
            throw cleanupFailure;
        }
      }
    }
    return true;
  }

  private static void makeExecutable(Path launcher) throws IOException {
    try {
      Files.setPosixFilePermissions(launcher, executablePermissions());
    } catch (UnsupportedOperationException unsupported) {
      if (!launcher.toFile().setExecutable(true))
        throw new IOException("Die Startdatei konnte nicht ausführbar gemacht werden: " + launcher,
            unsupported);
    }
  }

  private static Set<PosixFilePermission> executablePermissions() {
    return java.util.EnumSet.of(
        PosixFilePermission.OWNER_READ,
        PosixFilePermission.OWNER_WRITE,
        PosixFilePermission.OWNER_EXECUTE,
        PosixFilePermission.GROUP_READ,
        PosixFilePermission.GROUP_EXECUTE,
        PosixFilePermission.OTHERS_READ,
        PosixFilePermission.OTHERS_EXECUTE);
  }

  private static Path getLinuxDesktopDirectory() throws IOException {
    Path home = Paths.get(System.getProperty("user.home"));
    Path userDirectories = home.resolve(".config/user-dirs.dirs");
    if (Files.isRegularFile(userDirectories)) {
      for (String line : Files.readAllLines(userDirectories, StandardCharsets.UTF_8)) {
        String prefix = "XDG_DESKTOP_DIR=";
        if (!line.startsWith(prefix))
          continue;
        String value = line.substring(prefix.length()).trim();
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\""))
          value = value.substring(1, value.length() - 1);
        value = value.replace("${HOME}", home.toString()).replace("$HOME", home.toString());
        if (value.contains("$"))
          throw new IOException("Der Desktop-Ordner in user-dirs.dirs ist ungültig.");
        Path configuredPath = Paths.get(value);
        return configuredPath.isAbsolute() ? configuredPath : home.resolve(configuredPath);
      }
    }
    Path desktop = home.resolve("Desktop");
    if (Files.isDirectory(desktop))
      return desktop;
    Path germanDesktop = home.resolve("Schreibtisch");
    return Files.isDirectory(germanDesktop) ? germanDesktop : desktop;
  }

  private static String createUnixScript(Path projectDirectory) {
    String root = shellQuote(projectDirectory.toString());
    return "#!/bin/sh\n"
        + "MINIPLANER_DIR=" + root + "\n"
        + "export MINIPLANER_DIR\n"
        + "exec \"$MINIPLANER_DIR/Miniplaner.sh\" \"$@\"\n";
  }

  private static String createWindowsScript(Path projectDirectory) {
    String root = projectDirectory.toString().replace("%", "%%");
    return "@echo off\r\n"
        + "set \"MINIPLANER_DIR=" + root + "\"\r\n"
        + "call \"%MINIPLANER_DIR%\\Miniplaner.bat\" %*\r\n"
        + "exit /b %errorlevel%\r\n";
  }

  private static String shellQuote(String value) {
    return "'" + value.replace("'", "'\\''") + "'";
  }
}
