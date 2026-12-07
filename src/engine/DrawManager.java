package engine;

import entity.ShipType;
import entity.item.ChameleonHull;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import screen.Screen;
import hud.FloatingScoreHud;
import currency.PermanentUpgrade;
import currency.PlayerAssetsState;
import currency.ShopCatalog.Category;
import shop.ShopController.SaveStatus;
import shop.ShopProduct;
import records.Achievement;
import records.RecordsService;
import records.RunRecord;
import java.text.DateFormat;
import java.util.Date;
import entity.Entity;
import entity.Grenade;
import entity.GrenadeFragment;
import entity.item.AnnihilatorItem;
import entity.item.ClusterGrenadeItem;
import entity.Ship;
import entity.Bullet;
import vfx.Icon;
import vfx.RankBadge;
import vfx.ShipSprites;
import screen.GameModeScreen;

/**
 * Manages screen drawing.
 *
 * @author <a href="mailto:RobertoIA1987@gmail.com">Roberto Izquierdo Amo</a>
 *
 */
public final class DrawManager {
    private int getNormalGameOverTitleY(final Screen screen) {
        int regularHeight = fontRegularMetrics.getHeight();
        int bigHeight = fontBigMetrics.getHeight();

        int promptY = screen.getHeight() / 2 + regularHeight * 10;
        int titleToAccuracy = bigHeight + regularHeight * 8;

        return (promptY
                - fontRegularMetrics.getAscent()
                - titleToAccuracy
                - fontRegularMetrics.getDescent()
                + fontBigMetrics.getAscent()) / 2;
    }

    /**
     * Centers the complete achievement result block above the input prompt.
     *
     * @param screen
     *                    Screen to draw on.
     * @param isNewRecord
     *                    If the score is a new high score.
     * @param failedStage
     *                    Failed stage number, or zero when no stage failed.
     * @param achievementCount
     *                    Number of newly unlocked achievements.
     * @return Baseline for the game-over title.
     */
    private int getAchievementResultsTitleY(final Screen screen,
            final boolean isNewRecord, final int failedStage,
            final int achievementCount) {
        int spacing = fontRegularMetrics.getHeight();
        int lastLineOffset = 0;

        if (failedStage > 0)
            lastLineOffset += spacing;

        // Gap before the four result rows, including the increment after the
        // last row used by drawAchievementResults.
        lastLineOffset += spacing * 2;
        lastLineOffset += spacing * 4;

        if (isNewRecord) {
            // Gap before the three name-input rows and the increment after
            // that block.
            lastLineOffset += spacing;
            lastLineOffset += spacing * 3;
        }

        // Achievement heading followed by one row per unlocked achievement.
        lastLineOffset += spacing;
        lastLineOffset += spacing * achievementCount;

        int promptY = screen.getHeight() - spacing;
        int availableTop = spacing;
        int availableBottom = promptY - spacing * 2;
        int blockHeight = fontBigMetrics.getAscent() + lastLineOffset
                + fontRegularMetrics.getDescent();
        int availableHeight = availableBottom - availableTop;
        int blockTop = availableTop
                + Math.max(0, (availableHeight - blockHeight) / 2);

        return blockTop + fontBigMetrics.getAscent();
    }

    /** Singleton instance of the class. */
    private static DrawManager instance;
    /** Current frame. */
    private static Frame frame;
    /** FileManager instance. */
    private static FileManager fileManager;
    /** Application logger. */
    private static Logger logger;
    /** Graphics context. */
    private static Graphics graphics;
    /** Buffer Graphics. */
    private static Graphics backBufferGraphics;
    /** Buffer image. */
    private static BufferedImage backBuffer;
    /** Normal sized font. */
    private static Font fontRegular;
    /** Normal sized font properties. */
    private static FontMetrics fontRegularMetrics;
    /** Big sized font. */
    private static Font fontBig;
    /** Big sized font properties. */
    private static FontMetrics fontBigMetrics;

    /** Options of the settings menu, in order. */
    private static final String[] SETTINGS_MENU_OPTIONS = { "Audio", "Controls", "Gameplay", "Back" };
    /** Options of the gameplay settings menu, in order. */
    private static final String[] GAMEPLAY_SETTINGS_OPTIONS = { "Easy", "Normal", "Hard" };
    /** Width of the column holding the audio settings. */
    private static final int AUDIO_COLUMN_WIDTH = 200;
    /** Space between an audio option name and its volume bar. */
    private static final int AUDIO_BAR_GAP = 6;
    /** Height of the audio volume bars. */
    private static final int AUDIO_BAR_HEIGHT = 8;

    /** Sprite types mapped to their images. */
    private static Map<SpriteType, boolean[][]> spriteMap;

    /** Sprite types. */
    public static enum SpriteType {
        /** Player ship. */
        Ship,
        /** Destroyed player ship. */
        ShipDestroyed,
        /** Player bullet. */
        Bullet,
        /** Enemy bullet. */
        EnemyBullet,
        /** First enemy ship - first form. */
        EnemyShipA1,
        /** First enemy ship - second form. */
        EnemyShipA2,
        /** Second enemy ship - first form. */
        EnemyShipB1,
        /** Second enemy ship - second form. */
        EnemyShipB2,
        /** Third enemy ship - first form. */
        EnemyShipC1,
        /** Third enemy ship - second form. */
        EnemyShipC2,
        /** Bonus ship. */
        EnemyShipSpecial,
        /** Hyperfire falling power-up. */
        Hyperfire,
        /** Destroyed enemy ship. */
        Explosion,
        /** Falling hazard. */
        FallingObstacle
    };

    /**
     * Private constructor.
     */
    private DrawManager() {
        fileManager = Core.getFileManager();
        logger = Core.getLogger();
        logger.info("Started loading resources.");

        try {
            spriteMap = new LinkedHashMap<SpriteType, boolean[][]>();

            spriteMap.put(SpriteType.Ship, new boolean[13][8]);
            spriteMap.put(SpriteType.ShipDestroyed, new boolean[13][8]);
            spriteMap.put(SpriteType.Bullet, new boolean[3][5]);
            spriteMap.put(SpriteType.EnemyBullet, new boolean[3][5]);
            spriteMap.put(SpriteType.EnemyShipA1, new boolean[12][8]);
            spriteMap.put(SpriteType.EnemyShipA2, new boolean[12][8]);
            spriteMap.put(SpriteType.EnemyShipB1, new boolean[12][8]);
            spriteMap.put(SpriteType.EnemyShipB2, new boolean[12][8]);
            spriteMap.put(SpriteType.EnemyShipC1, new boolean[12][8]);
            spriteMap.put(SpriteType.EnemyShipC2, new boolean[12][8]);
            spriteMap.put(SpriteType.EnemyShipSpecial, new boolean[16][7]);
            spriteMap.put(SpriteType.Explosion, new boolean[13][7]);
            spriteMap.put(SpriteType.FallingObstacle, new boolean[13][7]);

            fileManager.loadSprite(spriteMap);
            logger.info("Finished loading the sprites.");

            // Hyperfire lightning bolt sprite (8 x 12 pixels), built in code
            // because it is not part of the graphics file.
            boolean[][] hyperfireSprite = new boolean[8][12];
            String[] lightning = {
                    "....##..",
                    "...###..",
                    "...##...",
                    "..###...",
                    "..##....",
                    ".######.",
                    "...##...",
                    "...##...",
                    "..##....",
                    "..##....",
                    ".##.....",
                    ".#......"
            };
            for (int y = 0; y < lightning.length; y++)
                for (int x = 0; x < lightning[y].length(); x++)
                    hyperfireSprite[x][y] = lightning[y].charAt(x) == '#';
            spriteMap.put(SpriteType.Hyperfire, hyperfireSprite);

            // Font loading.
            fontRegular = fileManager.loadFont(14f);
            fontBig = fileManager.loadFont(24f);
            logger.info("Finished loading the fonts.");

        } catch (IOException e) {
            logger.warning("Loading failed.");
        } catch (FontFormatException e) {
            logger.warning("Font formating failed.");
        }
    }

    /**
     * Returns shared instance of DrawManager.
     *
     * @return Shared instance of DrawManager.
     */
    protected static DrawManager getInstance() {
        if (instance == null)
            instance = new DrawManager();
        return instance;
    }

    /**
     * Sets the frame to draw the image on.
     *
     * @param currentFrame
     *                     Frame to draw on.
     */
    public void setFrame(final Frame currentFrame) {
        frame = currentFrame;
    }

    /**
     * Draws an entity, using the apropiate image.
     *
     * @param entity
     *                  Entity to be drawn.
     * @param positionX
     *                  Coordinates for the left side of the image.
     * @param positionY
     *                  Coordinates for the upper side of the image.
     */
    public void drawEntity(final Entity entity, final int positionX,
            final int positionY) {
        if (entity instanceof AnnihilatorItem) {
            drawFallingLaser(entity, positionX, positionY);
            return;
        }

        boolean[][] image = spriteMap.get(entity.getSpriteType());

        if (entity instanceof ChameleonHull) {
            image = ChameleonHull.getStarSprite();
        }

        if (entity instanceof Ship
                && entity.getSpriteType() == SpriteType.Ship) {
            image = ShipSprites.forType(((Ship) entity).getShipType());
        }

        if (entity instanceof Bullet
                && entity.getSpriteType() == SpriteType.Bullet) {
            drawPixels(ShipSprites.playerBullet(), positionX, positionY);
            return;
        }

        if (entity instanceof Bullet
                && entity.getSpriteType() == SpriteType.EnemyBullet) {
            drawPixels(ShipSprites.enemyBullet(), positionX, positionY);
            return;
        }

        if (entity instanceof Ship
                && ((Ship) entity).isChameleonHullActive()) {
            image = ChameleonHull.getBallSprite();
        }

        backBufferGraphics.setColor(entity.getColor());
        for (int i = 0; i < image.length; i++)
            for (int j = 0; j < image[i].length; j++)
                if (image[i][j])
                    backBufferGraphics.drawRect(positionX + i * 2, positionY
                            + j * 2, 1, 1);
    }

