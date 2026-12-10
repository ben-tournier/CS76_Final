package gameClasses;

// A chess clock: each player has their own amount of time for the whole game.
// Only the player whose turn it is uses up time (see game.tickClock). A player who runs out of time loses.
public class chessClock {

    // How much time each player has left, in milliseconds.
    private long whiteTimeLeft;
    private long blackTimeLeft;

    // minutesEach is how long each player gets for the whole game, e.g. 5 for a five minute game.
    public chessClock(int minutesEach) {
        whiteTimeLeft = minutesEach * 60 * 1000L;
        blackTimeLeft = whiteTimeLeft;
    }

    // Returns how much time the passed side has left, in milliseconds. Never less than 0.
    public long getTimeLeft(boolean forWhite) {
        if (forWhite) {return whiteTimeLeft;}
        return blackTimeLeft;
    }

    // Takes the passed amount of time away from the passed side.
    // Returns true if that side has now run out of time.
    public boolean useTime(boolean forWhite, long milliseconds) {
        if (forWhite) {
            whiteTimeLeft = Math.max(0, whiteTimeLeft - milliseconds);
        }
        else {
            blackTimeLeft = Math.max(0, blackTimeLeft - milliseconds);
        }

        return getTimeLeft(forWhite) == 0;
    }

    // Converts an amount of time to minutes and seconds, e.g. 65000 milliseconds -> "1:05".
    // Rounds up, so the clock only shows 0:00 once the time has really run out.
    public static String formatTime(long milliseconds) {
        long totalSeconds = (milliseconds + 999) / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        String secondsText = "" + seconds;
        if (seconds < 10) {
            secondsText = "0" + seconds;
        }

        return minutes + ":" + secondsText;
    }
}
