package com.jb.ageofclicking;

public interface Coordinates {

    int ARBITRARY_SCREEN_POSITION_X = 200;
    int ARBITRARY_SCREEN_POSITION_Y = 1300;

    int TIMELINE_CONTINUE_BUTTON_X = 340;
    int TIMELINE_CONTINUE_BUTTON_Y = 2000;

    int START_GAME_BUTTON_TOP_LEFT_X = 362;
    int START_GAME_BUTTON_TOP_LEFT_Y = 1637;

    int START_GAME_BUTTON_BOTTOM_LEFT_X = 743;
    int START_GAME_BUTTON_BOTTOM_RIGHT_Y = 1787;

    int START_GAME_BUTTON_X = 529;
    int START_GAME_BUTTON_Y = 1680;             // Top is ~1593

    int START_DUNGEON_BUTTON_X = 550;
    int START_DUNGEON_BUTTON_Y = 1850;

    int UPGRADES_MENU_X = 793;
    int UPGRADES_MENU_Y = 2250;

    int HERO_MENU_X = 915;
    int HERO_MENU_Y = 1998;

    int DUNGEONS_MENU_X = 120;
    int DUNGEONS_MENU_Y = 2250;

    int BATTLE_MENU_X = 550;
    int BATTLE_MENU_Y = 2250;

    int LEGENDS_DUNGEON_X = 916;
    int LEGENDS_DUNGEON_Y = 860;

    // Clicks on end button both when there are and when there aren't skulls
    int END_GAME_BUTTON_X = 570;
    int END_GAME_BUTTON_Y = 1638;

    // Clicks on the pause button in the top right corner
    int LEAVE_GAME_BUTTON_X = 983;
    int LEAVE_GAME_BUTTON_Y = 265;

    int FIRST_UNIT_X = 457;
    int FIRST_UNIT_Y = 2089;

    int SECOND_UNIT_X = 687;
    int SECOND_UNIT_Y = 2089;

    int THIRD_UNIT_X = 900;
    int THIRD_UNIT_Y = 2089;

    int SKILL_1_X = 570;
    int SKILL_1_Y = 1815;

    int SKILL_2_X = 770;
    int SKILL_2_Y = 1815;

    int SKILL_3_X = 970;
    int SKILL_3_Y = 1815;

    int SPAWN_HERO_X = 140;
    int SPAWN_HERO_Y = 1815;

    int PREVIOUS_BATTLE_X = 280;
    int PREVIOUS_BATTLE_Y = 1690;

    int NEXT_BATTLE_X = 836;
    int NEXT_BATTLE_Y = 1690;

    int SKIP_TIMELINE_X = 760;
    int SKIP_TIMELINE_Y = 1400;

    int WAVE_ANNOUNCEMENT_X = 648;
    int WAVE_ANNOUNCEMENT_Y = 580;

    int WAVE_GATE_TOP_PIXEL_X = 969;
    int WAVE_GATE_TOP_PIXEL_Y = 1038;

    int LEGENDS_GATE_TOP_PIXEL_X = 780;
    int LEGENDS_GATE_TOP_PIXEL_Y = 1100;

    int ITEM_UPGRADE_BUTTON_X = 915;
    int ITEM_UPGRADE_BUTTON_Y = 1593;

    int ITEM_CLOSE_BUTTON_X = 545;
    int ITEM_CLOSE_BUTTON_Y = 1895;

    int ITEM_CLOSE_ALL_BUTTON_X = 552;
    int ITEM_CLOSE_ALL_BUTTON_Y = 1993;

    int ITEM_SWIPE_START_X = 780;
    int ITEM_SWIPE_START_Y = 1773;

    int ITEM_SWIPE_END_X = 780;
    int ITEM_SWIPE_END_Y = 1042;

    int ITEM_NECKLACE_X = 198;
    int ITEM_NECKLACE_Y = 855;
    int ITEM_NECKLACE_UPGRADABLE_X = 248;
    int ITEM_NECKLACE_UPGRADABLE_Y = 788;

