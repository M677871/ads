
package app;

/*
----------------
Class Description:
Represents the main application entry point for ConnectHub.

Main Responsibility:
Its main responsibility is to start the program by opening the main menu.

Important Data Members:
This class does not store project data because it only forwards control to the user interface layer.

Project Role:
It fits into the overall project as the launcher for the full console-based social media backend simulator.
----------------
*/
public final class ConnectHubApp {
    /*
    ----------------
    Description:
    Creates a new ConnectHubApp object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new ConnectHubApp instance is created with its internal fields initialized.
    ----------------
    */
    private ConnectHubApp() {
        // Entry-point holder.
    }

    /*
    ----------------
    Description:
    Starts the ConnectHub application by opening the main menu.

    Pre-condition:
    None.

    Post-condition:
    The main menu starts running for the user.
    ----------------
    */
    public static void main(String[] args) {
        new MainMenu().start();
    }
}
