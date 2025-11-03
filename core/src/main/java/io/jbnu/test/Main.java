package io.jbnu.test;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private CameraManager camManager;
    private Viewport viewport;

    private SpriteBatch batch;
    Sound effectSound;

    GameWorld world;
    private Texture leftPressedTexture;
    private Texture leftUnpressedTexture;
    private Texture rightPressedTexture;
    private Texture rightUnpressedTexture;
    private Texture spacePressedTexture;
    private Texture spaceUnpressedTexture;
    private Texture clearTexture;
    private Texture coinTexture; // 떨어지는 오브젝트 텍스처
    private Texture playerTexture;
    private Texture jumpTexture;
    private Texture pauseTexture;
    private Texture blockTexture;
    private Texture flagTexture;
    private Texture bouncyTexture;
    private Texture gravityLowTexture;
    private Texture gravityNormalTexture;
    private Texture ballPotionTexture;
    private Texture ballTexture;
    private BitmapFont scoreFont;;
    private BitmapFont levelFont;

    private final float WORLD_WIDTH = 1280;
    private final float WORLD_HEIGHT = 720;
    public enum GameState {
        MAIN_MENU,
        RUNNING,
        PAUSED,
        CLEARED
    }
    private GameState currentState = GameState.MAIN_MENU;
    private int level;
    private float clearTimer = 0f;
    private final float CLEAR_DELAY = 1.0f;


    @Override
    public void create() {
        batch = new SpriteBatch();
        effectSound = Gdx.audio.newSound(Gdx.files.internal("drop.mp3"));
        leftPressedTexture = new Texture("key_left_pressed.png");
        leftUnpressedTexture = new Texture("key_left_unpressed.png");
        rightPressedTexture = new Texture("key_right_pressed.png");
        rightUnpressedTexture = new Texture("key_right_unpressed.png");
        spacePressedTexture = new Texture("key_space_pressed.png");
        spaceUnpressedTexture = new Texture("key_space_unpressed.png");
        clearTexture = new Texture("clear.png");
        playerTexture = new Texture("player.png");
        jumpTexture = new Texture("player_jump.png");
        coinTexture = new Texture("coin.png");
        pauseTexture = new Texture("pause.png");
        blockTexture = new Texture("block.png");
        flagTexture = new Texture("flag.png");
        bouncyTexture = new Texture("bouncy.png");
        gravityLowTexture = new Texture("gravity_low.png");
        gravityNormalTexture = new Texture("gravity_normal.png");
        ballPotionTexture = new Texture("ball_potion.png");
        ballTexture = new Texture("player_ball.png");
        level = 1;
        world = null;

        // 텍스트
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("Galmuri14.ttf"));
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();
        parameter.size = 30; // 크기
        parameter.color = Color.BLACK; // 폰트 색상
        parameter.borderWidth = 1; //테두리 두께
        scoreFont = generator.generateFont(parameter);
        levelFont = generator.generateFont(parameter);
        generator.dispose();

        //카메라
        camManager = new CameraManager();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camManager.camera);
        camManager.camera.setToOrtho(false, WORLD_WIDTH, WORLD_HEIGHT);
    }

    @Override
    public void render() {
        ScreenUtils.clear(1f, 1f, 1f, 1f);
        input();
        logic();
        draw();
    }

    private void logic(){
        float delta = Gdx.graphics.getDeltaTime();
        if (currentState == GameState.RUNNING && world != null) {
            isLevelUp();
            world.update(Gdx.graphics.getDeltaTime());
            if (world.getPlayer() != null) {
                camManager.camera.position.set(world.getPlayer().position.x + playerTexture.getWidth() / 2, camManager.camera.viewportHeight/2, 0);
                camManager.camera.update();
            }
        }

        //클리어 1초 후 레벨 넘기기
        if(currentState == GameState.CLEARED) {
            clearTimer += delta; // 타이머를 증가시킴

            if (clearTimer >= CLEAR_DELAY) {

                // 클리어했는지 확인
                if (level == 4) {
                    currentState = GameState.MAIN_MENU;
                    world = null;
                    updateViewportZoom(WORLD_WIDTH, WORLD_HEIGHT);
                    camManager.camera.position.set(viewport.getWorldWidth() / 2, viewport.getWorldHeight() / 2, 0);
                    camManager.camera.update();
                } else {
                    level += 1;
                    makeWorld();
                    currentState = GameState.RUNNING;
                }
                clearTimer = 0f; // 타이머 리셋
            }
        }
    }

    private void draw(){
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        if (world != null) {
            world.getPlayer().draw(batch);
            for (CoinObject obj : world.getCoins()) {
                obj.draw(batch);
            }
            for (BlockObject obj : world.getBlocks()) {
                obj.draw(batch);
            }
            for (BouncyObject obj : world.getBouncyBlocks()) {
                obj.draw(batch);
            }
            for (GravityLowObject obj : world.getGravityLowObjects()) {
                obj.draw(batch);
            }
            for (GravityNormalObject obj : world.getGravityNormalObjects()) {
                obj.draw(batch);
            }
            for (BallPotionObject obj : world.getBallPotions()) {
                obj.draw(batch);
            }
            world.getFlag().draw(batch);
            drawKeyInputs();
            scoreFont.draw(batch, "Level: " + level, camManager.camera.position.x - (camManager.camera.viewportWidth / 2) + 40, camManager.camera.viewportHeight - 20);
            scoreFont.draw(batch, "Coins Left: " + world.getCoinLeft(), camManager.camera.position.x - (camManager.camera.viewportWidth / 2) + 40, camManager.camera.viewportHeight - 60);
        }
        // 일시정지 이미지
        if (currentState == GameState.PAUSED) {
            float x = camManager.camera.position.x - pauseTexture.getWidth() / 2f;
            float y = camManager.camera.position.y - pauseTexture.getHeight() / 2f;
            batch.draw(pauseTexture, x, y);
        }
        // 클리어 이미지
        if (currentState == GameState.CLEARED) {
            float x = camManager.camera.position.x - clearTexture.getWidth() / 2f;
            float y = camManager.camera.position.y - clearTexture.getHeight() / 2f;
            batch.draw(clearTexture, x, y);
        }
        if (currentState == GameState.MAIN_MENU) {
            // 카메라는 (WORLD_WIDTH/2, WORLD_HEIGHT/2)에 위치함
            // 텍스트를 화면 중앙 근처에 그리기
            float menuX = camManager.camera.position.x - 150;
            float menuY = camManager.camera.position.y + 100;

            final float charWidth = jumpTexture.getWidth() * 0.2f;
            final float charHeight = jumpTexture.getHeight() * 0.2f;

            // 중앙 정렬을 위한 X, Y 위치 계산
            float charX = camManager.camera.position.x - (charWidth / 2f); // 수정된 너비로 중앙 정렬
            float charY = menuY + 50;

            // 메인메뉴 내용 그리기
            batch.draw(jumpTexture, charX, charY, charWidth, charHeight);
            scoreFont.draw(batch, "BLUE MAN", menuX, menuY);
            scoreFont.draw(batch, "Press [1] - Level 1", menuX, menuY - 100);
            scoreFont.draw(batch, "Press [2] - Level 2", menuX, menuY - 150);
            scoreFont.draw(batch, "Press [3] - Level 3", menuX, menuY - 200);
            scoreFont.draw(batch, "Press [4] - Level 4", menuX, menuY - 250);
        }
        batch.end();
    }
    private void input() {
        if (currentState == GameState.MAIN_MENU) {
            if (Gdx.input.isKeyJustPressed(Keys.NUM_1)) {
                level = 1;
                makeWorld();
                currentState = GameState.RUNNING;
            }
            if (Gdx.input.isKeyJustPressed(Keys.NUM_2)) {
                level = 2;
                makeWorld();
                currentState = GameState.RUNNING;
            }
            if (Gdx.input.isKeyJustPressed(Keys.NUM_3)) {
                level = 3;
                makeWorld();
                currentState = GameState.RUNNING;
            }
            if (Gdx.input.isKeyJustPressed(Keys.NUM_4)) {
                level = 4;
                makeWorld();
                currentState = GameState.RUNNING;
            }
            return;
        }
        if (Gdx.input.isKeyPressed(Keys.R) && world != null) {
            makeWorld();
        }
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            if (currentState == GameState.RUNNING) {
                currentState = GameState.PAUSED;
            } else if (currentState == GameState.PAUSED) {
                currentState = GameState.RUNNING;
            }
        }
    }

    // 키보드 누른거 확인 이미지
    private void drawKeyInputs() {
        // 키의 원하는 너비와 높이
        final float KEY_WIDTH = 150;
        final float KEY_HEIGHT = 130;
        final float MARGIN = 40;
        final float PADDING = 10;

        // 카메라의 오른쪽 상단 모서리 좌표
        float camTopX = camManager.camera.position.x + viewport.getWorldWidth() / 2;
        float camTopY = camManager.camera.position.y + viewport.getWorldHeight() / 2;

        final float keyY = camTopY - MARGIN - KEY_HEIGHT;


        // 스페이스바 (가장 오른쪽)
        float spaceKeyX = camTopX - MARGIN - KEY_WIDTH;

        if (Gdx.input.isKeyPressed(Keys.SPACE)) {
            batch.draw(spacePressedTexture, spaceKeyX, keyY, KEY_WIDTH, KEY_HEIGHT);
        } else {
            batch.draw(spaceUnpressedTexture, spaceKeyX, keyY, KEY_WIDTH, KEY_HEIGHT);
        }

        // 오른쪽 화살표 (중간)
        float rightKeyX = spaceKeyX - PADDING - KEY_WIDTH;

        if (Gdx.input.isKeyPressed(Keys.RIGHT)) {
            batch.draw(rightPressedTexture, rightKeyX, keyY, KEY_WIDTH, KEY_HEIGHT);
        } else {
            batch.draw(rightUnpressedTexture, rightKeyX, keyY, KEY_WIDTH, KEY_HEIGHT);
        }

        // 왼쪽 화살표 (가장 왼쪽)
        float leftKeyX = rightKeyX - PADDING - KEY_WIDTH;

        if (Gdx.input.isKeyPressed(Keys.LEFT)) {
            batch.draw(leftPressedTexture, leftKeyX, keyY, KEY_WIDTH, KEY_HEIGHT);
        } else {
            batch.draw(leftUnpressedTexture, leftKeyX, keyY, KEY_WIDTH, KEY_HEIGHT);
        }
    }

    @Override
    public void dispose() {
        playerTexture.dispose();
        coinTexture.dispose();
        scoreFont.dispose();
        levelFont.dispose();
        batch.dispose();
        leftPressedTexture.dispose();
        leftUnpressedTexture.dispose();
        rightPressedTexture.dispose();
        rightUnpressedTexture.dispose();
        spacePressedTexture.dispose();
        spaceUnpressedTexture.dispose();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    private void isLevelUp() {
        if (world == null) return;

        if(world.checkOnFlag()){
            currentState = GameState.CLEARED;
            clearTimer = 0f;
        }
    }

    private void updateViewportZoom(float width, float height) {
        viewport.setWorldSize(width, height);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    private void makeWorld() {
        LevelData data = LevelLibrary.get(level, this.WORLD_WIDTH);

        if (data.viewportSize.x == 0 || data.viewportSize.y == 0) {
            updateViewportZoom(this.WORLD_WIDTH, this.WORLD_HEIGHT);
        } else {
            updateViewportZoom(data.viewportSize.x, data.viewportSize.y);
        }
        world = new GameWorld(playerTexture, jumpTexture, coinTexture, blockTexture, flagTexture,
            bouncyTexture, gravityLowTexture, gravityNormalTexture,
            ballPotionTexture, ballTexture,
            this.WORLD_WIDTH, data);
    }
}

