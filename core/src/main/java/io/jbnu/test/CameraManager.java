package io.jbnu.test;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;


public class CameraManager {
    public OrthographicCamera camera = new OrthographicCamera();
    private float shakeDuration = 0f;
    private float shakeTimer = 0f;
    private float shakeIntensity = 0f;
    private Vector2 originalPositon = new Vector2();
    public boolean isShakeStarted;
    public CameraManager() {
    }

    public void startShake(float duration, float intensity) {
        if (shakeDuration > 0) return;
        this.shakeDuration = duration;
        this.shakeTimer = 0f;
        this.shakeIntensity = intensity;

        originalPositon.set(camera.position.x, camera.position.y);
    }

    public void updateShake(float delta) {
        if (shakeTimer < shakeDuration) {
            shakeTimer += delta;

            float decayFactor = shakeTimer / shakeDuration;
            float currentIntensity = shakeIntensity * (1f - decayFactor);

            float offsetX = MathUtils.random(-1f, 1f) * currentIntensity;
            float offsetY = MathUtils.random(-1f, 1f) * currentIntensity;

            camera.position.x = originalPositon.x + offsetX;
            camera.position.y = originalPositon.y + offsetY;
        } else if (shakeDuration > 0) {
            camera.position.set(originalPositon,0);
            shakeDuration = 0f;
            shakeTimer = 0f;
            isShakeStarted = false;

        }
    }
}
