import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;

public class Steganography {
    /**
     * Clear the lower (rightmost) two bits in a pixel.
     */

    public static void clearLow(Pixel p){
        p.setRed(4 * (p.getRed()/4));
        p.setGreen(4 * (p.getGreen()/4));
        p.setBlue(4 * (p.getBlue()/4));
    }

    public static Picture testClearLow(Picture pic){
        Pixel[][] pixels = pic.getPixels2D();
        for(Pixel[] row : pixels ){
            for (Pixel p : row){
                clearLow(p);
            }
        }
        return pic;
    }

    /**
     * Set the lower 2 bits in a pixel to the highest 2 bits in c
     */

    public static void setLow(Pixel p, Color c){
        int highestColorR = c.getRed() / 64;
        int highestColorG = c.getGreen() / 64;
        int highestColorB = c.getBlue() / 64;
        p.setRed((4 * (p.getRed()/4)) + highestColorR);
        p.setGreen((4 * (p.getGreen()/4)) + highestColorG);
        p.setBlue((4 * (p.getBlue()/4)) + highestColorB);
    }

    public static Picture testSetLow(Picture pic, Color c){
        Pixel[][] pixels = pic.getPixels2D();
        for(Pixel[] row : pixels ){
            for (Pixel p : row){
                setLow(p, c);
            }
        }
        return pic;
    }

    /**
     * Sets the highest two bits of each pixel's colors
     * to the lowest two bits of each pixel's colors
     */

    public static Picture revealPicture(Picture hidden){
        Picture copy = new Picture(hidden);
        Pixel[][] pixels = copy.getPixels2D();
        Pixel[][] source = hidden.getPixels2D();
        for (int r = 0; r < pixels.length; r++){
            for (int c = 0; c < pixels[0].length; c++){
                Color col = source [r][c].getColor();
                Color newC = new Color(
                    ((64 * (col.getRed() % 4))), 
                    ((64 * (col.getGreen() % 4))), 
                    ((64 * (col.getBlue() % 4)))
                );
                pixels [r][c].setColor(newC);
            }
        }
        return copy;
    }

    /**
     * Determines whether secret can be hidden in source, which is
     * true if source and secret are the same dimensions.
     * @param source is not null
     * @param secret is not null
     * @return true if secret can be hidden in source, false otherwise.
     */

    public static boolean canHide(Picture source, Picture secret){
        return ((source.getWidth() >= secret.getWidth()) && (source.getHeight() >= secret.getHeight()));
    }

    /**
     * Creates a new Picture with data from secret hidden in data from source.
     * This version assumes the secret and source images are the same size and
     * hides the entire secret image into the source starting at (0,0).
     * @param source is not null and has the same dimensions as secret
     * @param secret is not null and has the same dimensions as source
     * @return combined Picture with secret hidden in source
     */

    public static Picture hidePicture(Picture source, Picture secret){

        // Creates new picture which we return and adjust
        Picture copySource = new Picture(source);

        // Move onto logic
        Pixel[][] pixels = copySource.getPixels2D();
        Pixel[][] sec = secret.getPixels2D();

        // For loop to move through array & overlay images
        for(int r = 0; r < pixels.length; r++){
            for (int c = 0; c < pixels[0].length; c++){

                // Get the respective color of both secret and source
                Color secCol = sec[r][c].getColor();
                Color srcCol = pixels[r][c].getColor();

                // Create the combined---formula to be used: ((source - (source % 4)) + (secret / 64))
                Color combinedColor = new Color(
                    ((srcCol.getRed() - (srcCol.getRed() % 4)) + (secCol.getRed() / 64)),
                    ((srcCol.getGreen() - (srcCol.getGreen() % 4)) + (secCol.getGreen() / 64)),
                    ((srcCol.getBlue() - (srcCol.getBlue() % 4)) + (secCol.getBlue() / 64))
                );

                // Set the colors
                pixels [r][c].setColor(combinedColor);
            }
        }
        return copySource;
    }
    
