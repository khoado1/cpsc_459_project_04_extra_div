import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BlockTest {

    @Test
    void rejectsMissingRequiredText() {
        assertThrows(IllegalArgumentException.class,
                () -> new Block(null, "document", "file.txt", "", "hash"));
        assertThrows(IllegalArgumentException.class,
                () -> new Block("REG-1", " ", "file.txt", "", "hash"));
        assertThrows(IllegalArgumentException.class,
                () -> new Block("REG-1", "document", null, "", "hash"));
        assertThrows(IllegalArgumentException.class,
                () -> new Block("REG-1", "document", "file.txt", "", ""));
    }

    @Test
    void treatsNullPreviousHashAsEmpty() {
        Block block = new Block("REG-1", "document", "file.txt", null, "hash");

        assertEquals("", block.getPreviousBlockHash());
    }
}