    /**
     * Draws multi-colored sprite pixels at the gameplay sprite scale.
     *
     * @param pixels
     *                  Pixel colors indexed [x][y]; null where empty.
     * @param positionX
     *                  Coordinates for the left side of the image.
     * @param positionY
     *                  Coordinates for the upper side of the image.
     */
    private void drawPixels(final Color[][] pixels, final int positionX,
            final int positionY) {
        for (int i = 0; i < pixels.length; i++)
            for (int j = 0; j < pixels[i].length; j++)
                if (pixels[i][j] != null) {
                    backBufferGraphics.setColor(pixels[i][j]);
                    backBufferGraphics.drawRect(positionX + i * 2,
                            positionY + j * 2, 1, 1);
                }
    }

    /**
     * For debugging purpouses, draws the canvas borders.
     *
     * @param screen
     *               Screen to draw in.
     */
    @SuppressWarnings("unused")
    private void drawBorders(final Screen screen) {
        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        backBufferGraphics.drawLine(0, 0, screen.getWidth() - 1, 0);
        backBufferGraphics.drawLine(0, 0, 0, screen.getHeight() - 1);
        backBufferGraphics.drawLine(screen.getWidth() - 1, 0,
                screen.getWidth() - 1, screen.getHeight() - 1);
        backBufferGraphics.drawLine(0, screen.getHeight() - 1,
                screen.getWidth() - 1, screen.getHeight() - 1);
    }

    /**
     * For debugging purpouses, draws a grid over the canvas.
     *
     * @param screen
     *               Screen to draw in.
     */
    @SuppressWarnings("unused")
    private void drawGrid(final Screen screen) {
        backBufferGraphics.setColor(GameColors.TEXT_DIM);
        for (int i = 0; i < screen.getHeight() - 1; i += 2)
            backBufferGraphics.drawLine(0, i, screen.getWidth() - 1, i);
        for (int j = 0; j < screen.getWidth() - 1; j += 2)
            backBufferGraphics.drawLine(j, 0, j, screen.getHeight() - 1);
    }

    /**
     * Draws current score on screen.
     *
     * @param screen
     *               Screen to draw on.
     * @param score
     *               Current score.
     */
    public void drawScore(final Screen screen, final int score) {
        backBufferGraphics.setFont(fontRegular);
        backBufferGraphics.setColor(GameColors.TEXT);
        String scoreString = String.format("%04d", score);

        int scoreX = screen.getWidth() - 60;
        drawIcon(Icon.SCORE, scoreX - Icon.SCORE.getWidth() * 2 - 6, 12, 2);
        backBufferGraphics.drawString(scoreString, scoreX, 25);
    }

    /** K, M, B, T, Q suffixes for shortened credits. */
    private static final String[] CREDIT_SUFFIXES = { "", "K", "M", "B", "T", "Q" };

    /**
     * Draws credits with a coin icon right-aligned just left of the score.
     * Up to 4 digits fit between the level label and the score.
     */
    public void drawCredits(final Screen screen, final long credits) {
        backBufferGraphics.setFont(fontRegular);
        backBufferGraphics.setColor(GameColors.TEXT);
        String text = shortenCredits(credits);
        // Ends 8px left of the score icon drawn by drawScore().
        int textX = screen.getWidth() - 60 - Icon.SCORE.getWidth() * 2 - 14
                - backBufferGraphics.getFontMetrics().stringWidth(text);
        drawIcon(Icon.COIN, textX - 4 - Icon.COIN.getWidth() * 2, 12, 2);
        backBufferGraphics.drawString(text, textX, 25);
    }

    /** 5+ digits become 12.3K or 123K, rounded down so it never shows more. */
    private static String shortenCredits(final long credits) {
        if (credits < 10000)
            return Long.toString(credits);
        long unit = 1;
        int suffix = 0;
        while (suffix < CREDIT_SUFFIXES.length - 1 && credits / unit >= 1000) {
            unit *= 1000;
            suffix++;
        }
        long whole = credits / unit;
        return whole + (whole < 100 ? "." + credits % unit / (unit / 10) : "")
                + CREDIT_SUFFIXES[suffix];
    }

    /**
     * Draws remaining lives as heart icons on screen.
     *
     * @param screen
     *               Screen to draw on.
     * @param lives
     *               Current lives.
     */
    public void drawLives(final Screen screen, final int lives) {
        drawLives(screen, lives, lives);
    }

    /**
     * Draws remaining lives as heart icons and lost lives as broken hearts.
     *
     * @param screen
     *                 Screen to draw on.
     * @param lives
     *                 Current lives.
     * @param maxLives
     *                 Lives the player started with.
     */
    public void drawLives(final Screen screen, final int lives,
            final int maxLives) {
        for (int i = 0; i < Math.max(lives, maxLives); i++)
            drawIcon(i < lives ? Icon.LIFE : Icon.LIFE_LOST,
                    20 + 22 * i, 12, 2);
    }

    /**
     * Draws a UI icon in its own colors.
     *
     * @param icon
     *                  Icon to draw.
     * @param positionX
     *                  Coordinates for the left side of the icon.
     * @param positionY
     *                  Coordinates for the upper side of the icon.
     * @param scale
     *                  Size in screen pixels of each icon pixel.
     */
    public void drawIcon(final Icon icon, final int positionX,
            final int positionY, final int scale) {
        drawIconPixels(icon, positionX, positionY, scale, null, false);
    }

    /**
     * Draws a UI icon in its own colors, darkened to show it is inactive.
     *
     * @param icon
     *                  Icon to draw.
     * @param positionX
     *                  Coordinates for the left side of the icon.
     * @param positionY
     *                  Coordinates for the upper side of the icon.
     * @param scale
     *                  Size in screen pixels of each icon pixel.
     */
    public void drawDimmedIcon(final Icon icon, final int positionX,
            final int positionY, final int scale) {
        drawIconPixels(icon, positionX, positionY, scale, null, true);
    }

    /**
     * Draws a UI icon in the given color.
     *
     * @param icon
     *                  Icon to draw.
     * @param positionX
     *                  Coordinates for the left side of the icon.
     * @param positionY
     *                  Coordinates for the upper side of the icon.
     * @param scale
     *                  Size in screen pixels of each icon pixel.
     * @param color
     *                  Color of the icon.
     */
    public void drawIcon(final Icon icon, final int positionX,
            final int positionY, final int scale, final Color color) {
        drawIconPixels(icon, positionX, positionY, scale, color, false);
    }

    private void drawIconPixels(final Icon icon, final int positionX,
            final int positionY, final int scale, final Color override,
            final boolean dimmed) {
        Color previous = backBufferGraphics.getColor();
        for (int i = 0; i < icon.getWidth(); i++)
            for (int j = 0; j < icon.getHeight(); j++) {
                Color color = icon.getColor(i, j);
                if (color == null)
                    continue;
                if (override != null)
                    color = override;
                if (dimmed)
                    color = new Color(color.getRed() / 2,
                            color.getGreen() / 2, color.getBlue() / 2);
                backBufferGraphics.setColor(color);
                backBufferGraphics.fillRect(positionX + i * scale,
                        positionY + j * scale, scale, scale);
            }
        backBufferGraphics.setColor(previous);
    }

    /**
     * Draws the pause overlay: a pause icon with a "Paused" label.
     *
     * @param screen
     *               Screen to draw on.
     */
    public void drawPaused(final Screen screen) {
        int scale = 4;
        drawIcon(Icon.PAUSE, screen.getWidth() / 2 - Icon.PAUSE.getWidth()
                * scale / 2, screen.getHeight() / 2 - 50, scale);
        backBufferGraphics.setColor(GameColors.TEXT);
        drawCenteredBigString(screen, "Paused", screen.getHeight() / 2 + 20);
    }

    /**
     * Draws an icon to the left of a centered menu label. The selected
     * option's icon is in full color and bobs; the others are dimmed.
     *
     * @param screen
     *                 Screen to draw on.
     * @param icon
     *                 Icon to draw.
     * @param label
     *                 Centered label the icon sits next to.
     * @param labelY
     *                 Baseline of the label.
     * @param selected
     *                 Whether the option is selected.
     */
    private void drawMenuIcon(final Screen screen, final Icon icon,
            final String label, final int labelY, final boolean selected) {
        int iconX = screen.getWidth() / 2
                - fontRegularMetrics.stringWidth(label) / 2
                - icon.getWidth() * 2 - 8;
        int iconY = labelY - 5 - icon.getHeight();
        if (selected)
            drawIcon(icon, iconX, iconY + (int) Math.round(
                    Math.sin(System.currentTimeMillis() / 150.0) * 2), 2);
        else
            drawDimmedIcon(icon, iconX, iconY, 2);
    }

    /**
     * Draws a grid of pixel colors.
     *
     * @param pixels
     *                  Pixel colors indexed [x][y]; null where empty.
     * @param positionX
     *                  Coordinates for the left side of the grid.
     * @param positionY
     *                  Coordinates for the upper side of the grid.
     * @param scale
     *                  Size in screen pixels of each grid pixel.
     */
    private void drawColorGrid(final Color[][] pixels, final int positionX,
            final int positionY, final int scale) {
        Color previous = backBufferGraphics.getColor();
        for (int i = 0; i < pixels.length; i++)
            for (int j = 0; j < pixels[i].length; j++)
                if (pixels[i][j] != null) {
                    backBufferGraphics.setColor(pixels[i][j]);
                    backBufferGraphics.fillRect(positionX + i * scale,
                            positionY + j * scale, scale, scale);
                }
        backBufferGraphics.setColor(previous);
    }

    /**
     * Draws current level progress on screen.
     *
     * @param screen
     *                    Screen to draw on.
     * @param level
     *                    Current level.
     * @param totalLevels
     *                    Total number of levels.
     */
    public void drawLevel(final Screen screen, final int level,
            final int totalLevels) {
        backBufferGraphics.setFont(fontRegular);
        backBufferGraphics.setColor(GameColors.TEXT);

        String levelString = "LEVEL " + level + "/" + totalLevels;
        int textWidth = backBufferGraphics.getFontMetrics().stringWidth(levelString);
        int levelX = (screen.getWidth() - textWidth) / 2;

        backBufferGraphics.drawString(levelString, levelX, 25);
    }

    /**
     * Draws a thick line from side to side of the screen.
     *
     * @param screen
     *                  Screen to draw on.
     * @param positionY
     *                  Y coordinate of the line.
     */
    public void drawHorizontalLine(final Screen screen, final int positionY) {
        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        backBufferGraphics.drawLine(0, positionY, screen.getWidth(), positionY);
        backBufferGraphics.drawLine(0, positionY + 1, screen.getWidth(),
                positionY + 1);
    }

