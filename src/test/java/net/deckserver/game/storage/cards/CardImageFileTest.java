package net.deckserver.game.storage.cards;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardImageFileTest {

    @Test
    void jpegFileIsReused(@TempDir Path dir) throws Exception {
        Path image = dir.resolve("102369");
        Files.write(image, new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0x10});
        assertTrue(CardDatabaseBuilder.isValidImage(image));
    }

    @Test
    void savedErrorPageIsDownloadedAgain(@TempDir Path dir) throws Exception {
        Path image = dir.resolve("102369");
        Files.writeString(image, "<html><body>404 Not Found</body></html>", StandardCharsets.UTF_8);
        assertFalse(CardDatabaseBuilder.isValidImage(image));
    }

    @Test
    void emptyOrMissingFileIsDownloadedAgain(@TempDir Path dir) throws Exception {
        Path image = dir.resolve("102369");
        assertFalse(CardDatabaseBuilder.isValidImage(image));
        Files.createFile(image);
        assertFalse(CardDatabaseBuilder.isValidImage(image));
    }
}
