// LevelLibrary.java
package io.jbnu.test;

public class LevelLibrary {

    public static LevelData get(int level, float worldWidth) {
        switch (level) {
            case 2:  return level2(worldWidth);
            case 3:  return level3(worldWidth);
            case 4:  return level4(worldWidth);
            case 1:
            default: return level1(worldWidth);
        }
    }

    private static LevelData level1(float w) {
        LevelData d = new LevelData(1)
            .spawn(0, 0)
            .flag(1600, 0)
            .gravity(-9.8f * 200f);

        // 블록 좌표
        d.addBlocks(new float[][] {
            {100, 0}, {200, 100}, {300, 200}, {1100, 0},
            {500, 0}, {700, 100}, {1100, 100}, {1100, 200}
        });

        // 코인 좌표
        d.addCoins(new float[][] {
            {200, 0}, {700, 0}, {1400, 100}, {1800, 0}
        });

        return d;
    }

    private static LevelData level2(float w) {
        LevelData d = new LevelData(2)
            .spawn(105, 0)
            .flag(1100, 500)
            .gravity(-9.8f * 200f);

        // 블록 좌표
        d.addBlocks(new float[][] {
            {0, 0}, {0, 100}, {0, 200}, {0, 300}, {0, 400}, {0, 500}, {0, 600},
            {100, 200}, {400, 300},
            {1000, 0}, {1000, 100}, {1000, 200}, {1000, 300},
            {1100, 0}, {1100, 100}, {1100, 200}, {1100, 300}, {1100, 400}
        });

        // 코인 좌표
        d.addCoins(new float[][] {
            {100, 300}, {400, 400}, {700, 500}, {1000, 400}
        });

        // BouncyObject 좌표
        d.addBouncyObjects(new float[][] {
            {300, 0}, {300, 600}
        });

        return d;
    }

    private static LevelData level3(float w) {
        LevelData d = new LevelData(3)
            .spawn(100, 600)
            .flag(800, 600)
            .gravity(-9.8f * 200f);

        // 블록 좌표
        d.addBlocks(new float[][] {
            {0, 0}, {0, 100}, {0, 200}, {0, 300}, {0, 400}, {0, 500}, {0, 600},
            {400, 0}, {200, 100}, {200, 200}, {300, 100}, {200, 400}, {200, 500}, {200, 600}, {400, 100},
            {0, 700}, {100, 700}, {200, 700}, {300, 700}, {400, 700}, {500, 700}, {600, 700}, {700, 700}
            , {800, 500}, {1100, 500}, {900, 500}, {1200, 500}, {1600, 500},
            {1600, 400}, {1600, 300}, {1600, 200}, {1600, 100}, {1600, 0},
        });

        // 코인 좌표
        d.addCoins(new float[][] {
            {300, 600}
        });

        // BouncyObject 좌표
        d.addBouncyObjects(new float[][] {
            {500, 0}, {600, 0}, {700, 0}, {700, 100},
            {1000, 100}, {1300, 100}, {1000, 100},
            {700, 500}, {1000, 500}, {1300, 500}, {1400, 500}, {1500, 500},
        });

        d.addGravityLowObjects(new float[][] {
            {300, 0}, {1500, 300}
        });

        d.addGravityNormalObjects(new float[][] {
            {300, 300}
        });

        return d;
    }

    private static LevelData level4(float w) {
        LevelData d = new LevelData(4)
            .spawn(100, 0)
            .flag(1400, 600)
            .gravity(-9.8f * 200f)
            .viewport(1600, 900);

        // 블록 좌표
        d.addBlocks(new float[][] {
            {0, 0}, {0, 100}, {0, 200}, {0, 300}, {0, 400}, {0, 500}, {0, 600}, {0, 700}
            , {200, 0}, {400, 100}, {700, 100}, {1100, 100}, {1500, 100}, {1900, 100},
            {1400, 500}, {1900, 500}
        });

        // 코인 좌표
        d.addCoins(new float[][] {
            {600, 300}, {1300, 300}, {1700, 300}
        });

        // BouncyObject 좌표
        d.addBouncyObjects(new float[][] {
            {2200, 100}
        });

        d.addGravityLowObjects(new float[][] {
            {2400, 500}
        });

        d.addBallPotions(new float[][] {
            {900, 300}
        });

        return d;
    }
}
