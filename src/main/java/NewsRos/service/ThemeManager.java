package NewsRos.service;

/**
 * Тема оформления. Для тёмной темы используется -fx-base на корневом узле:
 * JavaFX сам перекрашивает все стандартные контролы и подбирает цвет текста,
 * так что подписи не «теряются» на тёмном фоне.
 */
public class ThemeManager {

    private boolean darkMode = false;

    public boolean isDarkMode() { return darkMode; }

    public void toggle() { darkMode = !darkMode; }

    public String getRootStyle() {
        return darkMode
                ? "-fx-base: #2b2b2b; -fx-background-color: #1e1e1e;"
                : "-fx-background-color: #ffffff;";
    }

    public String getMenuColor() { return darkMode ? "#2b2b2b" : "#f0f0f0"; }

    public String getTopBarColor() { return darkMode ? "#111827" : "#1e3a8a"; }
}