    int ITEM_RING_X = 174;
    int ITEM_RING_Y = 1073;
    int ITEM_RING_UPGRADABLE_X = 248;
    int ITEM_RING_UPGRADABLE_Y = 987;

    int ITEM_SWORD_1_X = 186;
    int ITEM_SWORD_1_Y = 1270;
    int ITEM_SWORD_1_UPGRADABLE_X = 248;
    int ITEM_SWORD_1_UPGRADABLE_Y = 1190;

    int ITEM_HELMET_X = 882;
    int ITEM_HELMET_Y = 883;
    int ITEM_HELMET_UPGRADABLE_X = 983;
    int ITEM_HELMET_UPGRADABLE_Y = 784;

    int ITEM_ARMOUR_X = 884;
    int ITEM_ARMOUR_Y = 1076;
    int ITEM_ARMOUR_UPGRADABLE_X = 983;
    int ITEM_ARMOUR_UPGRADABLE_Y = 987;

    int ITEM_SWORD_2_X = 915;
    int ITEM_SWORD_2_Y = 1243;
    int ITEM_SWORD_2_UPGRADABLE_X = 983;
    int ITEM_SWORD_2_UPGRADABLE_Y = 1190;

    int[][] ITEM_LOCATIONS = new int[][] {                                          // The location of groups of items on the hero page
        { ITEM_NECKLACE_X, ITEM_NECKLACE_Y },
        { ITEM_RING_X, ITEM_RING_Y },
        { ITEM_SWORD_1_X, ITEM_SWORD_1_Y },
        { ITEM_HELMET_X, ITEM_HELMET_Y },
        { ITEM_ARMOUR_X, ITEM_ARMOUR_Y },
    };

    int[][] ITEM_LOCATIONS_UPGRADABLE = new int[][] {                               // The location of the red dot indicating if a group of items is upgradable
        { ITEM_NECKLACE_UPGRADABLE_X, ITEM_NECKLACE_UPGRADABLE_Y },
        { ITEM_RING_UPGRADABLE_X, ITEM_RING_UPGRADABLE_Y },
        { ITEM_SWORD_1_UPGRADABLE_X, ITEM_SWORD_1_UPGRADABLE_Y },
        { ITEM_HELMET_UPGRADABLE_X, ITEM_HELMET_UPGRADABLE_Y },
        { ITEM_ARMOUR_UPGRADABLE_X, ITEM_ARMOUR_UPGRADABLE_Y }
    };

    int[][] ITEM_COORDINATES_X = new int[][] {                                      // X coordinates of all items in a group of items
        { 211, 419, 680, 902 },
        { 211, 419, 680, 902 },
        { 211, 419, 680, 902 },
        { 211, 419, 680, 902 },
        { 211, 419, 680, 902 }
    };

    int[][] ITEM_COORDINATES_Y = new int[][] {                                      // Y coordinates of all items in a group of items
        { 1176, 1176, 1176, 1176 },
        { 1467, 1467, 1467, 1467 },
        { 1063, 1063, 1063, 1063 },
        { 1332, 1332, 1332, 1332 },
        { 1613, 1613, 1613, 1613 }
    };

    int[][] ITEM_PROGRESS_COORDINATES_X = new int[][] {                             // X coordinates for the progress bar of each item in a group
        { 255, 492, 731, 973 },
        { 255, 492, 731, 973 },
        { 255, 492, 731, 973 },
        { 255, 492, 731, 973 },
        { 255, 492, 731, 973 }
    };

    int[][] ITEM_PROGRESS_COORDINATES_Y = new int[][] {                             // Y coordinates for the progress bar of each item in a group
        { 1344, 1344, 1344, 1344 },
        { 1647, 1647, 1647, 1647 },
        { 1189, 1189, 1189, 1189 },
        { 1501, 1501, 1501, 1501 },
        { 1794, 1794, 1794, 1794 }
    };
}