    /**
     * Draws the Orbital Annihilator: a growing energy charge on the ship's
     * nose while charging, then a full vertical beam going up from the ship.
     */
    public void drawOrbitalAnnihilator(final Ship ship, final int beamWidth,
            final int topY, final boolean firing, final float chargeProgress) {
        int centerX = ship.getPositionX() + ship.getWidth() / 2;
        int startY = ship.getPositionY();
        int beamX = centerX - beamWidth / 2;

        if (firing) {
            backBufferGraphics.setColor(new Color(255, 0, 0, 120));
            backBufferGraphics.fillRect(beamX - 4, topY, beamWidth + 8, startY - topY);

            backBufferGraphics.setColor(Color.RED);
            backBufferGraphics.fillRect(beamX, topY, beamWidth, startY - topY);

            backBufferGraphics.setColor(GameColors.TEXT);
            backBufferGraphics.fillRect(centerX - beamWidth / 4, topY, beamWidth / 2, startY - topY);
        } else {
            backBufferGraphics.setColor(new Color(255, 0, 0, 90));
            backBufferGraphics.fillRect(centerX - 1, topY, 2, startY - topY);

            int radius = 2 + (int) (chargeProgress * beamWidth / 2);
            boolean flicker = ((int) (chargeProgress * 20)) % 2 == 0;

            backBufferGraphics.setColor(flicker ? GameColors.TEXT : Color.RED);
            backBufferGraphics.fillOval(centerX - radius, startY - radius, radius * 2, radius * 2);
        }
    }

    /**
     * Draws the Orbital Annihilator recharge gauge under the score.
     *
     * @param screen
     *                 Screen to draw on.
     * @param progress
     *                 Recharge progress between 0 and 1.
     */
    public void drawAnnihilatorGauge(final Screen screen, final float progress) {
        int barWidth = 80;
        int barX = screen.getWidth() - barWidth - 20;
        int barY = 29;

        backBufferGraphics.setColor(GameColors.UI_PANEL);
        backBufferGraphics.fillRect(barX, barY, barWidth, 6);

        backBufferGraphics.setColor(progress >= 1f ? GameColors.HIGHLIGHT : Color.red);
        backBufferGraphics.fillRect(barX, barY, (int) (barWidth * progress), 6);
    }

    /**
     * Draws game title.
     *
     * @param screen
     *               Screen to draw on.
     */
    public void drawTitle(final Screen screen) {

    String titleString = "FRENCHIES SPACE INVADERS";
    String instructionsString =
            "W/S OR ARROWS TO MOVE   -   SPACE TO SELECT";

    long time = System.currentTimeMillis();

    int logoY = 40;
    int titleY = 155;
    int instructionsY = 205;

    /*
     * Vaisseau
     */
    int scale = 4;

    int shipX =
            screen.getWidth() / 2
                    - Icon.TITLE_SHIP.getWidth()
                    * scale / 2;

    int shipY =
            logoY
                    + (int)Math.round(
                    Math.sin(time / 400.0) * 3);

    drawIcon(
            Icon.TITLE_SHIP,
            shipX,
            shipY,
            scale);

    drawIcon(
            (time / 90) % 2 == 0
                    ? Icon.TITLE_FLAME_LONG
                    : Icon.TITLE_FLAME_SHORT,
            shipX,
            shipY + Icon.TITLE_SHIP.getHeight() * scale,
            scale);

    /*
     * Glow
     */
    backBufferGraphics.setColor(GameColors.ENEMY_B);

    drawCenteredBigString(
            screen,
            titleString,
            titleY - 1);

    drawCenteredBigString(
            screen,
            titleString,
            titleY + 1);

    /*
     * Titre principal
     */
    backBufferGraphics.setColor(GameColors.HIGHLIGHT);

    drawCenteredBigString(
            screen,
            titleString,
            titleY);

    /*
     * Ligne décorative
     */
    backBufferGraphics.setColor(GameColors.HIGHLIGHT);

    drawCenteredRegularString(
            screen,
            "================================",
            titleY + 25);

    /*
     * Aide utilisateur
     */
    backBufferGraphics.setColor(
            GameColors.TEXT_DIM);

    drawCenteredRegularString(
            screen,
            instructionsString,
            instructionsY);
}

    /**
     * Draws game results.
     *
     * @param screen
     *                       Screen to draw on.
     * @param score
     *                       Score obtained.
     * @param livesRemaining
     *                       Lives remaining when finished.
     * @param shipsDestroyed
     *                       Total ships destroyed.
     * @param accuracy
     *                       Total accuracy.
     * @param isNewRecord
     *                       If the score is a new high score.
     */
    public void drawResults(
        final Screen screen,
        final int score,
        final int livesRemaining,
        final int shipsDestroyed,
        final float accuracy,
        final boolean isNewRecord) {

    int startY = 180;
    int spacing = 35;

    backBufferGraphics.setColor(
            GameColors.TEXT);

    drawCenteredRegularString(
            screen,
            "SCORE ............ " + score,
            startY);

    drawCenteredRegularString(
            screen,
            "LIVES ............ " + livesRemaining,
            startY + spacing);

    drawCenteredRegularString(
            screen,
            "ENEMIES .......... " + shipsDestroyed,
            startY + spacing * 2);

    drawCenteredRegularString(
            screen,
            String.format(
                    "ACCURACY ......... %.2f%%",
                    accuracy * 100),
            startY + spacing * 3);
}
    /**
     * Draws basic content of game over screen.
     *
     * @param screen
     *                     Screen to draw on.
     * @param acceptsInput
     *                     If the screen accepts input.
     * @param isNewRecord
     *                     If the score is a new high score.
     * @param gameCleared
     *                     If the game was cleared successfully.
     */
    public void drawGameOver(
        final Screen screen,
        final boolean acceptsInput,
        final boolean isNewRecord,
        final boolean gameCleared) {

    String title =
            gameCleared
                    ? "MISSION COMPLETE"
                    : "GAME OVER";

    drawScreenHeader(
            screen,
            title,
            "MISSION REPORT");

    backBufferGraphics.setColor(
            acceptsInput
                    ? GameColors.HIGHLIGHT
                    : GameColors.TEXT_DIM);

    drawCenteredRegularString(
            screen,
            "SPACE = RETRY | ESC = MENU",
            screen.getHeight() - 25);
}

    /**
     * Draws which stage was failed, right below the game over title.
     *
     * @param screen
     *                    Screen to draw on.
     * @param stage
     *                    Number of the stage that was failed.
     * @param isNewRecord
     *                    If the score is a new high score (changes the layout).
     */
    public void drawStageFailed(
        final Screen screen,
        final int stage,
        final boolean isNewRecord) {

    backBufferGraphics.setColor(
            Color.ORANGE);

    drawCenteredRegularString(
            screen,
            "FAILED AT STAGE " + stage,
            130);
}
    /** Draws the game mode as one more row of the results list. */
    public void drawModeLabel(
        final Screen screen,
        final String modeLabel,
        final boolean isNewRecord) {

    backBufferGraphics.setColor(
            GameColors.TEXT_DIM);

    drawCenteredRegularString(
            screen,
            "MODE : " + modeLabel.toUpperCase(),
            350);
}   

    /**
     * Draws high score screen title and instructions.
     *
     * @param screen
     *               Screen to draw on.
     */
    public void drawHighScoreMenu(final Screen screen) {
        String highScoreString = "High Scores";
        String instructionsString = "Press Space to return";

        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        drawCenteredBigString(screen, highScoreString, screen.getHeight() / 8);

        backBufferGraphics.setColor(GameColors.TEXT_DIM);
        drawCenteredRegularString(screen, instructionsString,
                screen.getHeight() / 5);
    }

    /**
     * Draws high scores.
     *
     * @param screen
     *                   Screen to draw on.
     * @param highScores
     *                   List of high scores.
     */
    public void drawHighScores(final Screen screen,
            final List<Score> highScores) {
        backBufferGraphics.setColor(GameColors.TEXT);
        int i = 0;
        String scoreString = "";

        for (Score score : highScores) {
            scoreString = String.format("%s        %04d", score.getName(),
                    score.getScore());
            int rowY = screen.getHeight() / 4
                    + fontRegularMetrics.getHeight() * (i + 1) * 2;
            drawCenteredRegularString(screen, scoreString, rowY);
            drawColorGrid(RankBadge.forRank(i + 1), screen.getWidth() / 2
                    - fontRegularMetrics.stringWidth(scoreString) / 2
                    - RankBadge.WIDTH * 2 - 12,
                    rowY - 5 - RankBadge.HEIGHT - 4, 2);
            i++;
        }
    }

    /**
     * Draws a centered string on regular font.
     *
     * @param screen
     *               Screen to draw on.
     * @param string
     *               String to draw.
     * @param height
     *               Height of the drawing.
     */
    public void drawCenteredRegularString(final Screen screen,
            final String string, final int height) {
        backBufferGraphics.setFont(fontRegular);
        backBufferGraphics.drawString(string, screen.getWidth() / 2
                - fontRegularMetrics.stringWidth(string) / 2, height);
    }

    /**
     * Draws a centered string on big font.
     *
     * @param screen
     *               Screen to draw on.
     * @param string
     *               String to draw.
     * @param height
     *               Height of the drawing.
     */
    public void drawCenteredBigString(final Screen screen, final String string,
            final int height) {
        backBufferGraphics.setFont(fontBig);
        backBufferGraphics.drawString(string, screen.getWidth() / 2
                - fontBigMetrics.stringWidth(string) / 2, height);
    }

    /**
     * Countdown to game start.
     *
     * @param screen
     *                  Screen to draw on.
     * @param level
     *                  Level number.
     * @param number
     *                  Countdown number.
     * @param bonusLife
     *                  Checks if a bonus life is received.
     */
    public void drawCountDown(final Screen screen, final int level,
            final int number, final boolean bonusLife) {
        String title = "Level " + level;
        if (bonusLife)
            title += " - Bonus life!";

        drawCountDown(screen, title, number);
    }

