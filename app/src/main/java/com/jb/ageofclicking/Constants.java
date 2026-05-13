package com.jb.ageofclicking;

public interface Constants {

    long TAP_DELAY = 10L;
    long TAP_DURATION = 50L;
    long DELAY_BETWEEN_STEPS = 500L;                            // Delay in milliseconds between each step of a strategy
    long ITEM_UPGRADE_PAUSE = 500L;                             // Delay between taps when upgrading items
    long NEW_IMAGE_WAIT_DURATION = 200L;                        // Time to wait in between checks for new images
    long DUNGEON_START_DELAY = 1500L;                           // Delay after a dungeon's start button is pressed

    int GAME_DURATION = 85;
    int CLICKER_OVERLAY_HEIGHT_PX = 300;

    int SCREEN_CAPTURE_REQUEST = 12345;
    long IMAGE_CHECK_INTERVAL = 1000L;                          // Delay to wait before reading the screen again for a new image

    String CLICKER_CHANNEL_ID = "1";
    String MEDIA_PROJECTION_CHANNEL_ID = "2";

    String BLUE_BUTTON_COLOUR = "#00A3FF";                      // Colour of the continue button in regular battles
    String FAINT_BLUE_BUTTON_COLOUR = "#8CB7B5";                // Colour of the continue button in the race event
    String CLOSE_BUTTON_COLOUR = "#F9585F";
    String NORMAL_WAVE_COLOUR = "#42495C";
    String FINAL_WAVE_COLOUR = "#D05353";
    String ITEM_UPGRADABLE_COLOUR = "#FF0000";
    String ITEM_EQUIPPED_UPGRADABLE_COLOUR = "#29E228";
    String ITEM_NON_EQUIPPED_UPGRADABLE_COLOUR = "#22FF00";

    String SHARED_STORE_NAME = "com.jb.ageofclicking.PIXEL_STORE";
    String SHARED_STORAGE_PIXEL_KEY_END_GAME = "END_GAME_PIXEL";
    String SHARED_STORAGE_PIXEL_KEY_WAVE_ANNOUNCEMENT = "WAVE_ANNOUNCEMENT_PIXEL";
    String SHARED_STORAGE_PIXEL_KEY_ITEM_UPGRADE_BUTTON = "ITEM_UPGRADE_BUTTON_PIXEL";


}
