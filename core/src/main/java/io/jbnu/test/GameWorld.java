package io.jbnu.test;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class GameWorld {
    private LevelData data;
    private final float JUMP_SPEED = 800f; // 점프 속도
    private final float MAX_SPEED = 400f;    // X축 최대 속도
    private float worldGravity;         // 실제 중력
    private float levelBaseGravity;    // 레벨 초기 중력
    public final float FLOOR_LEVEL = 0;          // 바닥의 Y 좌표

    // --- 2. 월드 객체 ---
    private GameCharacter player;

    private Array<CoinObject> coins; // 떨어지는 오브젝트들을 담을 배열
    private Array<BlockObject> blocks;
    private Array<BouncyObject> bouncyBlocks;

    private Array<GravityLowObject> gravityLowObjects;
    private Array<GravityNormalObject> gravityNormalObjects;
    private Array<BallPotionObject> ballPotions;
    private int coinLeft;

    private Texture blockTexture;
    private Texture flagTexture;
    private Texture playerTexture;
    private Texture jumpTexture;
    private Texture coinTexture;
    private Texture bouncyTexture;
    private Texture gravityLowTexture;
    private Texture gravityNormalTexture;
    private Texture ballPotionTexture;
    private Texture ballTexture;
    private float worldWidth; // 랜덤 위치 생성을 위해 월드 너비 저장
    private int level;
    public FlagObject flag;
    private boolean isBallMode = false;

    public GameWorld(Texture playerTexture, Texture jumpTexture, Texture objectTexture, Texture blockTexture, Texture flagTexture,
                     Texture bouncyTexture, Texture gravityLowTexture, Texture gravityNormalTexture,Texture ballPotionTexture, Texture ballTexture,
                     float worldWidth, LevelData data) {
        this.playerTexture = playerTexture;
        this.jumpTexture = jumpTexture;
        this.coinTexture = objectTexture;
        this.blockTexture = blockTexture;
        this.bouncyTexture = bouncyTexture;
        this.worldWidth = worldWidth;
        this.flagTexture = flagTexture;
        this.gravityLowTexture = gravityLowTexture;
        this.gravityNormalTexture = gravityNormalTexture;
        this.ballPotionTexture = ballPotionTexture;
        this.ballTexture = ballTexture;
        this.data = data;
        this.level = data.number;

        player = new GameCharacter(playerTexture, worldWidth / 2, FLOOR_LEVEL);
        coins = new Array<>();
        blocks = new Array<>();
        bouncyBlocks = new Array<>();
        gravityLowObjects = new Array<>();
        gravityNormalObjects = new Array<>();
        ballPotions = new Array<>();
        coinLeft = 0;


        loadObject(data);

    }

    public void update(float delta) {

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            if (player.isGrounded) {
                player.velocity.y = JUMP_SPEED;    // Y속도를 직접 설정
                player.isGrounded = false;      // 즉시 땅에서 떨어짐
            }
        } //점프

        // --- 1. 힘 적용 (중력, 저항) ---
        player.velocity.y += worldGravity * delta;

        float targetSpeedX = 0;

        // ⚠️ GameScreen이 아닌 GameWorld에서 직접 입력을 읽도록 변경
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            targetSpeedX = -MAX_SPEED; // player.moveSpeed는 '최대 속도'가 됨
        } else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            targetSpeedX = MAX_SPEED;
        }

        float acceleration; // 눌렀을떄
        float friction; // 안눌렀을때
        if (player.isGrounded) {
            // 지상
            acceleration = 3000f;
            friction = 5000f;
        } else {
            // 공중
            acceleration = 700f;
            friction = 600f;
        }


        if (targetSpeedX != 0) {
            // 키를 누르고 있을 때 (가속)
            // targetSpeedX (목표 속도) 방향으로 acceleration 만큼 가속

            if (player.velocity.x < targetSpeedX) {
                player.velocity.x += acceleration * delta;
                if (player.velocity.x > targetSpeedX) player.velocity.x = targetSpeedX;
            } else if (player.velocity.x > targetSpeedX) {
                player.velocity.x -= acceleration * delta;
                if (player.velocity.x < targetSpeedX) player.velocity.x = targetSpeedX;
            }
        } else {
            // 키를 누르지 않고 있을 때 (감속/마찰)
            // targetSpeedX가 0일 때, friction 만큼 감속시킴

            if (player.velocity.x > 0) {
                player.velocity.x -= friction * delta;
                if (player.velocity.x < 0) player.velocity.x = 0;
            } else if (player.velocity.x < 0) {
                player.velocity.x += friction * delta;
                if (player.velocity.x > 0) player.velocity.x = 0;
            }
        }

        float moveAmountX = player.velocity.x * delta;
        float moveAmountY = player.velocity.y * delta;

        resolveCollisionX(moveAmountX);
        // 스크린 바닥(FLOOR_LEVEL)과 충돌 검사
        resolveCollisionY(moveAmountY);

        Rectangle p = player.sprite.getBoundingRectangle();
        for (int i = coins.size - 1; i >= 0; i--) {
            CoinObject c = coins.get(i);
            if (p.overlaps(c.getBound())) {
                coins.removeIndex(i); // 코인 제거
                coinLeft--;             // 남은 코인 감소
            }
        }

        for (int i = gravityLowObjects.size - 1; i >= 0; i--) {
            GravityLowObject g = gravityLowObjects.get(i);
            if (p.overlaps(g.getBound())) {
                gravityLowObjects.removeIndex(i);

                setWorldGravity(levelBaseGravity / 2);

            }
        }

        for (int i = gravityNormalObjects.size - 1; i >= 0; i--) {
            GravityNormalObject g = gravityNormalObjects.get(i);
            if (p.overlaps(g.getBound())) {
                gravityNormalObjects.removeIndex(i);

                setWorldGravity(levelBaseGravity);
            }
        }

        for (int i = ballPotions.size - 1; i >= 0; i--) {
            BallPotionObject po = ballPotions.get(i);
            if (p.overlaps(po.getBound())) {
                ballPotions.removeIndex(i);
                isBallMode = true;
            }
        }

        if (isBallMode) {
            player.sprite.setTexture(ballTexture); // 볼 모드 텍스처
        } else if (player.isGrounded) {
            player.sprite.setTexture(playerTexture); // 땅에 있는
        } else {
            player.sprite.setTexture(jumpTexture); // 공중
        }

        if (player.velocity.x < 0) {
            // 속도가 음수(왼쪽)면, 좌우로 뒤집기
            player.sprite.setFlip(true, false);
        } else if (player.velocity.x > 0) {
            // 속도가 양수(오른쪽)면, 뒤집지 않기 (원래대로)
            player.sprite.setFlip(false, false);
        }

        // --- 6. 그래픽 동기화 ---
        player.syncSpriteToPosition();
    }



    private void resolveCollisionX(float moveAmountX) {
        float expectedX = player.position.x + moveAmountX;

        player.sprite.setX(expectedX); // 임시로 미래 위치로 이동
        Rectangle playerBounds = player.sprite.getBoundingRectangle();

        boolean collision = false;

        for (BouncyObject b : bouncyBlocks) {
            Rectangle bBound = b.getBound();
            if (playerBounds.overlaps(bBound)) {
                collision = true; // 👈 충돌 발생!

                float bouncePowerX = b.bouncyPower * 1.5f;

                if (moveAmountX > 0) { // 오른쪽으로 가다 충돌 (블록의 왼쪽에 부딪힘)
                    player.position.x = bBound.x - player.sprite.getWidth(); // 위치 고정
                    player.velocity.x = -bouncePowerX; // 👈 왼쪽(-X)으로 튕겨냄!

                } else if (moveAmountX < 0) { // 왼쪽으로 가다 충돌 (블록의 오른쪽에 부딪힘)
                    player.position.x = bBound.x + bBound.width; // 위치 고정
                    player.velocity.x = bouncePowerX; // 👈 오른쪽(+X)으로 튕겨냄!
                }
                break; // 👈 충돌했으니 이 루프는 종료
            }
        }

        if (!collision) {
            for (BlockObject block : blocks) {
                if (playerBounds.overlaps(block.getBound())) {
                    collision = true;

                    if (moveAmountX > 0) { // 오른쪽으로 가다 충돌
                        player.position.x = block.getBound().x - player.sprite.getWidth();
                    } else if (moveAmountX < 0) { // 왼쪽으로 가다 충돌
                        player.position.x = block.getBound().x + block.getBound().width;
                    }
                    player.velocity.x = 0; // 👈 중요: 벽에 부딪히면 X속도 초기화
                    break;
                }
            }
        }

        if(!collision) {
            // 충돌 안 했으면 예상 위치로 이동
            player.position.x = expectedX;
        }

        // 실제 위치로 스프라이트 X좌표 다시 설정
        player.sprite.setX(player.position.x);
    }

    private void resolveCollisionY(float moveAmountY) {
        float expectedY = player.position.y + moveAmountY;

        // 바닥(FLOOR_LEVEL) 우선 처리
        if (expectedY <= FLOOR_LEVEL) {
            if (isBallMode) {
                // 볼 모드일 때: 튕기기
                player.position.y = FLOOR_LEVEL;
                player.velocity.y = JUMP_SPEED; // 점프의 80% 힘으로 튕기기 (값 조절 가능)
                player.isGrounded = false; // 튕겼으므로 공중 상태
            } else {
                // 일반 모드일 때: 착지
                player.position.y = FLOOR_LEVEL;
                player.velocity.y = 0;
                player.isGrounded = true;
            }
            return;
        }

        // 블록과의 Y축 충돌 검사 (임시 바운드로 검사)
        Rectangle nextBounds = new Rectangle(
            player.position.x,
            expectedY,
            player.sprite.getWidth(),
            player.sprite.getHeight()
        );

        boolean collided = false;

        // Bouncy 블록 검사
        for (BouncyObject b : bouncyBlocks) {
            Rectangle bBound = b.getBound();
            if (nextBounds.overlaps(bBound)) {

                // 아래로 떨어지고 있고 (moveAmountY < 0)
                // 플레이어의 현재 발 위치가 블록 상단보다 높거나 같을 때
                if (moveAmountY < 0 && player.position.y >= bBound.y + bBound.height) {
                    collided = true;
                    player.position.y = bBound.y + bBound.height; // 위치 고정
                    player.velocity.y = b.bouncyPower; // 튕겨내기
                    player.isGrounded = false; // 공중 상태
                    break;
                }
                else if (moveAmountY > 0) {
                    collided = true;
                    player.position.y = bBound.y - player.sprite.getHeight(); // 위치 고정 (블록 아래)
                    player.velocity.y = -b.bouncyPower; // 튕겨 내려감 (속도 반전)
                    break;
                }
            }
        }
        if (!collided) {
            for (BlockObject block : blocks) {
                Rectangle b = block.getBound();
                if (nextBounds.overlaps(b)) {
                    collided = true;

                    if (moveAmountY > 0) {
                        // 위로 이동 중 → 천장에 부딪힘
                        player.position.y = b.y - player.sprite.getHeight();
                        player.velocity.y = 0;

                    } else {
                        // 아래로 이동 중 → 블록 위에 착지
                        player.position.y = b.y + b.height;

                        if (isBallMode) {
                            // 볼 모드: 위로 튕기기
                            player.velocity.y = JUMP_SPEED;
                            player.isGrounded = false;
                        } else {
                            // 일반 모드: 착지
                            player.isGrounded = true;
                            player.velocity.y = 0; // 충돌 시 Y속도 정지
                        }
                    }
                    break;
                }
            }
        }

        if (!collided) {
            player.position.y = expectedY;
            player.isGrounded = false; // 어디에도 안 닿았으면 공중
        }

        // 그래픽 Y만 갱신 (X는 입력 처리에서 이미 조정됨)
        player.sprite.setY(player.position.y);
    }


    public boolean checkOnFlag() {
        boolean overlap = player.sprite.getBoundingRectangle().overlaps(flag.bounds);
        return overlap && coinLeft == 0; // ✅ 코인 전부 먹어야 true
    }


    // GameWorld.java 안에 들어가는 loadObject 메서드
    public void loadObject(LevelData data) {

        // 중력 가져오기
        this.levelBaseGravity = data.gravity;
        this.worldGravity = levelBaseGravity;

        // 기존 오브젝트 초기화
        blocks.clear();
        coins.clear();
        bouncyBlocks.clear();
        gravityLowObjects.clear();
        gravityNormalObjects.clear();
        ballPotions.clear();
        flag = null;
        isBallMode = false;

        player.sprite.setTexture(playerTexture);

        for (Vector2 pos : data.blockPositions) {
            blocks.add(new BlockObject(blockTexture, pos.x, pos.y));
        }

        for (Vector2 pos : data.coinPositions) {
            coins.add(new CoinObject(coinTexture, pos.x, pos.y));
        }

        for (Vector2 pos : data.bouncyObjectPositions) {
            bouncyBlocks.add(new BouncyObject(bouncyTexture, pos.x, pos.y));
        }

        for (Vector2 pos : data.gravityLowObjectPositions) {
            gravityLowObjects.add(new GravityLowObject(gravityLowTexture, pos.x, pos.y));
        }

        for (Vector2 pos : data.gravityNormalObjectPositions) {
            gravityNormalObjects.add(new GravityNormalObject(gravityNormalTexture, pos.x, pos.y));
        }

        for (Vector2 pos : data.ballPotionPositions) {
            ballPotions.add(new BallPotionObject(ballPotionTexture, pos.x, pos.y));
        }
        // 깃발 생성
        flag = new FlagObject(flagTexture, data.flagPos.x, data.flagPos.y);

        // 플레이어 초기 위치 세팅
        player.position.set(data.spawnPos.x, data.spawnPos.y);
        player.isGrounded = false;
        player.syncSpriteToPosition();

        coinLeft = coins.size;
    }




    public int getCoinLeft() {
        return coinLeft;
    }

    public Array<CoinObject> getCoins() {
        return coins;
    }
    public Array<BlockObject> getBlocks() {
        return blocks;
    }
    public Array<BouncyObject> getBouncyBlocks() {
        return bouncyBlocks;
    }
    public Array<GravityLowObject> getGravityLowObjects() {
        return gravityLowObjects;
    }
    public Array<GravityNormalObject> getGravityNormalObjects() {
        return gravityNormalObjects;
    }
    public Array<BallPotionObject> getBallPotions() {
        return ballPotions;
    }




    // GameScreen이 그릴 수 있도록 객체를 제공
    public GameCharacter getPlayer() {
        return player;
    }
    public FlagObject getFlag() {return flag;}

    // 런타임에서 중력 바꾸고 싶을 때 쓸 수 있는 헬퍼
    public void setWorldGravity(float g) { this.worldGravity = g; }
    public float getWorldGravity() { return worldGravity; }

}