    /**
     * Draws the countdown with the given title.
     *
     * @param screen
     *               Screen to draw on.
     * @param title
     *               Title shown before the countdown numbers.
     * @param number
     *               Countdown number.
     */
    public void drawCountDown(final Screen screen, final String title,
            final int number) {
        int rectWidth = screen.getWidth();
        int rectHeight = screen.getHeight() / 6;

        backBufferGraphics.setColor(GameColors.BACKGROUND);
        backBufferGraphics.fillRect(0,
                screen.getHeight() / 2 - rectHeight / 2,
                rectWidth, rectHeight);
        backBufferGraphics.setColor(GameColors.HIGHLIGHT);

        if (number >= 4)
            drawCenteredBigString(screen, title,
                    screen.getHeight() / 2 + fontBigMetrics.getHeight() / 3);
        else if (number != 0)
            drawCenteredBigString(screen, Integer.toString(number),
                    screen.getHeight() / 2 + fontBigMetrics.getHeight() / 3);
        else
            drawCenteredBigString(screen, "GO!",
                    screen.getHeight() / 2 + fontBigMetrics.getHeight() / 3);
    }

    /** Draws the shop cards and purchase/save feedback. */
    public void drawShop(
        final Screen screen,
        final List<ShopProduct> upgrades,
        final List<ShopProduct> unlocks,
        final PlayerAssetsState assets,
        final int section,
        final int upgradeIndex,
        final int unlockIndex,
        final int actionIndex,
        final String feedback,
        final boolean purchaseSucceeded,
        final SaveStatus saveStatus) {

    int width = screen.getWidth();
    int height = screen.getHeight();

    /*
     * TITLE
     */

    backBufferGraphics.setColor(GameColors.HIGHLIGHT);

    drawCenteredBigString(
            screen,
            "SHOP",
            50);

    backBufferGraphics.setColor(
            GameColors.TEXT_DIM);

    drawCenteredRegularString(
            screen,
            "UPGRADES & UNLOCKS",
            75);

    /*
     * CREDITS
     */

    String credits =
            Integer.toString(
                    assets.getBalance());

    backBufferGraphics.setColor(
            GameColors.TEXT);

int creditsY = 100;

backBufferGraphics.setColor(
        GameColors.TEXT);

drawCenteredRegularString(
        screen,
        credits,
        creditsY);

drawIcon(
        Icon.COIN,
        screen.getWidth() / 2
                - fontRegularMetrics.stringWidth(credits) / 2
                - 18,
        creditsY - 13,
        2);

    /*
     * PRODUCT CARDS
     */

    int cardSize = Math.max(
        76,
        Math.min(
                120,
                Math.min(
                        (width - 80) / 3,
                        (height - 248) / 2)));

    drawShopShelf(
            screen,
            upgrades,
            assets,
            "UPGRADES",
            "NO UPGRADES AVAILABLE",
            140,
            cardSize,
            upgradeIndex,
            section == 0);

    drawShopShelf(
            screen,
            unlocks,
            assets,
            "UNLOCKS",
            "NO UNLOCKS AVAILABLE",
            190 + cardSize,
            cardSize,
            unlockIndex,
            section == 1);

    /*
     * ACTIONS
     */

    int actionsY = 450;

    drawShopText(
            "BACK (ESC)",
            31,
            actionsY,
            12,
            section == 2 && actionIndex == 0
                    ? GameColors.HIGHLIGHT
                    : GameColors.TEXT,
            120);

    if (saveStatus == SaveStatus.FAILED) {

        drawShopText(
                "RETRY SAVE (R)",
                width / 2,
                actionsY,
                12,
                section == 2 && actionIndex == 1
                        ? GameColors.HIGHLIGHT
                        : GameColors.TEXT,
                width / 2 - 24);
    }

    /*
     * FEEDBACK
     */

    backBufferGraphics.setColor(
            purchaseSucceeded
                    ? GameColors.HIGHLIGHT
                    : Color.ORANGE);

    drawShopCentered(
            screen,
            feedback,
            height - 65);

    String saveMessage =
            saveStatus == SaveStatus.FAILED
                    ? "SAVE FAILED"
                    : saveStatus == SaveStatus.SAVED
                    ? "PROGRESS SAVED"
                    : "";

    backBufferGraphics.setColor(
            saveStatus == SaveStatus.FAILED
                    ? Color.ORANGE
                    : GameColors.TEXT_DIM);

    drawShopCentered(
            screen,
            saveMessage,
            height - 45);

    /*
     * CONTROLS
     */

    backBufferGraphics.setColor(
            GameColors.TEXT_DIM);

    drawShopCentered(
    screen,
    "ARROWS TO NAVIGATE  |  SPACE TO BUY",
    height - 25);
}
public void drawScreenHeader(
        final Screen screen,
        final String title,
        final String subtitle) {

    backBufferGraphics.setColor(GameColors.HIGHLIGHT);

    drawCenteredBigString(
            screen,
            title,
            55);

    backBufferGraphics.setColor(
            GameColors.TEXT_DIM);

    drawCenteredRegularString(
            screen,
            subtitle,
            80);

    backBufferGraphics.setColor(
            GameColors.HIGHLIGHT);

    drawCenteredRegularString(
            screen,
            "========================",
            95);
}
    private void drawShopShelf(Screen screen, List<ShopProduct> products, PlayerAssetsState assets,
            String heading, String emptyText, int top, int size, int index, boolean active) {
        int width = screen.getWidth();
        drawShopText(heading, 31, top - 12, 12, active ? GameColors.HIGHLIGHT : GameColors.TEXT, width - 110);
        String count = products.isEmpty() ? "0 / 0" : (index + 1) + " / " + products.size();
        drawShopText(count, width - 55, top - 12, 10, GameColors.TEXT_DIM, 52);
        if (products.isEmpty()) {
            backBufferGraphics.setColor(GameColors.UI_PANEL);
            backBufferGraphics.drawRect(31, top, width - 63, size);
            backBufferGraphics.setColor(GameColors.TEXT_DIM);
            drawShopCentered(screen, emptyText, top + size / 2);
            return;
        }

        int first = index / 3 * 3;
        int end = Math.min(products.size(), first + 3);
        int rowWidth = (end - first) * size + (end - first - 1) * 10;
        int startX = (width - rowWidth) / 2;
        for (int productIndex = first; productIndex < end; productIndex++) {
            drawShopCard(products.get(productIndex), assets,
                    startX + (productIndex - first) * (size + 10), top, size,
                    active && productIndex == index);
        }
        if (products.size() > 1) {
            int cy = top + size / 2;
            backBufferGraphics.setColor(active ? GameColors.HIGHLIGHT : GameColors.TEXT_DIM);
            backBufferGraphics.fillPolygon(new int[] { 12, 18, 18 }, new int[] { cy, cy - 5, cy + 5 }, 3);
            backBufferGraphics.fillPolygon(new int[] { width - 13, width - 19, width - 19 },
                    new int[] { cy, cy - 5, cy + 5 }, 3);
        }
    }

   private void drawShopCard(
        ShopProduct product,
        PlayerAssetsState assets,
        int x,
        int y,
        int size,
        boolean selected) {

    /*
     * Fond de la carte
     */
    backBufferGraphics.setColor(
            GameColors.UI_PANEL);

    backBufferGraphics.fillRect(
            x + 1,
            y + 1,
            size - 2,
            size - 2);

    /*
     * Bordure
     */
    backBufferGraphics.setColor(
            selected
                    ? GameColors.HIGHLIGHT
                    : GameColors.TEXT_DIM);

    backBufferGraphics.drawRect(
            x,
            y,
            size,
            size);

    boolean owned =
            assets.getUnlockedContentIds()
                    .contains(product.getId());

    boolean available =
            product.isAvailableByDefault();

    /*
     * Badge
     */
    String badge =
            available
                    ? "AVAILABLE"
                    : owned
                    ? "OWNED"
                    : "";

    drawShopText(
            badge,
            x + 7,
            y + 12,
            9,
            GameColors.TEXT_DIM,
            size - 14);

    /*
     * Icône
     */
    drawShopProductIcon(
            product,
            x + size / 2,
            y + 18);

    /*
     * Nom
     */
    drawShopText(
            product.getName(),
            x + 9,
            y + 55,
            11,
            selected
                    ? GameColors.HIGHLIGHT
                    : GameColors.TEXT,
            size - 18);

    /*
     * Description
     */
    drawShopDescription(
            product.getDescription(),
            x + 9,
            y + 72,
            size - 18);

    /*
     * Ligne de séparation
     */
    backBufferGraphics.setColor(
            GameColors.TEXT_DIM);

    backBufferGraphics.drawLine(
            x + 9,
            y + size - 25,
            x + size - 9,
            y + size - 25);

    /*
     * Prix
     */
    String price =
            available || owned
                    ? "UNLOCKED"
                    : product.getPrice() + " C";

    drawShopText(
            price,
            x + 9,
            y + size - 9,
            11,
            available || owned
                    ? GameColors.TEXT_DIM
                    : GameColors.TEXT,
            size - 18);
}

    private void drawShopProductIcon(ShopProduct product, int centerX, int y) {
        if (product.getShipType() != null) {
            boolean[][] sprite = ShipSprites.forType(product.getShipType());
            backBufferGraphics.setColor(GameColors.TEXT);
            for (int x = 0; x < sprite.length; x++) {
                for (int row = 0; row < sprite[x].length; row++) {
                    if (sprite[x][row]) {
                        backBufferGraphics.fillRect(centerX - sprite.length + x * 2, y + 8 + row * 2, 2, 2);
                    }
                }
            }
            return;
        }
        PermanentUpgrade upgrade = PermanentUpgrade.forProduct(product.getId());
        if (upgrade == null) {
            drawShopCategoryIcon(product.getCategory() == Category.UNLOCKABLE, centerX - 10, y + 2);
            return;
        }
        Icon icon = switch (upgrade) {
        case HULL -> Icon.UPGRADE_HULL;
        case ENGINE -> Icon.UPGRADE_ENGINE;
        case RELOADER -> Icon.UPGRADE_RELOADER;
        };
        drawIcon(icon, centerX - icon.getWidth(), y, 2);
    }

    /** Neutral placeholders until content owners supply agreed product artwork. */
    private void drawShopCategoryIcon(boolean permanent, int x, int y) {
        if (permanent) {
            backBufferGraphics.drawRect(x + 5, y, 10, 9);
            backBufferGraphics.fillRect(x, y + 8, 21, 15);
            backBufferGraphics.setColor(Color.BLACK);
            backBufferGraphics.fillRect(x + 9, y + 12, 3, 7);
        } else {
            backBufferGraphics.drawRect(x, y + 3, 20, 19);
            backBufferGraphics.drawRect(x + 1, y + 4, 18, 17);
            backBufferGraphics.drawLine(x + 1, y + 9, x + 19, y + 9);
            backBufferGraphics.drawRect(x + 7, y + 1, 6, 4);
        }
    }