     /** 
     * Creates a new Picture with data from secret hidden in data from source
     * starting at the specified row and column.
     * The secret image may be smaller than the source. If the secret extends
     * beyond the edges of the source, only the overlapping portion is hidden.
     * @param source is not null
     * @param secret is not null
     * @param startColumn the column in source where the secret is placed
     * @param startRow the row in source where the secret is placed
     * @return combined Picture with secret (or part of it) hidden in source
     */

    public static Picture hidePicture(Picture source, Picture secret, int startColumn, int startRow){

        // Creates new picture which we return and adjust
        Picture copySource = new Picture(source);

        // Move onto logic
        Pixel[][] pixels = copySource.getPixels2D();
        Pixel[][] sec = secret.getPixels2D();
        
        // Seperate the variables for distance to ensure cutoff and avoid OOB error
        int distanceR = startRow + sec.length;
        int distanceC = startColumn + sec[0].length;
       
        // Row OOB cutoff test
        if (distanceR > pixels.length){
            distanceR = pixels.length;
        }

        // Column OOB cutoff test
        if (distanceC > pixels[0].length){
            distanceC = pixels[0].length;
        }

        // For loop to move through array & overlay images
        for(int r = startRow; r < distanceR; r++){
            for (int c = startColumn; c < distanceC; c++){

                // Get the respective color of both secret and source
                Color secCol = sec[r - startRow][c - startColumn].getColor();
                Color srcCol = pixels[r][c].getColor();

                // Create the combined---formula to be used: ((source - (source % 4)) + (secret / 64))
                Color combinedColor = new Color(
                    ((srcCol.getRed() - (srcCol.getRed() % 4)) + (secCol.getRed() / 64)),
                    ((srcCol.getGreen() - (srcCol.getGreen() % 4)) + (secCol.getGreen() / 64)),
                    ((srcCol.getBlue() - (srcCol.getBlue() % 4)) + (secCol.getBlue() / 64))
                );

                // Set the colors
                pixels [r][c].setColor(combinedColor);
            }
        }
        return copySource;
    }

    /**
     * Checks whether two pictures have the same dimension and identical pixel
     * colors in every position.
     * 
     * @param source the first picture to compare
     * @param test the second picture to compare
     * @return true if the pictures are exactly the same, false otherwise
     */

