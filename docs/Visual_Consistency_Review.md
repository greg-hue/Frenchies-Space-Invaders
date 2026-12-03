# Visual consistency review

Related Jira ticket: SCRUM-27 (Story 4 - Visual Consistency).

This review lists the visual inconsistencies found across the game screens.
It is the input for SCRUM-25 (common UI colors, fonts and button styles) and
for the screen-specific improvements of Story 3 and Story 4.

## Scope

All menu and in-game screens drawn by `engine.DrawManager` were reviewed by
reading the drawing code and by running the game.

| Screen | Drawing method |
|---|---|
| Title / main menu | `drawTitle`, `drawMenu` |
| Game mode | `drawGameModeMenu` |
| Settings | `drawSettingsMenu` |
| Audio settings | `drawAudioSettings` |
| Controls settings | `drawControlsSettings` |
| Gameplay settings | `drawGameplaySettings` |
| Shop | `drawShop`, `drawShopShelf`, `drawShopCard` |
| Hangar | `drawHangarMenu`, `drawShipSelection` |
| High scores / records | `drawHighScoreMenu`, `drawHighScores`, `drawRecordsPage` |
| Achievements | `drawAchievementList`, `drawAchievementResults` |
| In-game HUD | `drawScore`, `drawLives`, `drawCredits`, `drawLevel`, `drawBuffs` |
| Pause / game over | `drawPaused`, `drawGameOver` |

## Findings

### 1. Two color systems are used at the same time

`engine.GameColors` defines a shared palette (`TEXT`, `TEXT_DIM`,
`HIGHLIGHT`, ...), but almost every screen still uses the default Java colors
(`Color.GREEN`, `Color.WHITE`, `Color.GRAY`).

- `drawPaused` is the only screen in `DrawManager` that uses `GameColors`.
- `GameColors` is mostly used by sprites and icons (`vfx.Icon`,
  `vfx.RankBadge`, `vfx.ShipSprites`, `entity.EnemyShip`).
- Result: menu text is pure white `#FFFFFF` and pure green `#00FF00`, while
  icons and the pause screen use the softer palette (`#E8EAF6`, `#48DC78`).

### 2. Selected option feedback differs between screens

| Screen | Selected option | Other options |
|---|---|---|
| Main menu, Game mode, Settings, Controls, Gameplay, Hangar | Green text | White text |
| Audio settings | Green text and green volume bar | White text and bar |
| Shop | Green text and card border | White / gray text |

Only the color changes: there is no marker or background to show the
selection, so the selected option is hard to see for color-blind players.

### 3. Accent colors are not shared

- Shop failure messages and the grenade counter use `Color.ORANGE`, while
  the palette already has `GameColors.EXPLOSION_ORANGE` and
  `GameColors.ICON_COIN`.
- Warnings and failures use `Color.RED` (`drawStageFailed`,
  `drawAchievementResults`, `drawAnnihilatorGauge`) instead of
  `GameColors.DAMAGE`.
- The HUD buffs list uses `Color.CYAN`, which is not part of the palette.

### 4. Title position is not consistent

| Screen | Title height |
|---|---|
| Settings, Controls, Gameplay, Hangar | `height / 5` |
| Audio settings, High scores | `height / 8` |
| Title, Game mode | `height / 3` |
| Shop | fixed `34` px |

### 5. Help text format is not consistent

| Screen | Help text |
|---|---|
| Settings, Gameplay | `Up/Down: select  Space: confirm` |
| Controls | `Up/Down: select  Space: change` |
| Audio settings | `Up/Down: select` + `Press Esc to return` |
| Hangar | `Up/Down: select   Space/Enter: confirm` + `Esc: main menu` |
| Shop | `Up/Down: section   Left/Right: product` + `Back (Esc)` |
| Game over | `Space: play again   Esc: menu` |

The separator (two or three spaces), the confirm keys and the way to show the
Escape key change from one screen to another. Settings, Controls and Gameplay
do not tell the player how to go back.

### 6. Fonts

Only two font sizes are loaded (`fontRegular` 14 and `fontBig` 24), which is
consistent. The Shop is the exception: it draws text with custom sizes
through `drawShopText`.

## Recommendations

1. SCRUM-25: add the missing shared UI colors to `GameColors` (accent,
   warning) and document the font sizes and the selected option
   style.
2. Replace `Color.GREEN`, `Color.WHITE` and `Color.GRAY` in menu screens with
   `GameColors.HIGHLIGHT`, `GameColors.TEXT` and `GameColors.TEXT_DIM`,
   starting with the Settings menu (SCRUM-22).
3. Use the same selected option style everywhere: highlighted text and the
   same marker for every menu.
4. Use one title height for all menu screens (`height / 5`) and one help text
   line at `height / 8 * 7` with the format `Up/Down: select  Space: confirm  Esc: back`.
