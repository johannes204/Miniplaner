import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

final class Utf8TextFiles {
  private static final Charset WINDOWS_1252 = Charset.forName("windows-1252");

  private Utf8TextFiles() {
  }

  static String read(String fileName) throws IOException {
    byte[] data = Files.readAllBytes(Paths.get(fileName));
    try {
      String text = StandardCharsets.UTF_8.newDecoder()
          .onMalformedInput(CodingErrorAction.REPORT)
          .onUnmappableCharacter(CodingErrorAction.REPORT)
          .decode(ByteBuffer.wrap(data))
          .toString();
      return withoutByteOrderMark(text);
    } catch (CharacterCodingException invalidUtf8) {
      String text = new String(data, WINDOWS_1252);
      if (text.indexOf('\uFFFD') >= 0) {
        text = new String(data, StandardCharsets.ISO_8859_1);
      }
      System.err.println("Legacy-Textdatei wird mit Windows-1252/ISO-8859-1-Fallback gelesen: "
          + fileName
          + " und vor der Verwendung nach UTF-8 konvertiert.");
      text = withoutByteOrderMark(text);
      write(fileName, text);
      return text;
    }
  }

  static void write(String fileName, String text) throws IOException {
    Files.write(Paths.get(fileName), text.getBytes(StandardCharsets.UTF_8));
  }

  private static String withoutByteOrderMark(String text) {
    return text.startsWith("\uFEFF") ? text.substring(1) : text;
  }
}
