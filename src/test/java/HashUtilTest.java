import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HashUtilTest {

    @TempDir
    Path tempDir;

    @Test
    void hashesFileContentsWithSha256() throws IOException {
        Path file = tempDir.resolve("hello.txt");
        Files.writeString(file, "hello");

        assertEquals(
                "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824",
                HashUtil.fileToHash(file));
    }

    @Test
    void blockHashIsStableAndChangesWhenBlockDataChanges() {
        HashUtil hashUtil = new HashUtil();
        Block block = new Block("REG-1", "document", "file.txt", "", "file-hash");
        Block changedBlock = new Block("REG-1", "different document", "file.txt", "", "file-hash");

        assertEquals(hashUtil.blockToHash(block), hashUtil.blockToHash(block));
        assertNotEquals(hashUtil.blockToHash(block), hashUtil.blockToHash(changedBlock));
    }
}
