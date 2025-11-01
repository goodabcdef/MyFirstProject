package io.jbnu.test;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class CoinObject {

    public static int CoinWidth = 100;
    public static int CoinHeight = 100;

    public Vector2 position;
    public Sprite sprite;
    public Rectangle bounds;
    public boolean isCollected; // 플레이어가 먹었는지 여부

    /**
     * 코인 생성자
     * @param texture 코인 텍스처
     * @param startX  X 좌표
     * @param startY  Y 좌표
     */
    public CoinObject(Texture texture, float startX, float startY) {
        this.position = new Vector2(startX, startY);

        this.sprite = new Sprite(texture);
        this.sprite.setSize(CoinWidth, CoinHeight);
        this.sprite.setPosition(position.x, position.y);


        this.bounds = new Rectangle(position.x, position.y, sprite.getWidth(), sprite.getHeight());
        this.isCollected = false;
    }

    /** 충돌 체크용 */
    public Rectangle getBounds() {
        return bounds;
    }

    /** 매 프레임마다 호출해서 상태 갱신 */
    public void update(float delta) {
        // 애니메이션 회전 효과 같은 걸 주고 싶으면 여기서 처리 가능
        // 예: sprite.rotate(90 * delta);
        // 또는 살짝 위아래로 떠다니는 효과 등도 가능
    }

    /** 렌더링 */
    public void draw(SpriteBatch batch) {
        if (!isCollected) {
            sprite.draw(batch);
        }
    }

    /** 플레이어가 코인을 먹었을 때 처리 */
    public void collect() {
        isCollected = true;
    }


    public Rectangle getBound() {return bounds;}

    /** 충돌 시 사용할 헬퍼 */
    public boolean checkCollision(Rectangle playerBounds) {
        return !isCollected && playerBounds.overlaps(bounds);
    }
}
