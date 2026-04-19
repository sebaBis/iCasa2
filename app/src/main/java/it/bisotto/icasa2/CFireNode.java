package it.bisotto.icasa2;

public class CFireNode {
    private String cmd;
    private String userId;
    private Long timestamp;

    // Required public no-argument constructor for Firebase deserialization
    public CFireNode() {
        // Default constructor
    }

    // Optional: Constructor with arguments for easier object creation
    public CFireNode(String cmd, String userId, Long timestamp) {
        this.cmd = cmd;
        this.userId = userId;
        this.timestamp = timestamp;
    }

    // Public getter for the message field
    public String getCmd() {
        return cmd;
    }

    public String getUserId() {
        return userId;
    }

    // Public setter for the message field (optional, but good practice for POJOs)
    public void setCmd(String cmd) {
        this.cmd = cmd;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    // Public getter for the timestamp field
    public Long getTimestamp() {
        return timestamp;
    }

    public String getUserName() {
        if(userId.equals("7SSRoBqmcqXugMTeBPh8u6LoHD73"))
            return "Seba";
        else if(userId.equals("0N2dFhmz9GglWL9VAbVjPk1q03j2"))
            return "Anna";
        else if(userId.equals("AoMZ0d6N6FcjdbpWI1byAYQyVqo1"))
            return "Ceci";
        else
            return "Unknown:"+userId;
    }

    // Public setter for the timestamp field (optional, but good practice for POJOs)
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "CFireNode{" +
                "cmd='" + cmd + '\'' +
                "user='" + getUserName() + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }

    // versione che ritorna solo comando e utente (da mettere nel log)
    public String toStringShort() {
        return "CFireNode{" +
                "cmd='" + cmd + '\'' +
                "user='" + getUserName() + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