    private void drawShopDescription(String description, int x, int y, int width) {
        backBufferGraphics.setFont(fontRegular.deriveFont(10f));
        backBufferGraphics.setColor(GameColors.TEXT_DIM);
        FontMetrics metrics = backBufferGraphics.getFontMetrics();
        String remaining = description.trim();
        for (int line = 0; line < 2 && !remaining.isEmpty(); line++) {
            String text = remaining;
            if (line == 0 && metrics.stringWidth(text) > width) {
                int end = text.length();
                while (end > 1 && metrics.stringWidth(text.substring(0, end)) > width)
                    end--;
                int space = text.lastIndexOf(' ', end);
                if (space > 0)
                    end = space;
                text = remaining.substring(0, end);
                remaining = remaining.substring(end).trim();
            } else {
                remaining = "";
            }
            drawShopLabel(text, x, y + line * 12, width);
        }
    }

    private void drawShopText(String text, int x, int y, int size, Color color, int width) {
        backBufferGraphics.setFont(fontRegular.deriveFont((float) size));
        backBufferGraphics.setColor(color);
        drawShopLabel(text, x, y, width);
    }

    private void drawShopCentered(final Screen screen, final String text, final int y) {
        Font fitted = fontRegular.deriveFont(11f);
        while (fitted.getSize() > 9
                && backBufferGraphics.getFontMetrics(fitted).stringWidth(text) > screen.getWidth() - 32) {
            fitted = fitted.deriveFont((float) fitted.getSize() - 1);
        }
        backBufferGraphics.setFont(fitted);
        int x = Math.max(16, (screen.getWidth() - backBufferGraphics.getFontMetrics().stringWidth(text)) / 2);
        drawShopLabel(text, x, y, screen.getWidth() - x - 16);
    }

    private void drawShopLabel(final String text, final int x, final int y, final int maxWidth) {
        String label = text;
        FontMetrics metrics = backBufferGraphics.getFontMetrics();
        if (metrics.stringWidth(label) > maxWidth) {
            while (!label.isEmpty() && metrics.stringWidth(label + "...") > maxWidth) {
                label = label.substring(0, label.length() - 1);
            }
            label += "...";
        }
        backBufferGraphics.drawString(label, x, y);
    }
public void drawSettingsMenu(
        final Screen screen,
        final int selectedOption) {

    String[] options = SETTINGS_MENU_OPTIONS;

    drawScreenHeader(
            screen,
            "SETTINGS",
            "CONFIGURE YOUR GAME");

    int firstY = 240;
    int spacing = 55;

    for (int i = 0; i < options.length; i++) {

        boolean selected = i == selectedOption;

        backBufferGraphics.setColor(
                selected
                        ? GameColors.HIGHLIGHT
                        : GameColors.TEXT);

        drawCenteredRegularString(
                screen,
                selected
                        ? "> " + options[i].toUpperCase()
                        : options[i].toUpperCase(),
                firstY + i * spacing);
    }

    backBufferGraphics.setColor(
            GameColors.TEXT_DIM);

    drawCenteredRegularString(
            screen,
            "ARROWS TO NAVIGATE | SPACE TO SELECT",
            screen.getHeight() - 25);
}

   public void drawControlsSettings(
        final Screen screen,
        final int selectedOption,
        final boolean waitingForKey) {

    String[] labels =
            getControlsSettingsLabels(
                    selectedOption,
                    waitingForKey);

    drawScreenHeader(
            screen,
            "CONTROLS",
            "CUSTOMIZE YOUR INPUTS");

    int firstY = 220;
    int spacing = 50;

    for (int i = 0; i < labels.length; i++) {

        backBufferGraphics.setColor(
                i == selectedOption
                        ? GameColors.HIGHLIGHT
                        : GameColors.TEXT);

        drawCenteredRegularString(
                screen,
                labels[i],
                firstY + i * spacing);
    }

    backBufferGraphics.setColor(
            GameColors.TEXT_DIM);

    drawCenteredRegularString(
            screen,
            waitingForKey
                    ? "PRESS A KEY | ESC TO CANCEL"
                    : "ARROWS TO NAVIGATE | SPACE TO CHANGE",
            screen.getHeight() - 25);
}


    public void drawGameplaySettings(
        final Screen screen,
        final int selectedOption) {

    String[] options =
            GAMEPLAY_SETTINGS_OPTIONS;

    drawScreenHeader(
            screen,
            "GAMEPLAY",
            "SELECT DIFFICULTY");

    int firstY = 240;
    int spacing = 55;

    for (int i = 0; i < options.length; i++) {

        boolean selected =
                i == selectedOption;

        backBufferGraphics.setColor(
                selected
                        ? GameColors.HIGHLIGHT
                        : GameColors.TEXT);

        drawCenteredRegularString(
                screen,
                selected
                        ? "> " + options[i].toUpperCase()
                        : options[i].toUpperCase(),
                firstY + i * spacing);
    }

    backBufferGraphics.setColor(
            GameColors.TEXT_DIM);

    drawCenteredRegularString(
            screen,
            "ARROWS TO NAVIGATE | SPACE TO SELECT",
            screen.getHeight() - 25);
}
    /**
     * Draws the audio settings screen.
     *
     * @param screen
     *                  Screen to draw on.
     * @param option
     *                  Option selected.
     * @param bgmVolume
     *                  Current BGM volume, from 0 to 100.
     * @param sfxVolume
     *                  Current SFX volume, from 0 to 100.
     * @param muted
     *                  If the audio is muted.
     */
    public void drawAudioSettings(final Screen screen, final int option,
            final int bgmVolume, final int sfxVolume, final boolean muted) {
        drawScreenHeader(
        screen,
        "AUDIO",
        "SOUND CONFIGURATION");
        // In the order of the options: BGM volume, SFX volume, mute.
        String[] optionStrings = { "BGM Volume", "SFX Volume", "Mute" };
        // Values shown on the right side of each option.
        String[] valueStrings = { Integer.toString(bgmVolume),
                Integer.toString(sfxVolume), muted ? "ON" : "OFF" };
        // Volumes shown as bars. Only the volume options have a bar.
        int[] barVolumes = { bgmVolume, sfxVolume };

        // Centered column that holds the option names, values, and bars.
        int columnWidth = AUDIO_COLUMN_WIDTH;
        int columnLeft = screen.getWidth() / 2 - columnWidth / 2;
        // Vertical position of the first option and the space between options.
        int firstOptionY = 180;
        int optionSpacing = fontRegularMetrics.getHeight() * 4;
        // Mute is the last option.
        int muteIndex = optionStrings.length - 1;
        // Space taken by the widest value, so the brackets do not move.
        int valueRight = columnLeft + columnWidth;
        int valueLeft = valueRight - fontRegularMetrics.stringWidth("< 100 >");
        int valueCenter = (valueLeft + valueRight) / 2;
        // Volume bars are drawn right below the volume names.
        int barGap = AUDIO_BAR_GAP;
        int barHeight = AUDIO_BAR_HEIGHT;

        // Title.
        drawScreenHeader(
        screen,
        "AUDIO SETTINGS",
        "CONFIGURE SOUND");

        // Options, one row each.
        backBufferGraphics.setFont(fontRegular);
        for (int i = 0; i < optionStrings.length; i++) {
            // The selected option is green and the others are white.
            if (i == option)
                backBufferGraphics.setColor(GameColors.HIGHLIGHT);
            else
                backBufferGraphics.setColor(GameColors.TEXT);
            // Option name on the left edge of the column.
            backBufferGraphics.drawString(optionStrings[i], columnLeft,
                    firstOptionY + optionSpacing * i);
            // Value centered in the value space.
            backBufferGraphics.drawString(valueStrings[i], valueCenter
                    - fontRegularMetrics.stringWidth(valueStrings[i]) / 2,
                    firstOptionY + optionSpacing * i);
            // Brackets at fixed positions around the volume values, to show
            // that they can be changed with Left and Right.
            if (i != muteIndex) {
                backBufferGraphics.drawString("<", valueLeft,
                        firstOptionY + optionSpacing * i);
                backBufferGraphics.drawString(">", valueRight
                        - fontRegularMetrics.stringWidth(">"),
                        firstOptionY + optionSpacing * i);
            }
            // Strike through the volume numbers while muted.
            if (muted && i != muteIndex) {
                int numberWidth = fontRegularMetrics
                        .stringWidth(valueStrings[i]);
                backBufferGraphics.fillRect(valueCenter - numberWidth / 2 - 2,
                        firstOptionY + optionSpacing * i
                                - fontRegularMetrics.getAscent() / 2,
                        numberWidth + 4, 2);
            }
            // Volume bar below the volume names, gray while muted.
            if (i < barVolumes.length) {
                Color barColor;
                if (muted)
                    barColor = GameColors.TEXT_DIM;
                else if (i == option)
                    barColor = GameColors.HIGHLIGHT;
                else
                    barColor = GameColors.TEXT;
                drawVolumeBar(columnLeft,
                        firstOptionY + optionSpacing * i + barGap,
                        columnWidth, barHeight, barVolumes[i], barColor);
            }
        }

        // Return instruction near the bottom.
        backBufferGraphics.setColor(
        GameColors.TEXT_DIM);

        drawCenteredRegularString(
            screen,
            "ARROWS CHANGE VOLUME | M TO MUTE | ESC TO RETURN",
            screen.getHeight() - 25);
    }

    /**
     * Draws a horizontal volume bar.
     * The whole bar is drawn in dark gray, and the part up to the volume is
     * filled with the given color.
     *
     * @param positionX
     *                  Left edge of the bar.
     * @param positionY
     *                  Top edge of the bar.
     * @param width
     *                  Width of the bar at volume 100.
     * @param height
     *                  Height of the bar.
     * @param volume
     *                  Volume to show, from 0 to 100.
     * @param color
     *                  Color of the filled part.
     */
    private void drawVolumeBar(final int positionX, final int positionY,
            final int width, final int height, final int volume,
            final Color color) {
        backBufferGraphics.setColor(GameColors.UI_PANEL);
        backBufferGraphics.fillRect(positionX, positionY, width, height);

        backBufferGraphics.setColor(color);
        backBufferGraphics.fillRect(positionX, positionY,
                width * volume / 100, height);
    }

