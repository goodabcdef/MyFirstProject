package io.jbnu.test;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

public class GameCharacter {
    // --- 1. 상태 (데이터) ---
    public Vector2 position; // 위치
    public Vector2 velocity; // 속도
    // --- 2. 그래픽 (데이터) ---
    public Sprite sprite;    // 그리기용 스프라이트
    public boolean isGrounded = false; // '땅에 닿아있는가?' (점프 가능 여부)

    /**
     * 캐릭터 생성자
     * @param texture 이 캐릭터가 사용할 텍스처 (외부에서 로드해서 전달)
     * @param startX 시작 X 위치
     * @param startY 시작 Y 위치
     */
    public GameCharacter(Texture texture, float startX, float startY) {
        // 물리 상태 초기화
        this.position = new Vector2(startX, startY);
        this.velocity = new Vector2(0, 0); // 처음엔 정지
        // 그래픽 상태 초기화
        this.sprite = new Sprite(texture);
        this.sprite.setPosition(position.x, position.y);

        sprite.setSize(75, 90);
    }

    public void setBallSize() {
        sprite.setSize(90, 90);
    }

    public void syncSpriteToPosition() {
        sprite.setPosition(position.x, position.y);
    }

    /**
     * 자신을 그립니다.
     */
    public void draw(SpriteBatch batch) {
        sprite.draw(batch);
    }
}
