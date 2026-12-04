import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

public class HashUtil {

    private static final String ALGORITHM = "SHA-256";
    private static final int BUFFER_SIZE = 8192;

    public static String fileToHash(Path path) throws IOException {
        Objects.requireNonNull(path, "path");
        MessageDigest digest = createInstanceDigest();

        try (InputStream input = Files.newInputStream(path)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }

        return CommonUtil.toHex(digest.digest());
    }

    public String blockToHash(Block block) {
        Objects.requireNonNull(block, "block");
        
        MessageDigest digest = HashUtil.createInstanceDigest();

        HashUtil.updateString(digest, block.getRegistrationId());
        HashUtil.updateString(digest, block.getDocument());
        HashUtil.updateString(digest, block.getFilename());
        HashUtil.updateString(digest, block.getPreviousBlockHash());
        HashUtil.updateString(digest, block.getFileHash());

        return CommonUtil.toHex(digest.digest());
    }

    public static MessageDigest createInstanceDigest() {
        try {
            return MessageDigest.getInstance(ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(ALGORITHM + " is not available", e);
        }
    }

    public static void updateString(MessageDigest digest, String value) {
        if (value == null) {
            digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(-1).array());
            return;
        }

        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(bytes.length).array());
        digest.update(bytes);
    }

}
