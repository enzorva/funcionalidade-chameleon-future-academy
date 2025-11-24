package br.com.fiap.blink_test;

public class BlinkDetectionRequest {
    private String image; // Base64
    private double threshold;

    public BlinkDetectionRequest() {
    }

    public BlinkDetectionRequest(String image, double threshold) {
        this.image = image;
        this.threshold = threshold;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public double getThreshold() {
        return threshold;
    }

    public void setThreshold(double threshold) {
        this.threshold = threshold;
    }
}