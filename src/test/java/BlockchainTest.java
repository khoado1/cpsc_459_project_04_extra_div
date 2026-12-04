import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BlockchainTest {

    @TempDir
    Path tempDir;

    @Test
    void registrationLinksBlocksAndVerifiesUnchangedFile() throws IOException {
        Path file = tempDir.resolve("document.txt");
        Files.writeString(file, "original content");
        Blockchain blockchain = new Blockchain();

        Blockchain.RegistrationResult first = blockchain.register("first document", file.toString());
        Blockchain.RegistrationResult second = blockchain.register("second document", file.toString());

        assertEquals("REG-1", first.registrationId());
        assertEquals("REG-2", second.registrationId());
        assertEquals(2, blockchain.size());
        assertEquals("", blockchain.getBlock(0).getPreviousBlockHash());
        assertEquals(first.blockHash(), blockchain.getBlock(1).getPreviousBlockHash());
        assertTrue(blockchain.verifyChain());
        assertTrue(blockchain.verify(
                first.registrationId(),
                "first document",
                file.toString(),
                blockchain.getBlock(0).getFileHash()));
    }

    @Test
    void verificationFailsForChangedFileOrMismatchedDetails() throws IOException {
        Path file = tempDir.resolve("document.txt");
        Files.writeString(file, "original content");
        Blockchain blockchain = new Blockchain();
        Blockchain.RegistrationResult registration = blockchain.register("document", file.toString());
        String fileHash = blockchain.getBlock(0).getFileHash();

        assertFalse(blockchain.verify("wrong-id", "document", file.toString(), fileHash));
        assertFalse(blockchain.verify(registration.registrationId(), "wrong document", file.toString(), fileHash));

        Files.writeString(file, "changed content");
        assertFalse(blockchain.verify(registration.registrationId(), "document", file.toString(), fileHash));
    }

    @Test
    void verifyChainRejectsBrokenPreviousHash() {
        Blockchain blockchain = new Blockchain();
        blockchain.addBlock(new Block("REG-1", "first", "first.txt", "", "hash-1"));
        blockchain.addBlock(new Block("REG-2", "second", "second.txt", "incorrect-link", "hash-2"));

        assertFalse(blockchain.verifyChain());
    }

    @Test
    void getBlocksReturnsAnImmutableSnapshot() {
        Blockchain blockchain = new Blockchain();
        blockchain.addBlock(new Block("REG-1", "first", "first.txt", "", "hash-1"));
        List<Block> snapshot = blockchain.getBlocks();

        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.add(new Block("REG-2", "second", "second.txt", "", "hash-2")));
        blockchain.addBlock(new Block("REG-2", "second", "second.txt", "", "hash-2"));
        assertEquals(1, snapshot.size());
        assertEquals(2, blockchain.size());
    }
}
