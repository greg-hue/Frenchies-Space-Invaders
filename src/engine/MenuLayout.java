
package engine;

public final class MenuLayout {

    private MenuLayout() {
    }

    public static int titleY(int screenHeight) {
        return screenHeight / 5;
    }

    public static int optionSpacing(int fontHeight) {
        return fontHeight * 2;
    }

    public static int optionY(int screenHeight, int fontHeight,
                              int optionIndex, int optionCount) {

        return spacedOptionY(screenHeight, optionSpacing(fontHeight),
                optionIndex, optionCount);
    }

    public static int spacedOptionY(int screenHeight, int spacing,
                                    int optionIndex, int optionCount) {

        int centerY = screenHeight / 2;
        int startY = centerY - ((optionCount - 1) * spacing) / 2;

        return startY + optionIndex * spacing;
    }

    public static int audioOptionSpacing(int fontHeight) {
        return fontHeight * 4;
    }

    public static int footerY(int screenHeight) {
        return screenHeight * 9 / 10;
    }
}
