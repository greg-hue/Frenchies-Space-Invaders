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

/**
 * Manages screen drawing.
 *
 * @author <a href="mailto:RobertoIA1987@gmail.com">Roberto Izquierdo Amo</a>
 *
 */
public final class DrawManager {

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
    private static final String[] SETTINGS_MENU_OPTIONS = {
            "AUDIO", "CONTROLS", "GAMEPLAY", "BACK" };
    /** Icon of each settings menu option. */
    private static final Icon[] SETTINGS_MENU_ICONS = {
            Icon.AUDIO, Icon.CONTROLS, Icon.GAMEPLAY, Icon.BACK };
    /** Options of the gameplay settings menu, in order. */
    private static final String[] GAMEPLAY_SETTINGS_OPTIONS = {
            "EASY", "NORMAL", "HARD" };
    /** Width of the column holding the audio settings. */
    private static final int AUDIO_COLUMN_WIDTH = 200;
    /** Space between an audio option name and its volume bar. */
    private static final int AUDIO_BAR_GAP = 6;
    /** Height of the audio volume bars. */
    private static final int AUDIO_BAR_HEIGHT = 8;
    /** Number of options of the audio settings screen. */
    private static final int AUDIO_OPTION_COUNT = 3;
    /** Horizontal margin used by the main gameplay HUD. */
    private static final int HUD_MARGIN = 20;

    /** Vertical position of HUD icons. */
    private static final int HUD_ICON_Y = 12;

    /** Baseline used by HUD text. */
    private static final int HUD_TEXT_Y = 25;

    /** Space between an icon and its text. */
    private static final int HUD_ITEM_GAP = 8;

    /** Scale used by gameplay HUD icons. */
    private static final int HUD_ICON_SCALE = 2;

    /** Height of the main gameplay HUD. */
    private static final int HUD_HEIGHT = 40;

    /** K, M, B, T, Q suffixes for shortened credits. */
    private static final String[] CREDIT_SUFFIXES = { "", "K", "M", "B", "T", "Q" };

    /** Main menu entries, in display order. */
    private static final String[] MENU_LABELS = {
            "PLAY",
            "SHOP",
            "HANGAR",
            "HIGH SCORES",
            "RECORDS & ACHIEVEMENTS",
            "SETTINGS",
            "EXIT"
    };

    /** Screen code returned by each main menu entry. */
    private static final int[] MENU_CODES = {
            2, 10, 11, 3, 9, 4, 0
    };

    /** Icon of each main menu entry. */
    private static final Icon[] MENU_ICONS = {
            Icon.PLAY,
            Icon.SHOP,
            Icon.HANGAR,
            Icon.HIGH_SCORES,
            Icon.RECORDS,
            Icon.SETTINGS,
            Icon.EXIT
    };

    /** Entries of the hangar menu, in order. */
    private static final String[] HANGAR_LABELS = {
            "CHOOSE SHIP", "CHOOSE COLOR", "BACK" };
    /** Baseline of the first hangar menu entry. */
    private static final int HANGAR_FIRST_Y = 240;
    /** Space between two hangar menu entries. */
    private static final int HANGAR_SPACING = 55;

    /** Entries of the game mode menu, in order. */
    private static final String[] GAME_MODE_LABELS = {
            "Infinite Mode", "Campaign Mode", "Back" };

