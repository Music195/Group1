import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class MapData {
    public static final int TYPE_SPACE = 0;
    public static final int TYPE_WALL = 1;
    public static final int TYPE_PRESENT = 2;
    public static final int TYPE_CHIMNEY_CLOSED = 3;
    public static final int TYPE_CHIMNEY_OPEN = 4;
    public static final int PRESENT_COUNT = 5; // how many presents per map
    private static final String mapImageFiles[] = {
            "png/snow.png",            // 0 = floor
            "png/snowwall.png",        // 1 = wall
            "png/present.png",         // 2 = present
            "png/chimney_closed.png",  // 3 = locked chimney
            "png/chimney_open.png"     // 4 = open chimney
    };

    private Image[] mapImages;
    private ImageView[][] mapImageViews;
    private ImageView[][] floorImageViews; // snow under every square
    private int[][] maps;
    private int width; // width of the map
    private int height; // height of the map
    // added code to remember where the chimney is.
    private int chimneyX;
    private int chimneyY;

    MapData(int x, int y) {
        mapImages = new Image[mapImageFiles.length];
        mapImageViews = new ImageView[y][x];
        floorImageViews = new ImageView[y][x]; // snow under every square
        for (int i = 0; i < mapImageFiles.length; i ++) {
            mapImages[i] = new Image(mapImageFiles[i]);
        }

        width = x;
        height = y;
        maps = new int[y][x];

        fillMap(MapData.TYPE_WALL);
        digMap(1, 3);
        placeChimney();
        placeItems(MapData.TYPE_PRESENT, PRESENT_COUNT);
        setImageViews();
    }
    //added code
    // put `count` items of `type` on random empty squares (not on the start square)
    private void placeItems(int type, int count) {
        int placed = 0;
        while (placed < count) {
            int x = (int) (Math.random() * width);
            int y = (int) (Math.random() * height);
            if (maps[y][x] == TYPE_SPACE && !(x == 1 && y == 1)) {
                maps[y][x] = type;
                placed ++;
            }
        }
    }

    // fill two-dimentional arrays with a given number (maps[y][x])
    private void fillMap(int type) {
        for (int y = 0; y < height; y ++) {
            for (int x = 0; x < width; x++) {
                maps[y][x] = type;
            }
        }
    }


    // dig walls for making roads
    private void digMap(int x, int y) {
        setMap(x, y, MapData.TYPE_SPACE);
        int[][] dl = { { 0, 1 }, { 0, -1 }, { -1, 0 }, { 1, 0 } };
        int[] tmp;

        for (int i = 0; i < dl.length; i ++) {
            int r = (int) (Math.random() * dl.length);
            tmp = dl[i];
            dl[i] = dl[r];
            dl[r] = tmp;
        }

        for (int i = 0; i < dl.length; i ++) {
            int dx = dl[i][0];
            int dy = dl[i][1];
            if (getMap(x + dx * 2, y + dy * 2) == MapData.TYPE_WALL) {
                setMap(x + dx, y + dy, MapData.TYPE_SPACE);
                digMap(x + dx * 2, y + dy * 2);
            }
        }
    }

    public int getMap(int x, int y) {
        if (x < 0 || width <= x || y < 0 || height <= y) {
            return -1;
        }
        return maps[y][x];
    }

    public void setMap(int x, int y, int type) {
        if (x < 1 || width <= x - 1 || y < 1 || height <= y - 1) {
            return;
        }
        maps[y][x] = type;
    }

    public ImageView getImageView(int x, int y) {
        return mapImageViews[y][x];
    }

    // public void setImageViews() {
    //     for (int y = 0; y < height; y ++) {
    //         for (int x = 0; x < width; x++) {
    //             mapImageViews[y][x] = new ImageView(mapImages[maps[y][x]]);
    //         }
    //     }
    // }
    // make the snow floor under every square
    public void setImageViews() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                mapImageViews[y][x] = new ImageView(mapImages[maps[y][x]]);
                floorImageViews[y][x] = new ImageView(mapImages[TYPE_SPACE]);
            }
        }
    }
    //added code
    public ImageView getFloorImageView(int x, int y) {
        return floorImageViews[y][x];
    }
    // added code
    // item collected → the square becomes empty snow
    public void removeItem(int x, int y) {
        maps[y][x] = TYPE_SPACE;
        mapImageViews[y][x] = new ImageView(mapImages[TYPE_SPACE]);
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    // code added to count how many of the 4 neighbours are not walls (1 = dead end)
    private int countOpenNeighbors(int x, int y) {
        int count = 0;
        if (getMap(x + 1, y) == TYPE_SPACE) count ++;
        if (getMap(x - 1, y) == TYPE_SPACE) count ++;
        if (getMap(x, y + 1) == TYPE_SPACE) count ++;
        if (getMap(x, y - 1) == TYPE_SPACE) count ++;
        return count;
    }

    //code added to put the locked chimney on the empty square farthest from the start (1,1)
    private void placeChimney() {
        int best = -1;
        for (int y = 0; y < height; y ++) {
            for (int x = 0; x < width; x ++) {
                // Check if the current square is an empty space and has only one open neighbor
                if (maps[y][x] == TYPE_SPACE && countOpenNeighbors(x, y) == 1 && x + y > best) {
                    best = x + y;
                    chimneyX = x;
                    chimneyY = y;
                }
            }
        }
        maps[chimneyY][chimneyX] = TYPE_CHIMNEY_CLOSED;
    }
    

    //code added to unlock the chimney when all presents are collected
    public void openChimney() {
        maps[chimneyY][chimneyX] = TYPE_CHIMNEY_OPEN;
        mapImageViews[chimneyY][chimneyX] = new ImageView(mapImages[TYPE_CHIMNEY_OPEN]);
    }
}
