
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Blockchain {

    public record RegistrationResult(String registrationId, String blockHash) {}

    private final List<Block> blocks = new ArrayList<>();

    public void addBlock(Block block) {
        blocks.add(Objects.requireNonNull(block, "block"));
    }

    public Block getBlock(int index) {
        return blocks.get(index);
    }

    public List<Block> getBlocks() {
        return Collections.unmodifiableList(new ArrayList<>(blocks));
    }

    public int size() {
        return blocks.size();
    }

    public RegistrationResult register(String document, String filename) {
        String registrationId = generateRegistrationId();
        HashUtil hashUtil = new HashUtil();
        String previousBlockHash = blocks.isEmpty() ? CommonUtil.EMPTY_STRING : hashUtil.blockToHash(blocks.get(blocks.size() - 1));
        String fileHash;
        try {
            fileHash = HashUtil.fileToHash(Path.of(filename));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to hash file: " + filename, e);
        }
        var block = new Block(registrationId, document, filename, previousBlockHash, fileHash);
        addBlock(block);

        return new RegistrationResult(registrationId, hashUtil.blockToHash(block));
    }

    public boolean verify(String registrationId, String document, String filename, String fileHash) {
        for (var block : blocks) {
            if (block.getRegistrationId().equals(registrationId) && block.getDocument().equals(document) && block.getFilename().equals(filename) && block.getFileHash().equals(fileHash)) {
                try {
                    return HashUtil.fileToHash(Path.of(filename)).equals(fileHash);
                } catch (IOException e) {
                    return false;
                }
            }
        }
        return false;
    }

    public boolean verifyChain() {

        if (blocks.isEmpty()) return true;
    
        if (!blocks.get(0).getPreviousBlockHash().equals(CommonUtil.EMPTY_STRING)) return false;
        
        if (blocks.size() == 1) return true;

        var hashUtil = new HashUtil();
        for (int i = 1; i < blocks.size(); i++) {
            var currentBlock = blocks.get(i);
            var previousBlock = blocks.get(i - 1);
            String expectedPreviousHash = hashUtil.blockToHash(previousBlock);
            if (!currentBlock.getPreviousBlockHash().equals(expectedPreviousHash)) {
                return false;
            }
        }

        return true;
    }

    private String generateRegistrationId() {
        return "REG-" + (blocks.size() + 1);
    }
}