    /** Pixel-art shooting star pattern (head at bottom-left, tail to top-right). */
    private static final String[] SHOOTING_STAR_SPRITE = {
            "....................N...",
            "..................N..D..",
            ".................D.D....",
            "...............N..B.D...",
            "..............D.B.D.....",
            ".............D.B.B.D....",
            "............D.B.C.B.D...",
            "...........D.B.C.B.D....",
            "..........D.B.C.C.B.....",
            ".........D.B.C.W.C.B....",
            "........D.B.C.W.C.B.....",
            "....C..D.B.C.W.W.C.D....",
            "....W...B.C.W.W.C.B.....",
            "....W..B.C.W.W.C.B......",
            "...CWC.C.W.W.C.B.D......",
            "CWWWWW.W.W.C.B.D........",
            "...CWWWWW.C.B.D.........",
            "....CWWWWC.B............",
            "....W.CWC...............",
            "....W..C................",
            "....C..................."
    };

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
     */
    private int getAchievementResultsTitleY(final Screen screen,
            final boolean isNewRecord, final int failedStage,
            final int achievementCount) {
        int spacing = fontRegularMetrics.getHeight();
        int lastLineOffset = 0;

        if (failedStage > 0)
            lastLineOffset += spacing;

        lastLineOffset += spacing * 2;
        lastLineOffset += spacing * 4;

        if (isNewRecord) {
            lastLineOffset += spacing;
            lastLineOffset += spacing * 3;
        }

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

    /**
     * Draws an entity, using the appropriate image.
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

    @SuppressWarnings("unused")
    private void drawGrid(final Screen screen) {
        backBufferGraphics.setColor(GameColors.TEXT_DIM);
        for (int i = 0; i < screen.getHeight() - 1; i += 2)
            backBufferGraphics.drawLine(0, i, screen.getWidth() - 1, i);
        for (int j = 0; j < screen.getWidth() - 1; j += 2)
            backBufferGraphics.drawLine(j, 0, j, screen.getHeight() - 1);
    }

    /**
     * Draws the background of the main gameplay HUD.
     */
    public void drawHudBackground(final Screen screen) {
        backBufferGraphics.setColor(GameColors.HUD_BACKGROUND);
        backBufferGraphics.fillRect(0, 0, screen.getWidth(), HUD_HEIGHT);
    }

    /**
     * Draws current score on screen.
     */
    public void drawScore(final Screen screen, final int score) {
        backBufferGraphics.setFont(fontRegular);
        backBufferGraphics.setColor(GameColors.TEXT);
        String scoreString = String.format("%04d", score);

        int textWidth = backBufferGraphics.getFontMetrics()
                .stringWidth(scoreString);

        int scoreX = screen.getWidth() - HUD_MARGIN - textWidth;

        drawIcon(Icon.SCORE,
                scoreX - Icon.SCORE.getWidth() * HUD_ICON_SCALE
                        - HUD_ITEM_GAP,
                HUD_ICON_Y,
                HUD_ICON_SCALE);

        backBufferGraphics.drawString(scoreString, scoreX, HUD_TEXT_Y);
    }

    /**
     * Draws credits with a coin icon right-aligned just left of the score.
     */
    public void drawCredits(final Screen screen, final long credits) {
        backBufferGraphics.setFont(fontRegular);
        backBufferGraphics.setColor(GameColors.TEXT);

        String text = shortenCredits(credits);
        FontMetrics metrics = backBufferGraphics.getFontMetrics();

        String scoreReference = "0000";
        int scoreTextWidth = metrics.stringWidth(scoreReference);

        int scoreIconX = screen.getWidth()
                - HUD_MARGIN
                - scoreTextWidth
                - HUD_ITEM_GAP
                - Icon.SCORE.getWidth() * HUD_ICON_SCALE;

        int textWidth = metrics.stringWidth(text);

        int textX = scoreIconX
                - HUD_ITEM_GAP * 2
                - textWidth;

        int coinX = textX
                - HUD_ITEM_GAP
                - Icon.COIN.getWidth() * HUD_ICON_SCALE;

        drawIcon(Icon.COIN,
                coinX,
                HUD_ICON_Y,
                HUD_ICON_SCALE);

        backBufferGraphics.drawString(text, textX, HUD_TEXT_Y);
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
     */
    public void drawLives(final Screen screen, final int lives) {
        drawLives(screen, lives, lives);
    }

    /**
     * Draws remaining lives as heart icons and lost lives as broken hearts.
     */
    public void drawLives(final Screen screen, final int lives,
            final int maxLives) {
        for (int i = 0; i < Math.max(lives, maxLives); i++)
            drawIcon(i < lives ? Icon.LIFE : Icon.LIFE_LOST,
                    HUD_MARGIN + 22 * i, HUD_ICON_Y, HUD_ICON_SCALE);
    }

    /**
     * Draws a UI icon in its own colors.
     */
    public void drawIcon(final Icon icon, final int positionX,
            final int positionY, final int scale) {
        drawIconPixels(icon, positionX, positionY, scale, null, false);
    }

    /**
     * Draws a UI icon in its own colors, darkened to show it is inactive.
     */
    public void drawDimmedIcon(final Icon icon, final int positionX,
            final int positionY, final int scale) {
        drawIconPixels(icon, positionX, positionY, scale, null, true);
    }

    /**
     * Draws a UI icon in the given color.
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
     */
    public void drawPaused(final Screen screen) {
        int scale = 4;

        backBufferGraphics.setColor(GameColors.TEXT);
        drawCenteredBigString(screen, "Paused",
                MenuLayout.titleY(screen.getHeight()));

        int iconX = (screen.getWidth()
                - Icon.PAUSE.getWidth() * scale) / 2;

        int iconY = (screen.getHeight()
                - Icon.PAUSE.getHeight() * scale) / 2;

        drawIcon(Icon.PAUSE, iconX, iconY, scale);
    }

    public void drawPauseMenu(final Screen screen, final int selectedOption) {
        drawPaused(screen);
        String[] labels = { "Continue", "Quit to menu" };
        int firstY = screen.getHeight() / 2 + 75;
        int spacing = fontRegularMetrics.getHeight() * 2;
        for (int i = 0; i < labels.length; i++) {
            backBufferGraphics.setColor(i == selectedOption
                    ? GameColors.HIGHLIGHT
                    : GameColors.TEXT);
            int labelY = firstY + i * spacing;
            drawCenteredRegularString(screen, labels[i], labelY);
            drawMenuIcon(screen, i == 0 ? Icon.PLAY : Icon.EXIT,
                    labels[i], labelY, i == selectedOption);
        }
        backBufferGraphics.setColor(GameColors.TEXT);
        drawCenteredRegularString(screen,
                "Up/Down: select  Enter: confirm  Esc: continue",
                screen.getHeight() - 24);
    }

    public int getPauseMenuOptionAt(final Screen screen,
            final int mouseX, final int mouseY) {
        if (fontRegularMetrics == null)
            return -1;

        String[] labels = { "Continue", "Quit to menu" };
        int firstY = screen.getHeight() / 2 + 75;
        int spacing = fontRegularMetrics.getHeight() * 2;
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

    public void drawBackButton(final Screen screen, final boolean selected) {
        backBufferGraphics.setColor(selected ? GameColors.HIGHLIGHT : GameColors.TEXT);
        drawCenteredRegularString(screen, "Back", screen.getHeight() - 60);
        drawMenuIcon(screen, Icon.BACK, "Back", screen.getHeight() - 60,
                selected);
    }

    public boolean isBackButtonAt(final Screen screen,
            final int mouseX, final int mouseY) {
        if (fontRegularMetrics == null)
            return false;
        int textWidth = fontRegularMetrics.stringWidth("Back");
        int left = screen.getWidth() / 2 - textWidth / 2
                - Icon.BACK.getWidth() * 2 - 8;
        int right = screen.getWidth() / 2 + textWidth / 2;
        int baseline = screen.getHeight() - 60;
        int top = baseline - fontRegularMetrics.getAscent();
        int bottom = baseline + fontRegularMetrics.getDescent();
        return mouseX >= left && mouseX <= right
                && mouseY >= top && mouseY <= bottom;
    }

    /**
     * Draws an icon to the left of a centered menu label.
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
     */
    public void drawLevel(final Screen screen, final int level,
            final int totalLevels) {
        backBufferGraphics.setFont(fontRegular);
        backBufferGraphics.setColor(GameColors.TEXT);

        String levelString = "LEVEL " + level + "/" + totalLevels;
        int textWidth = backBufferGraphics.getFontMetrics()
                .stringWidth(levelString);
        int levelX = (screen.getWidth() - textWidth) / 2;

        backBufferGraphics.drawString(levelString, levelX, HUD_TEXT_Y);
    }

    /**
     * Draws a thick line from side to side of the screen.
     */
    public void drawHorizontalLine(final Screen screen, final int positionY) {
        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        backBufferGraphics.drawLine(0, positionY, screen.getWidth(), positionY);
        backBufferGraphics.drawLine(0, positionY + 1, screen.getWidth(),
                positionY + 1);
    }

    /**
     * Draws the Orbital Annihilator beam or charge.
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
     */
    public void drawAnnihilatorGauge(final Screen screen, final float progress) {
        int barWidth = 80;
        int barX = screen.getWidth() - barWidth - HUD_MARGIN;
        int barY = HUD_HEIGHT + 6;

        backBufferGraphics.setColor(GameColors.UI_PANEL);
        backBufferGraphics.fillRect(barX, barY, barWidth, 5);

        backBufferGraphics.setColor(progress >= 1f ? GameColors.HIGHLIGHT : Color.RED);
        backBufferGraphics.fillRect(barX, barY, (int) (barWidth * progress), 5);
    }

    /**
     * Draws the animated background of the title screen.
     */
    public void drawTitleBackground(final Screen screen,
            final long animationTime) {
        SpriteType[][] rows = {
                { SpriteType.EnemyShipA1, SpriteType.EnemyShipA2 },
                { SpriteType.EnemyShipB1, SpriteType.EnemyShipB2 },
                { SpriteType.EnemyShipC1, SpriteType.EnemyShipC2 }
        };
        Color[] colors = {
                new Color(25, 70, 110), new Color(30, 90, 40),
                new Color(95, 40, 80)
        };
        long time = System.currentTimeMillis();
        int frameIndex = (int) (time / 500 % 2);
        int scale = 2;
        int gap = 96;

        drawShootingStars(screen, animationTime);

        for (int row = 0; row < rows.length; row++) {
            boolean[][] sprite = spriteMap.get(rows[row][frameIndex]);
            int direction = row % 2 == 0 ? 1 : -1;
            int offset = (int) (time * (14 + 4 * row) / 1000 % gap);
            if (direction < 0)
                offset = gap - offset;
            int y = 28 + row * 44;

            backBufferGraphics.setColor(colors[row]);
            for (int x = offset - gap; x < screen.getWidth(); x += gap)
                for (int i = 0; i < sprite.length; i++)
                    for (int j = 0; j < sprite[i].length; j++)
                        if (sprite[i][j])
                            backBufferGraphics.fillRect(x + i * scale,
                                    y + j * scale, scale, scale);
        }
    }

    private void drawShootingStars(final Screen screen,
            final long animationTime) {
        final int starCount = 10;
        final long cycleDuration = 3400;
        final long flightDuration = 2600;

        int spriteWidth = SHOOTING_STAR_SPRITE[0].length();
        int spriteHeight = SHOOTING_STAR_SPRITE.length;

        for (int i = 0; i < starCount; i++) {
            long phase = Math.floorMod(animationTime
                    + i * (cycleDuration / starCount), cycleDuration);

            if (phase >= flightDuration)
                continue;

            double progress = phase / (double) flightDuration;
            int seed = i * 7919 + 137;

            int scale = (Math.floorMod(seed, 3) == 0) ? 3 : 2;
            int drawW = spriteWidth * scale;
            int drawH = spriteHeight * scale;

            int startX = screen.getWidth() / 3
                    + Math.floorMod(seed * 31, Math.max(1, screen.getWidth()));
            int startY = -drawH;
            int travel = screen.getHeight() + drawH + 80;

            int x = startX - (int) (travel * progress);
            int y = startY + (int) (travel * progress);

            drawShootingStarSprite(x, y, scale);
        }
    }

    private void drawShootingStarSprite(final int posX, final int posY,
            final int scale) {
        for (int row = 0; row < SHOOTING_STAR_SPRITE.length; row++) {
            String line = SHOOTING_STAR_SPRITE[row];
            for (int col = 0; col < line.length(); col++) {
                Color color = switch (line.charAt(col)) {
                    case 'W' -> new Color(255, 255, 255);
                    case 'C' -> new Color(175, 235, 255);
                    case 'B' -> new Color(75, 165, 255);
                    case 'D' -> new Color(35, 85, 195);
                    case 'N' -> new Color(20, 45, 120);
                    default -> null;
                };
                if (color != null) {
                    backBufferGraphics.setColor(color);
                    backBufferGraphics.fillRect(
                            posX + col * scale,
                            posY + row * scale,
                            scale,
                            scale);
                }
            }
        }
    }

    /**
     * Draws game title.
     */
    public void drawTitle(final Screen screen) {
        String titleString = "FRENCHIES SPACE INVADERS";
        String instructionsString =
                "W/S OR ARROWS TO MOVE   -   SPACE TO SELECT";

        backBufferGraphics.setColor(GameColors.TEXT_DIM);
        drawCenteredRegularString(
                screen,
                instructionsString,
                screen.getHeight() - 45);

        long time = System.currentTimeMillis();

        int logoY = 35;
        int titleY = 145;

        int scale = 4;

        int shipX = screen.getWidth() / 2
                - Icon.TITLE_SHIP.getWidth() * scale / 2;

        int shipY = logoY
                + (int) Math.round(Math.sin(time / 400.0) * 3);

        drawIcon(Icon.TITLE_SHIP, shipX, shipY, scale);

        drawIcon(
                (time / 90) % 2 == 0
                        ? Icon.TITLE_FLAME_LONG
                        : Icon.TITLE_FLAME_SHORT,
                shipX,
                shipY + Icon.TITLE_SHIP.getHeight() * scale,
                scale);

        backBufferGraphics.setColor(GameColors.ENEMY_B);
        drawCenteredBigString(screen, titleString, titleY - 1);
        drawCenteredBigString(screen, titleString, titleY + 1);

        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        drawCenteredBigString(screen, titleString, titleY);

        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        drawCenteredRegularString(
                screen,
                "================================",
                titleY + 22);
    }

    /**
     * Draws game results sequentially to prevent overlaps.
     */
    public void drawResults(
            final Screen screen,
            final int score,
            final int livesRemaining,
            final int shipsDestroyed,
            final float accuracy,
            final boolean isNewRecord) {

        int lineHeight = fontRegularMetrics.getHeight();
        int spacing = Math.max(24, (int) (lineHeight * 1.4));
        int currentY = 155;

        backBufferGraphics.setColor(GameColors.TEXT);

        drawCenteredRegularString(
                screen,
                "SCORE ............ " + score,
                currentY);
        currentY += spacing;

        drawCenteredRegularString(
                screen,
                "LIVES ............ " + livesRemaining,
                currentY);
        currentY += spacing;

        drawCenteredRegularString(
                screen,
                "ENEMIES .......... " + shipsDestroyed,
                currentY);
        currentY += spacing;

        drawCenteredRegularString(
                screen,
                String.format("ACCURACY ......... %.2f%%", accuracy * 100),
                currentY);
    }

    /**
     * Draws basic content of game over screen.
     */
    public void drawGameOver(
            final Screen screen,
            final boolean acceptsInput,
            final boolean isNewRecord,
            final boolean gameCleared) {

        String title = gameCleared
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
     */
    public void drawStageFailed(
            final Screen screen,
            final int stage,
            final boolean isNewRecord) {

        backBufferGraphics.setColor(Color.ORANGE);

        drawCenteredRegularString(
                screen,
                "FAILED AT STAGE " + stage,
                122);
    }

    /** Draws the game mode below the results block. */
    public void drawModeLabel(
            final Screen screen,
            final String modeLabel,
            final boolean isNewRecord) {

        int lineHeight = fontRegularMetrics.getHeight();
        int spacing = Math.max(24, (int) (lineHeight * 1.4));
        int modeY = 155 + spacing * 4;

        backBufferGraphics.setColor(GameColors.TEXT_DIM);

        drawCenteredRegularString(
                screen,
                "MODE : " + modeLabel.toUpperCase(),
                modeY);
    }

    /**
     * Draws high score screen title and instructions.
     */
    public void drawHighScoreMenu(final Screen screen) {
        String highScoreString = "High Scores";
        String instructionsString = "Press Esc or click Back to return";

        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        drawCenteredBigString(screen, highScoreString, screen.getHeight() / 8);

        backBufferGraphics.setColor(GameColors.TEXT_DIM);
        drawCenteredRegularString(screen, instructionsString,
                screen.getHeight() / 5);
    }

    /**
     * Draws high scores.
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
     */
    public void drawCenteredRegularString(final Screen screen,
            final String string, final int height) {
        backBufferGraphics.setFont(fontRegular);
        backBufferGraphics.drawString(string, screen.getWidth() / 2
                - fontRegularMetrics.stringWidth(string) / 2, height);
    }

    /**
     * Draws a centered string on big font.
     */
    public void drawCenteredBigString(final Screen screen, final String string,
            final int height) {
        backBufferGraphics.setFont(fontBig);
        backBufferGraphics.drawString(string, screen.getWidth() / 2
                - fontBigMetrics.stringWidth(string) / 2, height);
    }

    /**
     * Countdown to game start.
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

        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        drawCenteredBigString(screen, "SHOP", 50);

        backBufferGraphics.setColor(GameColors.TEXT_DIM);
        drawCenteredRegularString(screen, "UPGRADES & UNLOCKS", 75);

        String credits = Integer.toString(assets.getBalance());
        backBufferGraphics.setColor(GameColors.TEXT);

        int creditsY = 100;
        drawCenteredRegularString(screen, credits, creditsY);

        drawIcon(
                Icon.COIN,
                screen.getWidth() / 2
                        - fontRegularMetrics.stringWidth(credits) / 2
                        - 18,
                creditsY - 13,
                2);

        int cardSize = getShopCardSize(screen);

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

        int actionsY = height - 96;

        drawShopText(
                "BACK (ESC)",
                11,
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

        backBufferGraphics.setColor(
                purchaseSucceeded
                        ? GameColors.HIGHLIGHT
                        : Color.ORANGE);

        drawShopCentered(screen, feedback, height - 70);

        String saveMessage =
                saveStatus == SaveStatus.FAILED
                        ? "Save failed. Progress kept this session."
                        : saveStatus == SaveStatus.SAVED
                                ? "Progress saved."
                                : "";

        backBufferGraphics.setColor(
                saveStatus == SaveStatus.FAILED
                        ? Color.ORANGE
                        : GameColors.TEXT_DIM);

        drawShopCentered(screen, saveMessage, height - 52);

        backBufferGraphics.setColor(GameColors.TEXT_DIM);

        drawShopCentered(
                screen,
                "Up/Down: section   Left/Right: product",
                height - 37);

        drawShopCentered(
                screen,
                "Click a card to buy   WASD/Space also works",
                height - 21);
    }

    public int getShopShelfAt(
            final Screen screen,
            final int mouseX,
            final int mouseY) {

        int cardSize = getShopCardSize(screen);

        if (mouseY >= 140 && mouseY <= 140 + cardSize)
            return 0;

        int unlocksTop = 190 + cardSize;

        if (mouseY >= unlocksTop && mouseY <= unlocksTop + cardSize)
            return 1;

        return -1;
    }

    public int getShopProductAt(
            final Screen screen,
            final List<ShopProduct> products,
            final int selectedIndex,
            final int top,
            final int mouseX,
            final int mouseY) {

        int size = getShopCardSize(screen);

        if (products.isEmpty() || mouseY < top || mouseY > top + size)
            return -1;

        int first = selectedIndex / 3 * 3;
        int end = Math.min(products.size(), first + 3);

        int rowWidth = (end - first) * size + (end - first - 1) * 10;

        int startX = (screen.getWidth() - rowWidth) / 2;

        for (int index = first; index < end; index++) {

            int left = startX + (index - first) * (size + 10);

            if (mouseX >= left && mouseX <= left + size)
                return index;
        }

        return -1;
    }

    public int getShopArrowAt(
            final Screen screen,
            final List<ShopProduct> products,
            final int top,
            final int mouseX,
            final int mouseY) {

        int size = getShopCardSize(screen);
        int centerY = top + size / 2;

        if (products.size() < 2
                || mouseY < centerY - 6
                || mouseY > centerY + 6)
            return 0;

        if (mouseX >= 12 && mouseX <= 19)
            return -1;

        if (mouseX >= screen.getWidth() - 19
                && mouseX <= screen.getWidth() - 12)
            return 1;

        return 0;
    }

    public int getShopActionAt(
            final Screen screen,
            final boolean retryAvailable,
            final int mouseX,
            final int mouseY) {

        int top = screen.getHeight() - 110;
        int bottom = screen.getHeight() - 80;

        if (mouseY < top || mouseY > bottom)
            return -1;

        if (mouseX >= 11 && mouseX <= 131)
            return 0;

        if (retryAvailable
                && mouseX >= screen.getWidth() / 2
                && mouseX <= screen.getWidth() - 24)
            return 1;

        return -1;
    }

    public int getShopCardSize(final Screen screen) {
        return Math.max(
                76,
                Math.min(
                        120,
                        Math.min(
                                (screen.getWidth() - 80) / 3,
                                (screen.getHeight() - 310) / 2)));
    }

    public void drawScreenHeader(
            final Screen screen,
            final String title,
            final String subtitle) {

        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        drawCenteredBigString(screen, title, 55);

        backBufferGraphics.setColor(GameColors.TEXT_DIM);
        drawCenteredRegularString(screen, subtitle, 80);

        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        drawCenteredRegularString(screen, "========================", 95);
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

        backBufferGraphics.setColor(GameColors.UI_PANEL);
        backBufferGraphics.fillRect(x + 1, y + 1, size - 2, size - 2);

        backBufferGraphics.setColor(
                selected
                        ? GameColors.HIGHLIGHT
                        : GameColors.TEXT_DIM);

        backBufferGraphics.drawRect(x, y, size, size);

        boolean owned = assets.getUnlockedContentIds()
                .contains(product.getId());

        boolean available = product.isAvailableByDefault();

        String badge =
                available
                        ? "AVAILABLE"
                        : owned
                                ? "OWNED"
                                : "";

        drawShopText(badge, x + 7, y + 12, 9, GameColors.TEXT_DIM, size - 14);
        drawShopProductIcon(product, x + size / 2, y + 18);

        drawShopText(
                product.getName(),
                x + 9,
                y + 55,
                11,
                selected ? GameColors.HIGHLIGHT : GameColors.TEXT,
                size - 18);

        drawShopDescription(product.getDescription(), x + 9, y + 72, size - 18);

        backBufferGraphics.setColor(GameColors.TEXT_DIM);
        backBufferGraphics.drawLine(x + 9, y + size - 25, x + size - 9, y + size - 25);

        String price =
                available || owned
                        ? "UNLOCKED"
                        : product.getPrice() + " C";

        drawShopText(
                price,
                x + 9,
                y + size - 9,
                11,
                available || owned ? GameColors.TEXT_DIM : GameColors.TEXT,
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

        drawSettings(
                screen,
                SETTINGS_MENU_OPTIONS,
                SETTINGS_MENU_ICONS,
                selectedOption);
    }

    public void drawSettings(
            final Screen screen,
            final String[] options,
            final Icon[] icons,
            final int selectedOption) {

        drawScreenHeader(
                screen,
                "SETTINGS",
                "CONFIGURE YOUR GAME");

        for (int i = 0; i < options.length; i++) {
            boolean selected = i == selectedOption;

            int labelY = MenuLayout.optionY(
                    screen.getHeight(),
                    fontRegularMetrics.getHeight(),
                    i,
                    options.length);

            backBufferGraphics.setColor(
                    selected
                            ? GameColors.HIGHLIGHT
                            : GameColors.TEXT);

            String text = selected
                    ? "> " + options[i].toUpperCase()
                    : options[i].toUpperCase();

            drawCenteredRegularString(
                    screen,
                    text,
                    labelY);

            if (icons != null)
                drawMenuIcon(
                        screen,
                        icons[i],
                        text,
                        labelY,
                        selected);
        }

        backBufferGraphics.setColor(GameColors.TEXT_DIM);

        drawCenteredRegularString(
                screen,
                "ARROWS TO NAVIGATE | SPACE TO SELECT",
                MenuLayout.footerY(screen.getHeight()));
    }

    public void drawControlsSettings(
            final Screen screen,
            final int selectedOption,
            final boolean waitingForKey) {

        String[] labels = getControlsSettingsLabels(
                selectedOption,
                waitingForKey);

        drawScreenHeader(
                screen,
                "CONTROLS",
                "CUSTOMIZE YOUR INPUTS");

        for (int i = 0; i < labels.length; i++) {

            int labelY = MenuLayout.optionY(
                    screen.getHeight(),
                    fontRegularMetrics.getHeight(),
                    i,
                    labels.length);

            backBufferGraphics.setColor(
                    i == selectedOption
                            ? GameColors.HIGHLIGHT
                            : GameColors.TEXT);

            drawCenteredRegularString(
                    screen,
                    labels[i],
                    labelY);
        }

        backBufferGraphics.setColor(GameColors.TEXT_DIM);

        drawCenteredRegularString(
                screen,
                waitingForKey
                        ? "PRESS A KEY | ESC TO CANCEL"
                        : "ARROWS TO NAVIGATE | SPACE TO CHANGE",
                MenuLayout.footerY(screen.getHeight()));
    }

    public void drawGameplaySettings(
            final Screen screen,
            final int selectedOption) {

        String[] options = GAMEPLAY_SETTINGS_OPTIONS;

        drawScreenHeader(
                screen,
                "GAMEPLAY",
                "SELECT DIFFICULTY");

        for (int i = 0; i < options.length; i++) {

            boolean selected = i == selectedOption;

            int labelY = MenuLayout.optionY(
                    screen.getHeight(),
                    fontRegularMetrics.getHeight(),
                    i,
                    options.length);

            backBufferGraphics.setColor(
                    selected
                            ? GameColors.HIGHLIGHT
                            : GameColors.TEXT);

            drawCenteredRegularString(
                    screen,
                    selected
                            ? "> " + options[i].toUpperCase()
                            : options[i].toUpperCase(),
                    labelY);
        }

        backBufferGraphics.setColor(GameColors.TEXT_DIM);

        drawCenteredRegularString(
                screen,
                "ARROWS TO NAVIGATE | SPACE TO SELECT | ESC TO RETURN",
                MenuLayout.footerY(screen.getHeight()));
    }

    /**
     * Draws the audio settings screen.
     */
    public void drawAudioSettings(final Screen screen, final int option,
            final int bgmVolume, final int sfxVolume, final boolean muted) {

        String selectString = "Up/Down: select";
        String adjustString = "Left/Right: adjust  M: mute";
        String returnString = "Press Esc or click Back to return";

        drawScreenHeader(
                screen,
                "AUDIO",
                "SOUND CONFIGURATION");

        String[] optionStrings = { "BGM Volume", "SFX Volume", "Mute" };
        String[] valueStrings = { Integer.toString(bgmVolume),
                Integer.toString(sfxVolume), muted ? "ON" : "OFF" };
        int[] barVolumes = { bgmVolume, sfxVolume };

        int columnWidth = AUDIO_COLUMN_WIDTH;
        int columnLeft = screen.getWidth() / 2 - columnWidth / 2;
        int optionSpacing = MenuLayout.audioOptionSpacing(
                fontRegularMetrics.getHeight());

        int firstOptionY = MenuLayout.spacedOptionY(
                screen.getHeight(),
                optionSpacing,
                0,
                optionStrings.length);
        int muteIndex = optionStrings.length - 1;
        int valueRight = columnLeft + columnWidth;
        int valueLeft = valueRight - fontRegularMetrics.stringWidth("< 100 >");
        int valueCenter = (valueLeft + valueRight) / 2;
        int barGap = AUDIO_BAR_GAP;
        int barHeight = AUDIO_BAR_HEIGHT;

        backBufferGraphics.setFont(fontRegular);
        for (int i = 0; i < optionStrings.length; i++) {
            if (i == option)
                backBufferGraphics.setColor(GameColors.HIGHLIGHT);
            else
                backBufferGraphics.setColor(GameColors.TEXT);
            backBufferGraphics.drawString(optionStrings[i], columnLeft,
                    firstOptionY + optionSpacing * i);
            backBufferGraphics.drawString(valueStrings[i], valueCenter
                    - fontRegularMetrics.stringWidth(valueStrings[i]) / 2,
                    firstOptionY + optionSpacing * i);
            if (i != muteIndex) {
                backBufferGraphics.drawString("<", valueLeft,
                        firstOptionY + optionSpacing * i);
                backBufferGraphics.drawString(">", valueRight
                        - fontRegularMetrics.stringWidth(">"),
                        firstOptionY + optionSpacing * i);
            }
            if (muted && i != muteIndex) {
                int numberWidth = fontRegularMetrics
                        .stringWidth(valueStrings[i]);
                backBufferGraphics.fillRect(valueCenter - numberWidth / 2 - 2,
                        firstOptionY + optionSpacing * i
                                - fontRegularMetrics.getAscent() / 2,
                        numberWidth + 4, 2);
            }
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

        backBufferGraphics.setColor(GameColors.TEXT_DIM);

        int backButtonY = screen.getHeight() - 60;
        int lineHeight = fontRegularMetrics.getHeight();

        drawCenteredRegularString(
                screen,
                selectString,
                backButtonY - lineHeight * 2);

        drawCenteredRegularString(
                screen,
                adjustString,
                backButtonY - lineHeight);

        drawCenteredRegularString(
                screen,
                returnString,
                screen.getHeight() - 24);
    }

    private void drawVolumeBar(final int positionX, final int positionY,
            final int width, final int height, final int volume,
            final Color color) {
        backBufferGraphics.setColor(GameColors.UI_PANEL);
        backBufferGraphics.fillRect(positionX, positionY, width, height);

        backBufferGraphics.setColor(color);
        backBufferGraphics.fillRect(positionX, positionY,
                width * volume / 100, height);
    }

    private void drawFallingLaser(final Entity entity, final int positionX,
            final int positionY) {
        int w = entity.getWidth();
        int h = entity.getHeight();
        boolean blink = (System.currentTimeMillis() / 150) % 2 == 0;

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

        int headTop = positionY + h - 8;
        int[] xs = { positionX + 1, positionX + w - 1, positionX + w / 2 };
        int[] ys = { headTop, headTop, positionY + h };
        backBufferGraphics.setColor(blink ? GameColors.TEXT : Color.YELLOW);
        backBufferGraphics.fillPolygon(xs, ys, 3);
    }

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

    public void drawGrenadeItem(final int x, final int y) {
        backBufferGraphics.setColor(GameColors.TEXT);
        drawSprite(ClusterGrenadeItem.getSprite(), x, y);
    }

    public void drawGrenade(final Grenade grenade) {
        Graphics g = backBufferGraphics;
        int x = grenade.getPositionX();
        int y = grenade.getPositionY();
        int w = grenade.getWidth();
        int h = grenade.getHeight();

        g.setColor(new Color(255, 140, 0, 50));
        g.fillOval(x - 10, y - 10, w + 20, h + 20);
        g.setColor(new Color(255, 170, 0, 100));
        g.fillOval(x - 5, y - 5, w + 10, h + 10);

        g.setColor(grenade.getColor());
        drawSprite(Grenade.getSprite(), x, y);
    }

    public void drawGrenadeFragment(final GrenadeFragment fragment) {
        Graphics g = backBufferGraphics;
        int x = fragment.getPositionX();
        int y = fragment.getPositionY();
        int cx = x + fragment.getWidth() / 2;
        int cy = y + fragment.getHeight() / 2;

        double fade = 1.0 - 0.6 * fragment.getProgress();
        g.setColor(new Color(255, 140, 0, (int) (60 * fade)));
        g.fillOval(cx - 11, cy - 11, 22, 22);
        g.setColor(new Color(255, 190, 0, (int) (110 * fade)));
        g.fillOval(cx - 7, cy - 7, 14, 14);

        g.setColor(fragment.getColor());
        drawSprite(GrenadeFragment.getSprite(), x, y);
        g.setColor(GameColors.TEXT);
        g.fillRect(cx - 1, cy - 1, 2, 2);
    }

    public void drawGrenadeCount(final Screen screen, final int grenades) {
        if (grenades <= 0) {
            return;
        }
        backBufferGraphics.setFont(fontRegular);
        backBufferGraphics.setColor(Color.ORANGE);
        backBufferGraphics.drawString("GRENADE [G] x" + grenades, HUD_MARGIN, HUD_HEIGHT + 22);
    }

    /**
     * Draws the names of the active buffs, top right, below the gauge.
     */
    public void drawBuffs(final Screen screen, final List<String> lines) {
        backBufferGraphics.setFont(fontRegular);
        backBufferGraphics.setColor(Color.CYAN);
        int y = HUD_HEIGHT + 44;
        for (String line : lines) {
            int textWidth = backBufferGraphics.getFontMetrics().stringWidth(line);
            backBufferGraphics.drawString(line,
                    screen.getWidth() - textWidth - HUD_MARGIN, y);
            y += fontRegularMetrics.getHeight() + 2;
        }
    }

    /**
     * Draws a blinking message below the top bar when the Orbital Annihilator
     * is ready to be used, avoiding collisions with side buffs.
     */
    public void drawAnnihilatorReady(final Screen screen) {
        boolean blink = (System.currentTimeMillis() / 300) % 2 == 0;
        backBufferGraphics.setColor(blink ? Color.RED : GameColors.TEXT);
        drawCenteredRegularString(screen, "HOLD SPACE = LASER", HUD_HEIGHT + 22);
    }

    public void drawShield(final Screen screen, final Entity ship) {
        backBufferGraphics.setColor(new Color(0, 200, 255, 120));

        int padding = 4;
        int x = ship.getPositionX() - padding;
        int y = ship.getPositionY() - padding;
        int width = ship.getWidth() + (padding * 2);
        int height = ship.getHeight() + (padding * 2);

        backBufferGraphics.fillOval(x, y, width, height);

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
        int lineHeight = fontRegularMetrics.getHeight();
        int spacing = Math.max(24, (int) (lineHeight * 1.4));
        int startY = 155 + spacing * 5 + 10;
        drawNameInputAt(screen, name, nameCharSelected, startY, lineHeight + 4);
    }

    private void drawNameInputAt(final Screen screen, final char[] name,
            final int nameCharSelected, final int y, final int spacing) {
        String newRecordString = "★ New Record! ★";
        String introduceNameString = "ENTER YOUR NAME:";

        backBufferGraphics.setColor(GameColors.HIGHLIGHT);
        drawCenteredRegularString(screen, newRecordString, y);
        backBufferGraphics.setColor(GameColors.TEXT);
        drawCenteredRegularString(screen, introduceNameString, y + spacing * 2);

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

            backBufferGraphics.drawString(Character.toString(name[i]),
                    positionX, y + spacing * 3);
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

    /**
     * Draws achievements in a compact 2-line format per item so they fit cleanly
     * above the footer without overflowing.
     */
    public void drawAchievementList(final Screen screen,
            final RecordsService service, int y) {
        int lineHeight = fontRegularMetrics.getHeight();
        // Laisse la place au bouton Back dessiné à screen.getHeight() - 60
        int maxBottom = screen.getHeight() - 95;

        for (Achievement achievement : Achievement.values()) {
            if (y + lineHeight > maxBottom) {
                break;
            }
            Long unlocked = service.getUnlockTime(achievement);
            backBufferGraphics.setColor(
                    unlocked == null ? GameColors.TEXT : GameColors.HIGHLIGHT);

            String title = achievement.getName()
                    + (unlocked == null ? " [LOCKED]" : " [UNLOCKED]");
            drawCenteredRegularString(screen, title, y);

            backBufferGraphics.setColor(GameColors.TEXT_DIM);
            drawCenteredRegularString(
                    screen,
                    achievement.getCondition(),
                    y + lineHeight + 2);

            y += lineHeight * 2 + 12;
        }
    }

    /**
     * Returns the baseline of a main menu entry positioned cleanly below the title.
     */
    private int menuLabelY(final Screen screen, final int index) {
        int topStart = 205;
        int bottomEnd = MenuLayout.footerY(screen.getHeight()) - 25;
        int available = Math.max(MENU_LABELS.length * 24, bottomEnd - topStart);
        int spacing = Math.min(34, available / MENU_LABELS.length);

        return topStart + index * spacing;
    }

    public void drawMenu(final Screen screen, final int option) {

        for (int i = 0; i < MENU_LABELS.length; i++) {

            boolean selected = option == MENU_CODES[i];

            int labelY = menuLabelY(screen, i);

            if (selected) {

                drawMenuHighlight(screen, i, labelY);

                backBufferGraphics.setColor(GameColors.HIGHLIGHT);

            } else {

                backBufferGraphics.setColor(GameColors.TEXT);
            }

            drawCenteredRegularString(
                    screen,
                    MENU_LABELS[i],
                    labelY);

            drawMenuIcon(
                    screen,
                    MENU_ICONS[i],
                    MENU_LABELS[i],
                    labelY,
                    selected);
        }
    }

    private void drawMenuHighlight(final Screen screen, final int index,
            final int labelY) {
        int textWidth = fontRegularMetrics.stringWidth(MENU_LABELS[index]);
        int left = screen.getWidth() / 2 - textWidth / 2
                - MENU_ICONS[index].getWidth() * 2 - 18;
        int right = screen.getWidth() / 2 + textWidth / 2 + 10;
        int top = labelY - fontRegularMetrics.getAscent() - 4;
        int height = fontRegularMetrics.getAscent()
                + fontRegularMetrics.getDescent() + 8;
        int pulse = (int) Math.round(
                Math.sin(System.currentTimeMillis() / 200.0) * 20);

        backBufferGraphics.setColor(new Color(0, 255, 0, 40 + pulse));
        backBufferGraphics.fillRect(left, top, right - left, height);
        backBufferGraphics.setColor(new Color(0, 255, 0, 150));
        backBufferGraphics.drawRect(left, top, right - left, height);
    }

    public int getMenuOptionAt(final Screen screen,
            final int mouseX, final int mouseY) {
        if (fontRegularMetrics == null)
            return -1;

        for (int i = 0; i < MENU_LABELS.length; i++) {
            int textWidth = fontRegularMetrics.stringWidth(MENU_LABELS[i]);
            int left = screen.getWidth() / 2 - textWidth / 2;
            int baseline = menuLabelY(screen, i);
            int top = baseline - fontRegularMetrics.getAscent();
            int bottom = baseline + fontRegularMetrics.getDescent();

            if (mouseX >= left && mouseX <= left + textWidth
                    && mouseY >= top && mouseY <= bottom)
                return MENU_CODES[i];
        }

        return -1;
    }

    public int getSettingsMenuOptionAt(final Screen screen,
            final int mouseX, final int mouseY) {

        if (fontRegularMetrics == null)
            return -1;

        int fontHeight = fontRegularMetrics.getHeight();

        return getCenteredOptionAt(
                screen,
                SETTINGS_MENU_OPTIONS,
                MenuLayout.optionY(
                        screen.getHeight(),
                        fontHeight,
                        0,
                        SETTINGS_MENU_OPTIONS.length),
                MenuLayout.optionSpacing(fontHeight),
                mouseX,
                mouseY);
    }

    public int getControlsSettingsOptionAt(final Screen screen,
            final int selectedOption, final boolean waitingForKey,
            final int mouseX, final int mouseY) {

        if (fontRegularMetrics == null)
            return -1;

        String[] labels = getControlsSettingsLabels(selectedOption,
                waitingForKey);

        int fontHeight = fontRegularMetrics.getHeight();

        return getCenteredOptionAt(screen, labels,
                MenuLayout.optionY(screen.getHeight(),
                        fontHeight, 0, labels.length),
                MenuLayout.optionSpacing(fontHeight),
                mouseX, mouseY);
    }

    public int getGameplaySettingsOptionAt(final Screen screen,
            final int mouseX, final int mouseY) {

        if (fontRegularMetrics == null)
            return -1;

        int fontHeight = fontRegularMetrics.getHeight();

        return getCenteredOptionAt(screen, GAMEPLAY_SETTINGS_OPTIONS,
                MenuLayout.optionY(screen.getHeight(),
                        fontHeight, 0, GAMEPLAY_SETTINGS_OPTIONS.length),
                MenuLayout.optionSpacing(fontHeight),
                mouseX, mouseY);
    }

    public int getAudioSettingsOptionAt(final Screen screen,
            final int optionCount, final int mouseX, final int mouseY) {
        if (fontRegularMetrics == null)
            return -1;

        int columnLeft = screen.getWidth() / 2 - AUDIO_COLUMN_WIDTH / 2;
        int optionSpacing = MenuLayout.audioOptionSpacing(
                fontRegularMetrics.getHeight());

        int firstOptionY = MenuLayout.spacedOptionY(
                screen.getHeight(), optionSpacing, 0, optionCount);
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

    public int getAudioVolumeAt(final Screen screen, final int option,
            final int mouseX, final int mouseY) {
        if (fontRegularMetrics == null || option < 0 || option >= 2)
            return -1;

        int barLeft = screen.getWidth() / 2 - AUDIO_COLUMN_WIDTH / 2;
        int optionSpacing = MenuLayout.audioOptionSpacing(
                fontRegularMetrics.getHeight());
        int firstOptionY = MenuLayout.spacedOptionY(
                screen.getHeight(), optionSpacing, 0, AUDIO_OPTION_COUNT);
        int barTop = firstOptionY + optionSpacing * option + AUDIO_BAR_GAP;

        if (mouseX < barLeft || mouseX >= barLeft + AUDIO_COLUMN_WIDTH
                || mouseY < barTop || mouseY >= barTop + AUDIO_BAR_HEIGHT)
            return -1;

        return (mouseX - barLeft) * 100 / (AUDIO_COLUMN_WIDTH - 1);
    }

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
                tab == 0 ? "RUN RECORDS" : "ACHIEVEMENTS",
                "PLAYER PROGRESS");

        int lineHeight = fontRegularMetrics.getHeight();

        if (tab == 0) {
            int y = 135;

            /*
             * PERSONAL BESTS
             */
            backBufferGraphics.setColor(GameColors.HIGHLIGHT);
            drawCenteredRegularString(screen, "PERSONAL BESTS", y);

            y += lineHeight + 8;
            backBufferGraphics.setColor(GameColors.TEXT);

            if (service.getRecordCount() == 0) {
                drawCenteredRegularString(screen, "NO COMPLETED RUNS YET", y);
            } else {
                drawCenteredRegularString(
                        screen,
                        "HIGHEST SCORE : " + service.getHighestScore(),
                        y);
                y += lineHeight + 5;

                drawCenteredRegularString(
                        screen,
                        "MOST ENEMIES : " + service.getMostEnemiesDefeated(),
                        y);
                y += lineHeight + 5;

                drawCenteredRegularString(
                        screen,
                        String.format("LONGEST SURVIVAL : %.1f S",
                                service.getLongestSurvivalMillis() / 1000.0),
                        y);
            }

            /*
             * TOP COMPLETED RUNS
             */
            y += lineHeight * 2 + 4;

            backBufferGraphics.setColor(GameColors.HIGHLIGHT);
            drawCenteredRegularString(screen, "TOP COMPLETED RUNS", y);

            y += lineHeight + 8;
            backBufferGraphics.setColor(GameColors.TEXT);

            List<RunRecord> runs = service.getTopRuns();

            if (runs.isEmpty()) {
                drawCenteredRegularString(screen, "NO COMPLETED RUNS YET", y);
            } else {
                int index = 1;
                int maxBottom = screen.getHeight() - 90;

                for (RunRecord run : runs) {
                    if (index > 5 || y > maxBottom) {
                        break;
                    }
                    drawCenteredRegularString(
                            screen,
                            String.format(
                                    "#%d %d PTS | %d ENEMIES | %.1f S",
                                    index++,
                                    run.getScore(),
                                    run.getEnemiesDefeated(),
                                    run.getActiveDurationMillis() / 1000.0),
                            y);
                    y += lineHeight + 5;
                }
            }

        } else {
            drawAchievementList(screen, service, 135);
        }

        /*
         * FOOTER
         */
        String status = service.getSaveError();

        String message =
                status == null
                        ? (service.getLoadWarning() == null
                                ? "PROFILE READY"
                                : "PROFILE RESTORED FROM BACKUP")
                        : (status.startsWith("Saving")
                                ? "SAVING PROFILE..."
                                : "PROFILE ERROR");

        backBufferGraphics.setColor(GameColors.TEXT_DIM);
        drawCenteredRegularString(
                screen,
                message,
                screen.getHeight() - 25);
    }
    public void drawParticles(final vfx.ParticleSystem particleSystem) {
        for (vfx.Particle p : particleSystem.getParticles()) {
            backBufferGraphics.setColor(p.getColor());
            backBufferGraphics.fillRect(p.getX(), p.getY(), p.getSize(),
                    p.getSize());
        }
    }

    public void drawFloatingScores(final FloatingScoreHud hud, final Screen screen) {
        hud.draw((java.awt.Graphics2D) backBufferGraphics,
                screen.getWidth(), screen.getHeight());
    }

    private int shipSelectionStartY(final Screen screen) {
        return 165;
    }

    private int getShipSelectionSpacing(final Screen screen, final int count) {
        int topMargin = 140;
        int bottomMargin = 65;
        int availableHeight = screen.getHeight() - topMargin - bottomMargin;
        return Math.max(78, Math.min(95, availableHeight / Math.max(1, count)));
    }

    /**
     * Draws the ship selection screen with dynamic vertical spacing.
     */
    public void drawShipSelection(
            final Screen screen,
            final ShipType[] shipTypes,
            final int selectedIndex) {

        String instructionsString =
                Core.getShopController()
                        .isShipAvailable(shipTypes[selectedIndex])
                        ? "SPACE TO SELECT | ESC TO GO BACK"
                        : "UNLOCK THIS SHIP IN THE SHOP | ESC TO GO BACK";

        drawScreenHeader(
                screen,
                "SELECT SHIP",
                "CHOOSE YOUR SPACECRAFT");

        int startY = shipSelectionStartY(screen);
        int spacing = getShipSelectionSpacing(screen, shipTypes.length);

        for (int i = 0; i < shipTypes.length; i++) {

            ShipType type = shipTypes[i];
            boolean isSelected = (i == selectedIndex);
            boolean available = Core.getShopController().isShipAvailable(type);
            int itemY = startY + i * spacing;

            if (!available) {
                int scale = 2;
                drawIcon(
                        Icon.LOCK,
                        screen.getWidth() / 2
                                - Icon.LOCK.getWidth() * scale / 2,
                        itemY - 42,
                        scale,
                        GameColors.TEXT_DIM);
            } else {
                Ship previewShip = new Ship(
                        screen.getWidth() / 2 - 13,
                        itemY - 35,
                        type);

                drawEntity(
                        previewShip,
                        screen.getWidth() / 2 - 13,
                        itemY - 35);
            }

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
                    itemY);

            String stats = String.format(
                    "SPD %d | HP %d | RLD %d",
                    type.getSpeed(),
                    type.getMaxLives(),
                    type.getShootingInterval());

            backBufferGraphics.setColor(GameColors.TEXT_DIM);

            drawCenteredRegularString(
                    screen,
                    stats,
                    itemY + fontRegularMetrics.getHeight() + 2);
        }

        backBufferGraphics.setColor(GameColors.TEXT_DIM);

        drawCenteredRegularString(
                screen,
                instructionsString,
                screen.getHeight() - 90);
    }

    /**
     * Returns the index of the ship under the mouse cursor (including icon, name, and stats).
     */
    public int getShipSelectionOptionAt(final Screen screen,
            final ShipType[] shipTypes, final int mouseX, final int mouseY) {

        if (fontRegularMetrics == null) {
            return -1;
        }

        int startY = shipSelectionStartY(screen);
        int spacing = getShipSelectionSpacing(screen, shipTypes.length);

        for (int i = 0; i < shipTypes.length; i++) {
            int baseline = startY + i * spacing;

            int top = baseline - 44;
            int bottom = baseline + fontRegularMetrics.getHeight() + fontRegularMetrics.getDescent() + 4;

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

        drawScreenHeader(
                screen,
                "HANGAR",
                "CUSTOMIZE YOUR SHIP");

        for (int i = 0; i < HANGAR_LABELS.length; i++) {

            boolean selected = i == selectedOption;

            backBufferGraphics.setColor(
                    selected
                            ? GameColors.HIGHLIGHT
                            : GameColors.TEXT);

            drawCenteredRegularString(
                    screen,
                    selected
                            ? "> " + HANGAR_LABELS[i]
                            : HANGAR_LABELS[i],
                    HANGAR_FIRST_Y + i * HANGAR_SPACING);
        }

        backBufferGraphics.setColor(GameColors.TEXT_DIM);

        drawCenteredRegularString(
                screen,
                "ARROWS TO NAVIGATE | SPACE TO SELECT",
                screen.getHeight() - 45);

        drawCenteredRegularString(
                screen,
                "ESC TO RETURN",
                screen.getHeight() - 22);
    }

    public int getHangarMenuOptionAt(
            final Screen screen,
            final int mouseX,
            final int mouseY) {

        if (fontRegularMetrics == null) {
            return -1;
        }

        return getCenteredOptionAt(
                screen,
                HANGAR_LABELS,
                HANGAR_FIRST_Y,
                HANGAR_SPACING,
                mouseX,
                mouseY);
    }

    private int gameModeFirstY(final Screen screen) {
        return Math.max(215, screen.getHeight() / 2 + fontRegularMetrics.getHeight() * 2);
    }

    public void drawGameModeMenu(final Screen screen, final int option) {

        int spacing = fontRegularMetrics.getHeight() * 3 / 2;

        int firstY = gameModeFirstY(screen);

        drawTitle(screen);

        for (int i = 0; i < GAME_MODE_LABELS.length; i++) {

            boolean selected = (i == option);

            int labelY = firstY + i * spacing;

            backBufferGraphics.setColor(
                    selected
                            ? GameColors.HIGHLIGHT
                            : GameColors.TEXT);

            drawCenteredRegularString(
                    screen,
                    selected
                            ? "> " + GAME_MODE_LABELS[i]
                            : GAME_MODE_LABELS[i],
                    labelY);
        }
    }

    public int getGameModeOptionAt(final Screen screen, final int mouseX,
            final int mouseY) {
        if (fontRegularMetrics == null)
            return -1;

        return getCenteredOptionAt(
                screen,
                GAME_MODE_LABELS,
                gameModeFirstY(screen),
                fontRegularMetrics.getHeight() * 3 / 2,
                mouseX,
                mouseY);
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

        backBufferGraphics.setColor(GameColors.HIGHLIGHT);

        drawCenteredBigString(
                screen,
                colorName.toUpperCase(),
                screen.getHeight() / 2 + 55);

        backBufferGraphics.setColor(GameColors.TEXT_DIM);

        drawCenteredRegularString(
                screen,
                "LEFT / RIGHT TO CHANGE",
                screen.getHeight() - 90);

        drawCenteredRegularString(
                screen,
                "ESC TO RETURN",
                screen.getHeight() - 24);
    }
}
