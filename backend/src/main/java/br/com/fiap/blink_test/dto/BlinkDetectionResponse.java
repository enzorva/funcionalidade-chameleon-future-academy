package br.com.fiap.blink_test;

public class BlinkDetectionResponse {
    private double ear; // Eye Aspect Ratio
    private boolean faceDetected;

    public BlinkDetectionResponse() {
    }

    public BlinkDetectionResponse(double ear, boolean faceDetected) {
        this.ear = ear;
        this.faceDetected = faceDetected;
    }

    public double getEar() {
        return ear;
    }

    public void setEar(double ear) {
        this.ear = ear;
    }

    public boolean isFaceDetected() {
        return faceDetected;
    }

    public void setFaceDetected(boolean faceDetected) {
        this.faceDetected = faceDetected;
    }
}