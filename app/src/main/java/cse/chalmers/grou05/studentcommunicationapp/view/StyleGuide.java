package cse.chalmers.grou05.studentcommunicationapp.view;
/**
 * A class that stores all style variables.
 * Should probably be done with CSS, but I don't
 * know how to use that...
 */
public enum StyleGuide {

    //Padding
    PADDING_SMALL (10),
    PADDING_MEDIUM (20),
    paddingLarge (40),

    //Spacing  - Maybe should be same as Padding?
    spacingSmall (10),
    spacingMedium (20),
    spacingLarge (40),


    /**Class specific*/
    //Main-class (Scene)
    sceneSizeX (640),
    sceneSizeY (480),

    // Workspace- and Channel-view
    barMinSizeX (100),
    barMinSizeY (sceneSizeY - 40),
    barMaxSizeX (100),
    public static int barMaxSizeY = sceneSizeY - 40;

    // WorkspaceItems
    public static int itemSizeX = 80;
    public static int itemSizeY = 80;

    private final int size;

    StyleGuide(int size){
        this.size = size;
}


    public static int PADDING_MEDIUM = 20;
    public static int paddingLarge = 40;

    //Spacing  - Maybe should be same as Padding?
    public static int spacingSmall = 10;
    public static int spacingMedium = 20;
    public static int spacingLarge = 40;


    /**Class specific*/
    //Main-class (Scene)
    public static int sceneSizeX = 640;
    public static int sceneSizeY = 480;

    // Workspace- and Channel-view
    public static int barMinSizeX = 100;
    public static int barMinSizeY = sceneSizeY - 40;
    public static int barMaxSizeX = 100;
    public static int barMaxSizeY = sceneSizeY - 40;

    // WorkspaceItems
    public static int itemSizeX = 80;
    public static int itemSizeY = 80;


}
