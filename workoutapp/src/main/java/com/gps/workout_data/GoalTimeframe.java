package com.gps.workout_data;

/**
 * Enum representing the timeframe classification of goals
 */
public enum GoalTimeframe {
    SHORT_TERM("Short-term", 90),    // Up to 3 months
    LONG_TERM("Long-term", 365);     // 3 months to 1 year
    
    private final String displayName;
    private final int defaultDays;
    
    GoalTimeframe(String displayName, int defaultDays) {
        this.displayName = displayName;
        this.defaultDays = defaultDays;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public int getDefaultDays() {
        return defaultDays;
    }
    
    /**
     * Determines timeframe based on number of days
     */
    public static GoalTimeframe fromDays(int days) {
        return days <= 90 ? SHORT_TERM : LONG_TERM;
    }
}
