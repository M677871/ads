
package app;

/*
----------------
Class Description:
Represents the shared configuration constants used by the console application.

Main Responsibility:
Its main responsibility is to keep menu limits and default display sizes in one place.

Important Data Members:
Important data members include constants such as the application title and default limits for feeds, trends, and suggestions.

Project Role:
It fits into the overall project as a central source of settings used by the main menu layer.
----------------
*/
public final class AppConfig {
    public static final String APP_TITLE = "ConnectHub Backend";
    public static final int MENU_MIN_OPTION = 0;
    public static final int MENU_MAX_OPTION = 21;
    public static final int DEFAULT_FEED_LIMIT = 20;
    public static final int DEFAULT_TRENDING_LIMIT = 10;
    public static final int DEFAULT_SUGGESTION_LIMIT = 5;

    /*
    ----------------
    Description:
    Creates a new AppConfig object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new AppConfig instance is created with its internal fields initialized.
    ----------------
    */
    private AppConfig() {
        // Utility class.
    }
}
