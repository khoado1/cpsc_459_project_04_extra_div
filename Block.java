
public class Block {

    private final String registrationId;
    private final String document;
    private final String filename;
    private final String previousBlockHash;
    private final String fileHash;

    public Block(String registrationId, String document, String filename, String previousBlockHash, String fileHash) {
        this.registrationId = CommonUtil.requireText(registrationId, "Registration ID");
        this.document = CommonUtil.requireText(document, "Document");
        this.filename = CommonUtil.requireText(filename, "Filename");
        this.fileHash = CommonUtil.requireText(fileHash, "File Hash");
        this.previousBlockHash = previousBlockHash == null ? CommonUtil.EMPTY_STRING : previousBlockHash;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public String getDocument() {
        return document;
    }

    public String getFilename() {
        return filename;
    }

    public String getPreviousBlockHash() {
        return previousBlockHash;
    }

    public String getFileHash() {
        return fileHash;
    }

}
