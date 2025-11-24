package br.com.fiap.blink_test;

public class BlinkSessionDTO {
    private String userId;
    private int blinkCount;
    private long sessionDuration;
    private String timestamp;

    public BlinkSessionDTO() {
    }

    public BlinkSessionDTO(String userId, int blinkCount, long sessionDuration, String timestamp) {
        this.userId = userId;
        this.blinkCount = blinkCount;
        this.sessionDuration = sessionDuration;
        this.timestamp = timestamp;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public int getBlinkCount() {
        return blinkCount;
    }

    public void setBlinkCount(int blinkCount) {
        this.blinkCount = blinkCount;
    }

    public long getSessionDuration() {
        return sessionDuration;
    }

    public void setSessionDuration(long sessionDuration) {
        this.sessionDuration = sessionDuration;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}