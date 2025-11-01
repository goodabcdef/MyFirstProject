// LevelData.java
package io.jbnu.test;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class LevelData {
    public final int number;
    public final Vector2 viewportSize = new Vector2(0, 0);
    public final Array<Vector2> blockPositions = new Array<>();
    public final Array<Vector2> coinPositions  = new Array<>();
    public final Array<Vector2> bouncyObjectPositions = new Array<>();
    public final Array<Vector2> gravityLowObjectPositions = new Array<>();
    public final Array<Vector2> gravityNormalObjectPositions = new Array<>();
    public final Array<Vector2> ballPotionPositions = new Array<>();
    public final Vector2 flagPos  = new Vector2();
    public final Vector2 spawnPos = new Vector2();

    // 🔹 레벨별 중력 (기본값: -9.8 * 200)
    public float gravity = -9.8f * 200f;



    public LevelData(int number) { this.number = number; }



    // 단일 추가
    public LevelData viewport(float width, float height) { viewportSize.set(width, height); return this; }
    public LevelData addBlock(float x, float y) { blockPositions.add(new Vector2(x, y)); return this; }
    public LevelData addCoin(float x, float y)  { coinPositions.add(new Vector2(x, y));  return this; }
    public LevelData addBouncyObject(float x, float y) { bouncyObjectPositions.add(new Vector2(x, y)); return this; }
    public LevelData addGravityLowObject(float x, float y) { gravityLowObjectPositions.add(new Vector2(x, y)); return this; }
    public LevelData addGravityNormalObject(float x, float y) { gravityNormalObjectPositions.add(new Vector2(x, y)); return this; }
    public LevelData addBallPotion(float x, float y) { ballPotionPositions.add(new Vector2(x, y)); return this; }

    // 여러 개 한 번에 추가 (배열)
    public LevelData addBlocks(float[][] points) {
        for (float[] p : points) {
            if (p != null && p.length >= 2) addBlock(p[0], p[1]);
        }
        return this;
    }

    public LevelData addCoins(float[][] points) {
        for (float[] p : points) {
            if (p != null && p.length >= 2) addCoin(p[0], p[1]);
        }
        return this;
    }
    public LevelData addBouncyObjects(float[][] points) {
        for (float[] p : points) {
            if (p != null && p.length >= 2) addBouncyObject(p[0], p[1]);
        }
        return this;
    }
    public LevelData addGravityLowObjects(float[][] points) {
        for (float[] p : points) {
            if (p != null && p.length >= 2) addGravityLowObject(p[0], p[1]);
        }
        return this;
    }
    public LevelData addGravityNormalObjects(float[][] points) {
        for (float[] p : points) {
            if (p != null && p.length >= 2) addGravityNormalObject(p[0], p[1]);
        }
        return this;
    }
    public LevelData addBallPotions(float[][] points) {
        for (float[] p : points) {
            if (p != null && p.length >= 2) addBallPotion(p[0], p[1]);
        }
        return this;
    }

    public LevelData flag(float x, float y)  { flagPos.set(x, y); return this; }
    public LevelData spawn(float x, float y) { spawnPos.set(x, y); return this; }
    public LevelData gravity(float g) { this.gravity = g; return this; }
}
