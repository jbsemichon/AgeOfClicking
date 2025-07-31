package com.jb.ageofclicking;

public interface Constants {

    long TAP_DELAY = 10L;
    long TAP_DURATION = 50L;
    long DELAY_BETWEEN_STEPS = 500L;                            // Delay in milliseconds between each step of a strategy

    int GAME_DURATION = 85;
    int CLICKER_OVERLAY_HEIGHT_PX = 300;

    int SCREEN_CAPTURE_REQUEST = 12345;
    long IMAGE_CHECK_INTERVAL = 1000L;

    String CLICKER_CHANNEL_ID = "1";
    String MEDIA_PROJECTION_CHANNEL_ID = "2";

    String START_BUTTON_COLOUR = "#00A3FF";
    String CLOSE_BUTTON_COLOUR = "#F9585F";

    String SHARED_STORE_NAME = "com.jb.ageofclicking.PIXEL_STORE";
    String SHARED_STORAGE_PIXEL_KEY = "PIXEL";


}