    /**
     * Draws the Orbital Annihilator item as a short laser bolt that falls:
     * the tail fades out at the top, and a bright pointed head blinks at the
     * front (bottom).
     *
     * @param entity
     *                  Item to be drawn.
     * @param positionX
     *                  Coordinates for the left side of the item.
     * @param positionY
     *                  Coordinates for the upper side of the item.
     */
    private void drawFallingLaser(final Entity entity, final int positionX,
            final int positionY) {
        int w = entity.getWidth();
        int h = entity.getHeight();
        boolean blink = (System.currentTimeMillis() / 150) % 2 == 0;

        // Body: red beam with a white core, more opaque towards the head.
        int slices = h / 2;
        for (int i = 0; i < slices; i++) {
            int y = positionY + i * 2;
            int alpha = 60 + (int) (195.0 * i / slices);

            backBufferGraphics.setColor(new Color(255, 0, 0, alpha / 3));
            backBufferGraphics.fillRect(positionX, y, w, 2);

            backBufferGraphics.setColor(new Color(255, 0, 0, alpha));
            backBufferGraphics.fillRect(positionX + 3, y, w - 6, 2);

            backBufferGraphics.setColor(new Color(255, 255, 255, alpha));
            backBufferGraphics.fillRect(positionX + w / 2 - 1, y, 2, 2);
        }

        // Head: bright triangle pointing down, blinking.
        int headTop = positionY + h - 8;
        int[] xs = { positionX + 1, positionX + w - 1, positionX + w / 2 };
        int[] ys = { headTop, headTop, positionY + h };
        backBufferGraphics.setColor(blink ? GameColors.TEXT : Color.YELLOW);
        backBufferGraphics.fillPolygon(xs, ys, 3);
    }

    /**
     * Draws a pixel-art sprite (2x2 pixels per cell) in the current color,
     * the same way as the other entities of the game.
     */
    private void drawSprite(final boolean[][] image, final int x,
            final int y) {
        for (int i = 0; i < image.length; i++) {
            for (int j = 0; j < image[i].length; j++) {
                if (image[i][j]) {
                    backBufferGraphics.drawRect(x + i * 2, y + j * 2, 1, 1);
                }
            }
        }
    }

    /**
     * Draws the Cluster Grenade item with its pixel-art sprite, so that
     * players recognize it when it falls.
     *
     * @param x Coordinate for the left side of the item.
     * @param y Coordinate for the upper side of the item.
     */
    public void drawGrenadeItem(final int x, final int y) {
        backBufferGraphics.setColor(GameColors.TEXT);
        drawSprite(ClusterGrenadeItem.getSprite(), x, y);
    }

    /**
     * Draws a grenade launched by the player ship: a pixel-art grenade
     * with a halo.
     *
     * @param grenade Grenade to draw.
     */
    public void drawGrenade(final Grenade grenade) {
        Graphics g = backBufferGraphics;
        int x = grenade.getPositionX();
        int y = grenade.getPositionY();
        int w = grenade.getWidth();
        int h = grenade.getHeight();

        // Halo around the grenade.
        g.setColor(new Color(255, 140, 0, 50));
        g.fillOval(x - 10, y - 10, w + 20, h + 20);
        g.setColor(new Color(255, 170, 0, 100));
        g.fillOval(x - 5, y - 5, w + 10, h + 10);

        // Grenade.
        g.setColor(grenade.getColor());
        drawSprite(Grenade.getSprite(), x, y);
    }

    /**
     * Draws a fragment of an exploded grenade: a pixel-art spark with a halo
     * that fades out.
     *
     * @param fragment Fragment to draw.
     */
    public void drawGrenadeFragment(final GrenadeFragment fragment) {
        Graphics g = backBufferGraphics;
        int x = fragment.getPositionX();
        int y = fragment.getPositionY();
        int cx = x + fragment.getWidth() / 2;
        int cy = y + fragment.getHeight() / 2;

        // The halo fades out while the fragment flies away.
        double fade = 1.0 - 0.6 * fragment.getProgress();
        g.setColor(new Color(255, 140, 0, (int) (60 * fade)));
        g.fillOval(cx - 11, cy - 11, 22, 22);
        g.setColor(new Color(255, 190, 0, (int) (110 * fade)));
        g.fillOval(cx - 7, cy - 7, 14, 14);

        // Spark with a bright center.
        g.setColor(fragment.getColor());
        drawSprite(GrenadeFragment.getSprite(), x, y);
        g.setColor(GameColors.TEXT);
        g.fillRect(cx - 1, cy - 1, 2, 2);
    }

    /**
     * Draws the number of grenades left, when the ship has some.
     *
     * @param screen Screen to draw on.
     * @param grenades Number of grenades left.
     */
    public void drawGrenadeCount(final Screen screen, final int grenades) {
        if (grenades <= 0) {
            return;
        }
        backBufferGraphics.setFont(fontRegular);
        backBufferGraphics.setColor(Color.ORANGE);
        backBufferGraphics.drawString("GRENADE [G] x" + grenades, 10, 55);
    }

    /**
     * Draws the names of the active buffs, top right, under the separator.
     *
     * @param screen Screen to draw on.
     * @param lines Buff names to show.
     */
    public void drawBuffs(final Screen screen, final List<String> lines) {
        backBufferGraphics.setFont(fontRegular);
        backBufferGraphics.setColor(Color.CYAN);
        int y = 62;
        for (String line : lines) {
            int textWidth = backBufferGraphics.getFontMetrics().stringWidth(line);
            backBufferGraphics.drawString(line,
                    screen.getWidth() - textWidth - 10, y);
            y += 20;
        }
    }

    /**
     * Draws a blinking message in the top bar when the Orbital Annihilator
     * is ready to be used.
     *
     * @param screen
     *               Screen to draw on.
     */
    public void drawAnnihilatorReady(final Screen screen) {
        boolean blink = (System.currentTimeMillis() / 300) % 2 == 0;
        backBufferGraphics.setColor(blink ? Color.RED : GameColors.TEXT);
        drawCenteredRegularString(screen, "HOLD SPACE = LASER", 78);
    }

    /**
     * Dessine un bouclier protecteur autour du vaisseau.
     *
     * @param screen Écran de jeu cible.
     * @param ship   Vaisseau à entourer.
     */
    public void drawShield(final Screen screen, final Entity ship) {
        backBufferGraphics.setColor(new Color(0, 200, 255, 120)); // Cyan semi-transparent

        int padding = 4;
        int x = ship.getPositionX() - padding;
        int y = ship.getPositionY() - padding;
        int width = ship.getWidth() + (padding * 2);
        int height = ship.getHeight() + (padding * 2);

        // Dessine l'intérieur lumineux du bouclier
        backBufferGraphics.fillOval(x, y, width, height);

        // Dessine le contour plus net du bouclier
        backBufferGraphics.setColor(Color.CYAN);
        backBufferGraphics.drawOval(x, y, width, height);
    }

    private String getKeyDisplayText(final int keyCode) {
        switch (keyCode) {
            case java.awt.event.KeyEvent.VK_LEFT:
                return "Left Arrow";
            case java.awt.event.KeyEvent.VK_RIGHT:
                return "Right Arrow";
            case java.awt.event.KeyEvent.VK_UP:
                return "Up Arrow";
            case java.awt.event.KeyEvent.VK_DOWN:
                return "Down Arrow";
            case java.awt.event.KeyEvent.VK_SPACE:
                return "Space";
            default:
                if (keyCode >= java.awt.event.KeyEvent.VK_A
                        && keyCode <= java.awt.event.KeyEvent.VK_Z) {
                    return String.valueOf((char) keyCode);
                }
                return java.awt.event.KeyEvent.getKeyText(keyCode);
        }
    }

    public void initDrawing(final Screen screen) {
        backBuffer = new BufferedImage(screen.getWidth(), screen.getHeight(),
                BufferedImage.TYPE_INT_RGB);

        graphics = frame == null ? null : frame.getGraphics();
        backBufferGraphics = backBuffer.getGraphics();

        backBufferGraphics.setColor(GameColors.BACKGROUND);
        backBufferGraphics
                .fillRect(0, 0, screen.getWidth(), screen.getHeight());
        screen.drawBackground(backBufferGraphics);

        fontRegularMetrics = backBufferGraphics.getFontMetrics(fontRegular);
        fontBigMetrics = backBufferGraphics.getFontMetrics(fontBig);

        // drawBorders(screen);
        // drawGrid(screen);
    }

    public void completeDrawing(final Screen screen) {
        try {
            if (graphics != null)
                graphics.drawImage(backBuffer, frame.getInsets().left,
                        frame.getInsets().top, frame);
        } finally {
            backBufferGraphics.dispose();
            if (graphics != null)
                graphics.dispose();
        }
    }

    public void drawNameInput(final Screen screen, final char[] name,
            final int nameCharSelected) {
        drawNameInputAt(screen, name, nameCharSelected, screen.getHeight()
                / 4 + fontRegularMetrics.getHeight() * 10,
                fontRegularMetrics.getHeight() * 2);
    }

    private void drawNameInputAt(final Screen screen, final char[] name,
            final int nameCharSelected, final int y, final int spacing) {
        String newRecordString = "★ New Record! ★";
        String introduceNameString = "ENTER YOUR NAME:";

        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        drawCenteredRegularString(screen, newRecordString, y);
        backBufferGraphics.setColor(GameColors.TEXT);
        drawCenteredRegularString(screen,introduceNameString,y + spacing * 2);

        // 3 letters name.
        int positionX = screen.getWidth()
                / 2
                - (fontRegularMetrics.getWidths()[name[0]]
                        + fontRegularMetrics.getWidths()[name[1]]
                        + fontRegularMetrics.getWidths()[name[2]]
                        + fontRegularMetrics.getWidths()[' ']) / 2;

        for (int i = 0; i < 3; i++) {
            if (i == nameCharSelected)
                backBufferGraphics.setColor(GameColors.HIGHLIGHT);
            else
                backBufferGraphics.setColor(GameColors.TEXT);

            positionX += fontRegularMetrics.getWidths()[name[i]] / 2;
            positionX = i == 0 ? positionX
                    : positionX
                            + (fontRegularMetrics.getWidths()[name[i - 1]]
                                    + fontRegularMetrics.getWidths()[' ']) / 2;

            backBufferGraphics.drawString(Character.toString(name[i]),positionX,y + spacing * 3);
        }
    }

