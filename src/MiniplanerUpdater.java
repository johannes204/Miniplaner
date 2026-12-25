import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

final class MiniplanerUpdater {
  private static final String ZIPBALL_URL =
      "https://api.github.com/repos/johannes204/Miniplaner/zipball/";
  private static final Pattern RELEASE_TAG_PATTERN =
      Pattern.compile("[vV]?\\d+(?:\\.\\d+){1,2}");
  private static final long MAX_SOURCE_SIZE = 20 * 1024 * 1024;

  private MiniplanerUpdater() {
  }

  static void install(String tag, Path projectRoot) throws IOException {
    if (!RELEASE_TAG_PATTERN.matcher(tag).matches())
      throw new IOException("Ungültiger Versions-Tag: " + tag);

    Path sourceDirectory = projectRoot.resolve("src");
    if (!Files.isDirectory(sourceDirectory))
      throw new IOException("Das Quellverzeichnis wurde nicht gefunden: " + sourceDirectory);

    Path updateDirectory = Files.createTempDirectory(projectRoot, ".miniplaner-update-");
    Path stagedSource = updateDirectory.resolve("src");
    Path backupSource = updateDirectory.resolve("src-backup");
    boolean preserveBackup = false;
    IOException updateFailure = null;
    try {
      Files.createDirectory(stagedSource);
      downloadAndExtractSources(tag, stagedSource);
      moveDirectory(sourceDirectory, backupSource);
      try {
        moveDirectory(stagedSource, sourceDirectory);
      } catch (IOException installFailure) {
        try {
          moveDirectory(backupSource, sourceDirectory);
        } catch (IOException rollbackFailure) {
          preserveBackup = true;
          IOException backupPreserved = new IOException(
              "Die vorherigen Quellen wurden unter " + backupSource
                  + " gesichert, konnten aber nicht zurückgesetzt werden.",
              installFailure);
          backupPreserved.addSuppressed(rollbackFailure);
          throw backupPreserved;
        }
        throw installFailure;
      }
    } catch (IOException fehler) {
      updateFailure = fehler;
      throw fehler;
    } finally {
      if (!preserveBackup) {
        try {
          deleteTree(updateDirectory);
        } catch (IOException cleanupFailure) {
          if (updateFailure != null)
            updateFailure.addSuppressed(cleanupFailure);
          else
            throw cleanupFailure;
        }
      }
    }
  }

  private static void downloadAndExtractSources(String tag, Path stagedSource)
      throws IOException {
    HttpURLConnection connection =
        (HttpURLConnection) new URL(ZIPBALL_URL + tag).openConnection();
    connection.setConnectTimeout(10000);
    connection.setReadTimeout(20000);
    connection.setRequestProperty("Accept", "application/vnd.github+json");
    connection.setRequestProperty("User-Agent", "Miniplaner-Updater");

    try {
      int status = connection.getResponseCode();
      if (status != HttpURLConnection.HTTP_OK)
        throw new IOException("GitHub antwortete beim Download mit HTTP " + status);

      Set<String> sourceNames = new HashSet<String>();
      long totalBytes = 0;
      try (ZipInputStream zip = new ZipInputStream(connection.getInputStream())) {
        ZipEntry entry;
        byte[] buffer = new byte[8192];
        while ((entry = zip.getNextEntry()) != null) {
          if (entry.isDirectory())
            continue;
          String name = getSourceFileName(entry.getName());
          if (name == null)
            continue;
          if (!sourceNames.add(name))
            throw new IOException("Doppelte Quelldatei im Release-Archiv: " + name);

          Path destination = stagedSource.resolve(name);
          try (OutputStream output = Files.newOutputStream(destination)) {
            int bytesRead;
            while ((bytesRead = zip.read(buffer)) != -1) {
              totalBytes += bytesRead;
              if (totalBytes > MAX_SOURCE_SIZE)
                throw new IOException("Das Release-Quellarchiv ist unerwartet groß.");
              output.write(buffer, 0, bytesRead);
            }
          }
          zip.closeEntry();
        }
      }
      if (!sourceNames.contains("Miniplaner.java"))
        throw new IOException("Im Release-Archiv fehlt src/Miniplaner.java.");
    } finally {
      connection.disconnect();
    }
  }

  private static String getSourceFileName(String entryName) {
    String normalized = entryName.replace('\\', '/');
    int sourceIndex = normalized.lastIndexOf("/src/");
    if (sourceIndex < 0)
      return null;
    String name = normalized.substring(sourceIndex + "/src/".length());
    if (name.indexOf('/') >= 0 || !name.endsWith(".java"))
      return null;
    return name;
  }

  private static void moveDirectory(Path source, Path destination) throws IOException {
    try {
      Files.move(source, destination, StandardCopyOption.ATOMIC_MOVE);
    } catch (AtomicMoveNotSupportedException unsupported) {
      Files.move(source, destination);
    }
  }

  private static void deleteTree(Path path) throws IOException {
    if (!Files.exists(path))
      return;
    Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
      public FileVisitResult visitFile(Path file, BasicFileAttributes attributes)
          throws IOException {
        Files.delete(file);
        return FileVisitResult.CONTINUE;
      }

      public FileVisitResult postVisitDirectory(Path directory, IOException failure)
          throws IOException {
        if (failure != null)
          throw failure;
        Files.delete(directory);
        return FileVisitResult.CONTINUE;
      }
    });
  }
}