    public static boolean isSame(Picture source, Picture test){
        // Simple dimension check, if the dimensions don't match, we end the method as false
        if (source.getWidth() != test.getWidth()){
            return false;
        }
        if (source.getHeight() != test.getHeight()){
            return false;
        }

        // Next, we create arrays that we use to loop through and test pixels
        Pixel[][] src = source.getPixels2D();
        Pixel[][] tst = test.getPixels2D();

        // Now we loop through the array to check for individual pixels
        for (int r = 0; r < src.length; r++){
            for (int c = 0; c < src[0].length; c++){

                // Color vars 
                Color srcCol = src[r][c].getColor();
                Color tstCol = tst[r][c].getColor();

                // Test indv. R G B vals, if any aren't equal, we end as false
                if (srcCol.getRed() != tstCol.getRed() ||
                    srcCol.getGreen() != tstCol.getGreen() ||
                    srcCol.getBlue() != tstCol.getBlue()){
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Finds all pixel locations where two pictures differ. If the pictures have
     * different sizes, points in the non overlapping area are also included.
     * 
     * @param source the first picture to compare
     * @param test the second picture to compare
     * @return a list of points where the pictures differ
     */

    public static ArrayList<Point> findDifferences(Picture source, Picture test){
        ArrayList<Point> difs = new ArrayList<>();
        
        // We create arrays that we use to loop through and test pixels
        Pixel[][] src = source.getPixels2D();
        Pixel[][] tst = test.getPixels2D();

        // Vars to set loops size (we take the smallest rectangle where both images overlap)
        // Row limit
        int rws = Math.min(src.length, tst.length);

        // Column limit
        int clmns = Math.min(src[0].length, tst[0].length);

        // Next we use the vars to set the max width to handle the case of one image being larger in width than the other
        int maxW = Math.max(src[0].length, tst[0].length);

        // Same for max height
        int maxH = Math.max(src.length, tst.length);
        
        // Using the row and columns values, we first loop through only the smallest values and overlapping area of the images
        for (int r = 0; r < rws; r++){
            for (int c = 0; c < clmns; c++){
                // Color vars 
                Color srcCol = src[r][c].getColor();
                Color tstCol = tst[r][c].getColor();

                // Test indv. R G B vals, if any aren't equal, we add that point
                if (srcCol.getRed() != tstCol.getRed() ||
                    srcCol.getGreen() != tstCol.getGreen() ||
                    srcCol.getBlue() != tstCol.getBlue()){
                    difs.add(new Point(c, r));
                }
            }
        }

        /** 
         * Next, we calculate overflow as coordinates using the max W and H values.
         * If the both images are the same size, maxH == rws and maxW == clmns, so loops are superfluous
        */

        // Right overflow strip
        for(int r = 0; r < rws; r++){
            for(int c = clmns; c < maxW; c++){
                difs.add(new Point(c, r));
            }
        }

        // Bottom overflow strip & maxW to handle fourth quadrant
        for(int r = rws; r < maxH; r++){
            for(int c = 0; c < maxW; c++){
                difs.add(new Point(c, r));
            }
        }

        return difs;
    }

    /**
     * Draws a red rectangular border around the smallest area containing all
     * points in the given list.
     * 
     * @param source the picture to mark
     * @param list the list of difference points
     * @return a copy of the picture with the different area highlighted
     */

    public static Picture showDifferentArea(Picture source, ArrayList<Point> list){    
        Picture copy = new Picture(source);
        // First we check if list is empty, if it is we return copy
        if(list.isEmpty()) return copy;

        // We then create an array that we use to pull pixels from
        Pixel[][] src = copy.getPixels2D();
        
        // Now we take the array and set the boundaries of the box (default is 0)
        int minR = list.get(0).y;
        int maxR = list.get(0).y;
        int minC = list.get(0).x;
        int maxC = list.get(0).x;

        // Next we loop through the array and pull the points from the image to create our border
        for (Point i : list) {
            if(i.y < src.length && i.x < src[0].length){
                // Update boundaries
                if(i.y < minR) minR = i.y;
                if(i.y > maxR) maxR = i.y;
                if(i.x < minC) minC = i.x;
                if(i.x > maxC) maxC = i.x;
            }
        }

        // Now we draw the border to highlight the area
        // Start with the top line and a 10px boundary
        for (int c = minC; c < maxC; c++){
            for (int r = minR; r < minR + 9; r++){
                src[r][c].setColor(Color.RED);
            }
        }

        // Next we draw the right line w/ a 10px boundary
        for (int c = maxC - 9; c < maxC; c++){
            for (int r = minR; r < maxR; r++){
                src[r][c].setColor(Color.RED);
            }
        }

        // Next the bottom line w/ a 10px boundary
        for (int c = minC; c < maxC; c++){
            for (int r = maxR - 9; r < maxR; r++){
                src[r][c].setColor(Color.RED);
            }
        }

        // Next we draw the left line w/ a 10px boundary
        for (int c = minC; c < minC + 9; c++){
            for (int r = minR; r < maxR; r++){
                src[r][c].setColor(Color.RED);
            }
        }

        return copy;
    }

    /**
     * Takes a string consisting of letters and spaces and
     * encodes the string into an arraylist of integers.
     * The integers are 1-26 for A-Z, 27 for space, and 0 for end of 
     * string. The arraylist of integers is returned.
     * @param s string consisting of letters and spaces
     * @return ArrayList containing integer encoding of uppercase
     *         version of s
     */

    public static ArrayList<Integer> encodeString(String s){
        s = s.toUpperCase();
        String alpha = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        ArrayList<Integer> result = new ArrayList<Integer>();
        for (int i = 0; i < s.length(); i++){
            if (s.substring(i, i + 1).equals(" ")){
                result.add(27);
            }
            else{
                result.add(alpha.indexOf(s.substring(i, i + 1)) + 1);
            }
        }
        result.add(0);
        return result;
    }

    /**
     * Returns the string represented by the codes arraylist.
     * 1-26 = A-Z, 27 = space
     * @param codes encoded string
     * @return decoded string
     */

    public static String decodeString(ArrayList<Integer> codes){
        String result = "";
        String alpha = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        for (int i = 0; i < codes.size(); i++){
            if (codes.get(i) == 0){
                return result;
            }
            else if(codes.get(i) == 27){
                result = result + " ";
            }
            else{
                result = result + alpha.substring(codes.get(i) - 1, codes.get(i));
            }
        }
        return result;
    }

    /**
     * Given a number from 0 to 63, creates and returns a 3 element
     * int array consisting of the integers representing the
     * pairs of bits in the numbers from right to left.
     * @param num number to be broken up
     * @return bit pairs in number
     */

    private static int[] getBitPairs(int num){
        int[] bits = new int[3];
        int code = num;
        for (int i = 0; i < 3; i++){
            bits[i] = code % 4;
            code /= 4;
        }
        return bits;
    }

    /**
     * Hide a string (must be only capital letters and spaces) in a
     * picture.
     * The string always starts in the upper left corner.
     * @param source picture to hide string in
     * @param s string to hide
     * @return picture with hidden string
     */

    public static Picture hideText(Picture source, String s){
        // First, we encode the string and copy the source img
        ArrayList<Integer> encodedS = encodeString(s);       
        Picture copy = new Picture(source);

        // Then, we convert the photo to a 2D array to loop through
        Pixel[][] pixels = copy.getPixels2D();

        // If the string requires more pixels than what the image can fit, return the unchanged copy
        if (encodedS.size() > pixels.length * pixels[0].length) return copy;
        
        // Set k: we use this to go through encodedS
        int k = 0;

        // Now, we loop through the image for the size of encodedS
        for(int r = 0; r < pixels.length && k < encodedS.size(); r++){
            for (int c = 0; c < pixels[0].length && k < encodedS.size(); c++){

                // Take the picture's pixel color
                Color pxlColor = pixels[r][c].getColor();

                // Next, we use getBitPairs to separate the encoded number into values we use as RGB
                int[] bit = getBitPairs(encodedS.get(k));
                k++;

                // Now, we add the values to the pxl color
                Color combinedColor = new Color(
                    ((pxlColor.getRed() - (pxlColor.getRed() % 4)) + bit [0]),
                    ((pxlColor.getGreen() - (pxlColor.getGreen() % 4)) + bit [1]),
                    ((pxlColor.getBlue() - (pxlColor.getBlue() % 4)) + bit [2])
                );

                // Then, we set the pxl color
                pixels[r][c].setColor(combinedColor);
            }
        }
        return copy;
    }

    /** 
     * Returns a string hidden in the picture
     * @param source picture with hidden string
     * @return revealed string
     */

    public static String revealText(Picture source){
        // Create the ArrayList code that we later pass through decodeString
        ArrayList<Integer> codes = new ArrayList<>();

        // We convert the photo to a 2D array to loop through
        Pixel[][] pixels = source.getPixels2D();

        for (int r = 0; r < pixels.length; r++){
            for (int c = 0; c < pixels[0].length; c++){
                // Now we take the RGB values and get the last two bits to combine them and get the encoded val
                Color col = pixels[r][c].getColor();
                int val =        (col.getRed() % 4) + 
                             4 * (col.getGreen() % 4) +
                            16 * (col.getBlue() % 4);
                codes.add(val);

                // Return decodeString(codes) once we scan 0
                if (val == 0) return decodeString(codes);
            }
        }
        return decodeString(codes);
    }
}