    public void drawAchievementNotice(final Screen screen,
            final Achievement achievement) {
        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        drawCenteredRegularString(screen, "Achievement unlocked: "
                + achievement.getName(), screen.getHeight() / 7);
        backBufferGraphics.setColor(GameColors.TEXT);
        drawCenteredRegularString(screen, achievement.getCondition(),
                screen.getHeight() / 7 + fontRegularMetrics.getHeight());
    }
    public void drawAchievementResults(final Screen screen, final int score,
            final int lives, final int enemies, final float accuracy,
            final boolean isNewRecord, final char[] name, final int selected,
            final List<Achievement> achievements, final boolean acceptsInput, final int failedStage) {
        drawAchievementResults(screen, score, lives, enemies, accuracy, isNewRecord, name, selected,
                achievements, acceptsInput, failedStage, false);
    }

    public void drawAchievementResults(final Screen screen, final int score,
            final int lives, final int enemies, final float accuracy,
            final boolean isNewRecord, final char[] name, final int selected,
            final List<Achievement> achievements, final boolean acceptsInput, final int failedStage,
            final boolean gameCleared) {
        drawAchievementResults(screen, score, lives, enemies, accuracy,
                isNewRecord, name, selected, achievements, acceptsInput,
                failedStage, gameCleared, null);
    }

    public void drawAchievementResults(final Screen screen, final int score,
            final int lives, final int enemies, final float accuracy,
            final boolean isNewRecord, final char[] name, final int selected,
            final List<Achievement> achievements, final boolean acceptsInput,
            final int failedStage, final boolean gameCleared, final String modeLabel) {
        int spacing = fontRegularMetrics.getHeight();
        int y = getAchievementResultsTitleY(screen, isNewRecord, failedStage,
                achievements.size());
        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        drawCenteredBigString(screen, gameCleared ? "Game Cleared!" : "Game Over", y);
        if (failedStage > 0) {
            y += spacing;
            backBufferGraphics.setColor(Color.RED);
            drawCenteredRegularString(screen, "Stage " + failedStage + " Failed", y);
        }
        y += spacing * 2;
        backBufferGraphics.setColor(GameColors.TEXT);
        String[] results = { "Score " + score, "Lives remaining " + lives,
                "Enemies destroyed " + enemies,
                String.format("Accuracy %.2f%%", accuracy * 100) };
        if (modeLabel != null)
            results = new String[] { results[0], results[1], results[2], results[3], modeLabel };
        for (String result : results) {
            drawCenteredRegularString(screen, result, y);
            y += spacing;
        }
        if (isNewRecord) {
            y += spacing;
            drawNameInputAt(screen, name, selected, y, spacing);
            y += spacing * 3;
        }
        y += spacing;
        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        drawCenteredRegularString(screen, "New achievements:", y);
        backBufferGraphics.setColor(GameColors.TEXT);
        for (Achievement achievement : achievements) {
            y += spacing;
            drawCenteredRegularString(screen, achievement.getName(), y);
        }
        backBufferGraphics.setColor(acceptsInput ? GameColors.HIGHLIGHT : GameColors.TEXT_DIM);
        drawCenteredRegularString(screen, "Space: play again   Esc: menu",
                screen.getHeight() - spacing);
    }

    public void drawAchievementList(final Screen screen, final RecordsService service, int y) {
        for (Achievement achievement : Achievement.values()) {
            Long unlocked = service.getUnlockTime(achievement);
            backBufferGraphics.setColor(unlocked == null ? GameColors.TEXT : GameColors.HIGHLIGHT);
            drawCenteredRegularString(screen, achievement.getName() + (unlocked == null ? " [Locked]" : " [Unlocked]"),
                    y);
            backBufferGraphics.setColor(GameColors.TEXT_DIM);
            drawCenteredRegularString(screen, achievement.getCondition(), y + fontRegularMetrics.getHeight());
            if (unlocked != null)
                drawCenteredRegularString(screen, "Unlocked: "
                        + DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(unlocked)),
                        y + fontRegularMetrics.getHeight() * 2);
            y += fontRegularMetrics.getHeight() * 3 + 4;
        }
    }

    public void drawMenu(final Screen screen, final int option) {

    String[] labels = {
            "Play",
            "Shop",
            "Hangar",
            "High Scores",
            "Records",
            "Settings",
            "Exit"
    };

    int[] codes = {
            2,
            10,
            11,
            3,
            9,
            4,
            0
    };

    int spacing = 34;

    int firstY = screen.getHeight() / 2;

    for (int i = 0; i < labels.length; i++) {

        boolean selected =
                option == codes[i];

        int y =
                firstY + i * spacing;

        if (selected) {

            backBufferGraphics.setColor(
                    GameColors.HIGHLIGHT);

            drawCenteredRegularString(
                    screen,
                    "> " + labels[i].toUpperCase(),
                    y);

        } else {

            backBufferGraphics.setColor(
                    GameColors.TEXT);

            drawCenteredRegularString(
                    screen,
                    labels[i].toUpperCase(),
                    y);
             }
        }
    }

    public int getMenuOptionAt(final Screen screen,
            final int mouseX, final int mouseY) {
        if (fontRegularMetrics == null)
            return -1;

        String[] labels = {
                "Play", "Shop", "Hangar", "High scores",
                "Records & Achievements", "Settings", "Exit"
        };
        int[] codes = { 2, 10, 11, 3, 9, 4, 0 };
        int fontHeight = fontRegularMetrics.getHeight();
        int spacing = fontHeight * 3 / 2;
        int firstY = screen.getHeight() / 2 + fontHeight * 2;

        for (int i = 0; i < labels.length; i++) {
            int textWidth = fontRegularMetrics.stringWidth(labels[i]);
            int left = screen.getWidth() / 2 - textWidth / 2;
            int baseline = firstY + i * spacing;
            int top = baseline - fontRegularMetrics.getAscent();
            int bottom = baseline + fontRegularMetrics.getDescent();

            if (mouseX >= left && mouseX <= left + textWidth
                    && mouseY >= top && mouseY <= bottom)
                return codes[i];
        }

        return -1;
    }

    /**
     * Returns the settings menu option under the mouse.
     *
     * @return Index of the hovered option, or -1 if none.
     */
    public int getSettingsMenuOptionAt(final Screen screen,
            final int mouseX, final int mouseY) {
        if (fontRegularMetrics == null)
            return -1;

        return getCenteredOptionAt(screen, SETTINGS_MENU_OPTIONS,
                screen.getHeight() / 2, fontRegularMetrics.getHeight() * 2,
                mouseX, mouseY);
    }

    /**
     * Returns the controls settings option under the mouse.
     *
     * @return Index of the hovered option, or -1 if none.
     */
    public int getControlsSettingsOptionAt(final Screen screen,
            final int selectedOption, final boolean waitingForKey,
            final int mouseX, final int mouseY) {
        if (fontRegularMetrics == null)
            return -1;

        return getCenteredOptionAt(screen,
                getControlsSettingsLabels(selectedOption, waitingForKey),
                screen.getHeight() / 2, fontRegularMetrics.getHeight() * 2,
                mouseX, mouseY);
    }

    /**
     * Returns the gameplay settings option under the mouse.
     *
     * @return Index of the hovered option, or -1 if none.
     */
    public int getGameplaySettingsOptionAt(final Screen screen,
            final int mouseX, final int mouseY) {
        if (fontRegularMetrics == null)
            return -1;

        return getCenteredOptionAt(screen, GAMEPLAY_SETTINGS_OPTIONS,
                screen.getHeight() / 2, fontRegularMetrics.getHeight() * 2,
                mouseX, mouseY);
    }

    /**
     * Returns the audio settings option under the mouse. A volume option
     * covers its whole row, from its name down to its volume bar.
     *
     * @param optionCount
     *                    Number of options on the audio settings screen.
     * @return Index of the hovered option, or -1 if none.
     */
    public int getAudioSettingsOptionAt(final Screen screen,
            final int optionCount, final int mouseX, final int mouseY) {
        if (fontRegularMetrics == null)
            return -1;

        int columnLeft = screen.getWidth() / 2 - AUDIO_COLUMN_WIDTH / 2;
        int firstOptionY = screen.getHeight() / 3;
        int optionSpacing = fontRegularMetrics.getHeight() * 4;
        int muteIndex = optionCount - 1;

        if (mouseX < columnLeft || mouseX > columnLeft + AUDIO_COLUMN_WIDTH)
            return -1;

        for (int i = 0; i < optionCount; i++) {
            int baseline = firstOptionY + optionSpacing * i;
            int top = baseline - fontRegularMetrics.getAscent();
            int bottom = i == muteIndex
                    ? baseline + fontRegularMetrics.getDescent()
                    : baseline + AUDIO_BAR_GAP + AUDIO_BAR_HEIGHT;

            if (mouseY >= top && mouseY <= bottom)
                return i;
        }

        return -1;
    }

    /**
     * Returns the index of the horizontally centered option under the mouse.
     *
     * @param labels
     *                Option texts, drawn one under the other.
     * @param firstY
     *                Baseline of the first option.
     * @param spacing
     *                Vertical space between two option baselines.
     * @return Index of the hovered option, or -1 if none.
     */
    private int getCenteredOptionAt(final Screen screen, final String[] labels,
            final int firstY, final int spacing,
            final int mouseX, final int mouseY) {
        for (int i = 0; i < labels.length; i++) {
            int textWidth = fontRegularMetrics.stringWidth(labels[i]);
            int left = screen.getWidth() / 2 - textWidth / 2;
            int baseline = firstY + i * spacing;
            int top = baseline - fontRegularMetrics.getAscent();
            int bottom = baseline + fontRegularMetrics.getDescent();

            if (mouseX >= left && mouseX <= left + textWidth
                    && mouseY >= top && mouseY <= bottom)
                return i;
        }

        return -1;
    }

    /**
     * Builds the texts of the controls settings options, with their keys.
     *
     * @return One text per option: Move Left, Move Right, Fire, Back.
     */
    private String[] getControlsSettingsLabels(final int selectedOption,
            final boolean waitingForKey) {
        String[] labels = { "Move Left", "Move Right", "Fire", "Back" };
        String[] keys = {
                getKeyDisplayText(ControlsConfig.getKey(ControlsConfig.LEFT)),
                getKeyDisplayText(ControlsConfig.getKey(ControlsConfig.RIGHT)),
                getKeyDisplayText(ControlsConfig.getKey(ControlsConfig.FIRE))
        };

        for (int i = 0; i < keys.length; i++) {
            labels[i] += ": ";
            labels[i] += waitingForKey && i == selectedOption
                    ? "Press a key (Esc to cancel)"
                    : keys[i];
        }

        return labels;
    }

   public void drawRecordsPage(
        final Screen screen,
        final RecordsService service,
        final int tab) {

    drawScreenHeader(
            screen,
            tab == 0
                    ? "RUN RECORDS"
                    : "ACHIEVEMENTS",
            "PLAYER PROGRESS");

    int y = 135;

    if (tab == 0) {

        /*
         * BEST RECORDS
         */

        backBufferGraphics.setColor(
                GameColors.HIGHLIGHT);

        drawCenteredRegularString(
                screen,
                "PERSONAL BESTS",
                y);

        y += 30;

        backBufferGraphics.setColor(
                GameColors.TEXT);

        if (service.getRecordCount() == 0) {

            drawCenteredRegularString(
                    screen,
                    "NO COMPLETED RUNS YET",
                    y);

        } else {

            drawCenteredRegularString(
                    screen,
                    "Highest Score : "
                            + service.getHighestScore(),
                    y);

            y += 22;

            drawCenteredRegularString(
                    screen,
                    "Most Enemies : "
                            + service.getMostEnemiesDefeated(),
                    y);

            y += 22;

            drawCenteredRegularString(
                    screen,
                    "Longest Survival : "
                            + String.format(
                                    "%.1f s",
                                    service.getLongestSurvivalMillis()
                                            / 1000.0),
                    y);
        }

        /*
         * TOP RUNS
         */

        y += 50;

        backBufferGraphics.setColor(
                GameColors.HIGHLIGHT);

        drawCenteredRegularString(
                screen,
                "TOP COMPLETED RUNS",
                y);

        y += 25;

        List<RunRecord> runs =
                service.getTopRuns();

        backBufferGraphics.setColor(
                GameColors.TEXT);

        if (runs.isEmpty()) {

            drawCenteredRegularString(
                    screen,
                    "NO RUNS AVAILABLE",
                    y);

        } else {

            int rank = 1;

            for (RunRecord run : runs) {

                drawCenteredRegularString(
                        screen,
                        String.format(
                                "#%d  %d pts  |  %d enemies  |  %.1f s",
                                rank++,
                                run.getScore(),
                                run.getEnemiesDefeated(),
                                run.getActiveDurationMillis()
                                        / 1000.0),
                        y);

                y += 22;
            }
        }

    } else {

        drawAchievementList(
                screen,
                service,
                y);
    }

    /*
     * FOOTER
     */

    String status =
            service.getSaveError();

    String message =
            status == null
                    ? (service.getLoadWarning() == null
                    ? "PROFILE READY"
                    : "PROFILE RESTORED FROM BACKUP")
                    : (status.startsWith("Saving")
                    ? "SAVING PROFILE..."
                    : "PROFILE ERROR");

    backBufferGraphics.setColor(
            GameColors.TEXT_DIM);

    drawCenteredRegularString(
            screen,
            message,
            screen.getHeight() - 25);
}
    /**
     * Draws every live explosion particle.
     */
    public void drawParticles(final vfx.ParticleSystem particleSystem) {
        for (vfx.Particle p : particleSystem.getParticles()) {
            backBufferGraphics.setColor(p.getColor());
            backBufferGraphics.fillRect(p.getX(), p.getY(), p.getSize(),
                    p.getSize());
        }
    }

    /** Draws earned points without changing the existing score HUD. */
    public void drawFloatingScores(final FloatingScoreHud hud, final Screen screen) {
        hud.draw((java.awt.Graphics2D) backBufferGraphics,
                screen.getWidth(), screen.getHeight());
    }

    /**
     * Draws the ship selection screen, listing every selectable ship with its
     * stats and marking the highlighted one.
     *
     * @param screen
     *                      Screen to draw on.
     * @param selectedIndex
     *                      Index of the currently highlighted ship.
     * @param shipTypes
     *                      Ships available for selection, in display order.
     */
   public void drawShipSelection(
        final Screen screen,
        final ShipType[] shipTypes,
        final int selectedIndex) {

    drawScreenHeader(
            screen,
            "SELECT SHIP",
            "CHOOSE YOUR SPACECRAFT");

    String instructionsString =
            Core.getShopController()
                    .isShipAvailable(shipTypes[selectedIndex])
                    ? "SPACE TO SELECT • ESC TO GO BACK"
                    : "UNLOCK THIS SHIP IN THE SHOP";

    int startY = 180;
    int spacing = 120;

    for (int i = 0; i < shipTypes.length; i++) {

        ShipType type = shipTypes[i];

        boolean isSelected =
                (i == selectedIndex);

        boolean available =
                Core.getShopController()
                        .isShipAvailable(type);

        /*
         * Sprite / Lock
         */

        if (!available) {

            int scale = 2;

            drawIcon(
                    Icon.LOCK,
                    screen.getWidth() / 2
                            - Icon.LOCK.getWidth() * scale / 2,
                    startY + i * spacing - 55,
                    scale,
                    GameColors.TEXT_DIM);

        } else {

            entity.Ship previewShip =
                    new entity.Ship(
                            screen.getWidth() / 2 - 13,
                            startY + i * spacing - 45,
                            type);

            drawEntity(
                    previewShip,
                    screen.getWidth() / 2 - 13,
                    startY + i * spacing - 45);
        }

        /*
         * Name
         */

        String name =
                (isSelected ? "> " : "")
                        + type.getName()
                        + (available ? "" : " [LOCKED]")
                        + (isSelected ? " <" : "");

        backBufferGraphics.setColor(
                isSelected
                        ? GameColors.HIGHLIGHT
                        : GameColors.TEXT);

        drawCenteredRegularString(
                screen,
                name,
                startY + i * spacing);

        /*
         * Stats
         */

        String stats =
                String.format(
                        "SPD %d | HP %d | RLD %d",
                        type.getSpeed(),
                        type.getMaxLives(),
                        type.getShootingInterval());

        backBufferGraphics.setColor(
                GameColors.TEXT_DIM);

        drawCenteredRegularString(
                screen,
                stats,
                startY + i * spacing + 20);
    }

    /*
     * Footer
     */

    backBufferGraphics.setColor(
            GameColors.TEXT_DIM);

    drawCenteredRegularString(
            screen,
            instructionsString,
            screen.getHeight() - 35);
}

    /**
     * Returns the index of the ship under the mouse cursor.
     * Returns -1 if the cursor is outside the ship options.
     */
    public int getShipSelectionOptionAt(final Screen screen,
            final ShipType[] shipTypes, final int mouseX, final int mouseY) {

        if (fontRegularMetrics == null) {
            return -1;
        }

        int startY = 180;
        int spacing = 120;

        for (int i = 0; i < shipTypes.length; i++) {
            int baseline = startY + i * spacing;

            // Detect the mouse within the ship name and stats area.
            int top = baseline - fontRegularMetrics.getAscent();
            int bottom = baseline + 20 + fontRegularMetrics.getDescent();

            if (mouseX >= screen.getWidth() / 4
                    && mouseX <= screen.getWidth() * 3 / 4
                    && mouseY >= top && mouseY <= bottom) {
                return i;
            }
        }

        return -1;
    }

    public void drawHangarMenu(
        final Screen screen,
        final int selectedOption) {

    String[] labels = {
            "CHOOSE SHIP",
            "CHOOSE COLOR",
            "BACK"
    };

    drawScreenHeader(
            screen,
            "HANGAR",
            "CUSTOMIZE YOUR SHIP");

    int firstY = 240;
    int spacing = 55;

    for (int i = 0; i < labels.length; i++) {

        boolean selected =
                i == selectedOption;

        backBufferGraphics.setColor(
                selected
                        ? GameColors.HIGHLIGHT
                        : GameColors.TEXT);

        drawCenteredRegularString(
                screen,
                selected
                        ? "> " + labels[i]
                        : labels[i],
                firstY + i * spacing);
    }

    backBufferGraphics.setColor(
            GameColors.TEXT_DIM);

    drawCenteredRegularString(
            screen,
            "ARROWS TO NAVIGATE | SPACE TO SELECT",
            screen.getHeight() - 45);

    drawCenteredRegularString(
            screen,
            "ESC TO RETURN",
            screen.getHeight() - 22);
}

    public void drawGameModeMenu(final Screen screen, final int option) {

    String[] labels = {
        "Infinite Mode",
        "Campaign Mode",
        "Back"
    };

    int spacing = fontRegularMetrics.getHeight() * 3 / 2;

    int firstY =
            screen.getHeight() / 2
            + fontRegularMetrics.getHeight() * 2;

    /*
     * Même titre que le menu principal
     */

    drawTitle(screen);

    /*
     * Même style de menu que drawMenu()
     */

    for (int i = 0; i < labels.length; i++) {

        boolean selected = (i == option);

        int labelY = firstY + i * spacing;

        backBufferGraphics.setColor(
                selected
                        ? GameColors.HIGHLIGHT
                        : GameColors.TEXT);

        drawCenteredRegularString(
                screen,
                selected
                        ? "> " + labels[i]
                        : labels[i],
                labelY);
    }
}


public void drawShipColorSelection(
        final Screen screen,
        final Ship previewShip,
        final String colorName) {

    drawScreenHeader(
            screen,
            "SHIP COLOR",
            "CUSTOMIZE YOUR SHIP");

    drawEntity(
            previewShip,
            previewShip.getPositionX(),
            previewShip.getPositionY());

    backBufferGraphics.setColor(
            GameColors.HIGHLIGHT);

    drawCenteredBigString(
            screen,
            colorName.toUpperCase(),
            screen.getHeight() / 2 + 55);

    backBufferGraphics.setColor(
            GameColors.TEXT_DIM);

    drawCenteredRegularString(
            screen,
            "LEFT / RIGHT TO CHANGE",
            screen.getHeight() - 50);

    drawCenteredRegularString(
            screen,
            "ESC TO RETURN",
            screen.getHeight() - 25);
}
}