public class DetectSteganography {
    public static void main(String[] args) {
        Picture msg = new Picture("resources/flower1.jpg");
        Picture srcImg = new Picture("resources/femaleLionAndHall.jpg");

        // First, hide the img
        Picture hidden = Steganography.hidePicture(srcImg, msg, 20,100);
        // Next, we call the methods and detect the Steganography run for both hidden and src
        detector(hidden, "Hidden Image");
        detector(srcImg, "Source Image");

        // Next, reveal the img and explore all three
        Picture revealed = Steganography.revealPicture(hidden);
        
        revealed.explore();
        hidden.explore();
        srcImg.explore();
    }

    /**
     * Counts how many times each possible 2-bit value appears
     * in the red, green, and blue channels of an image.
     * 
     * The result is stored in a 2D array:
     * Row 0: Red Counts
     * Row 1: Green Counts
     * Row 2: Blue Counts
     * 
     * Columns represent the low 2 bit values:
     * Column 0: Value 0
     * Column 1: Value 1
     * Column 2: Value 2
     * Column 3: Value 3
     * 
     * @param source the Picture object to analyze
     * @return a 3x4 integer array where each entry contains the count
     *         of a specific low bit value for each color channel.
     */

    public static int[][] countLowBits(Picture source){
        int[][] counts = new int[3][4];

        // Traverse the image and count the lowest 2-bit value (0-3) for each RGB channel
        Pixel[][] pixels = source.getPixels2D();

        for (int r = 0; r < pixels.length; r++) {
            for (int c = 0; c < pixels[r].length; c++) {
                Pixel p = pixels[r][c];
                counts[0][p.getRed() % 4]++;
                counts[1][p.getGreen() % 4]++;
                counts[2][p.getBlue() % 4]++;
            }
        }

        return counts;
    }
    
    // Recursive reference version kept below for practice. It is logically correct,
    // but on large images it can cause a StackOverflowError because it makes one
    // recursive call per pixel.

    // /** 
    //  * Recursively traverses a 2D array of pixels and counts how many times 
    //  * each possible 2-bit value (0–3) appears in the red, green, and blue channels.
    //  * This method processes one pixel at a time and then calls itself to move
    //  * to the next pixel, simulating a nested loop over rows and columns.
    //  * The traversal proceeds left-to-right across each row, then moves
    //  * to the next row when the end of a row is reached.
    //  * @param pixels the 2D array of Pixel objects representing the image
    //  * @param r the current row index being processed
    //  * @param c the current column index being processed
    //  * @param counts a 3x4 array storing frequency counts of low 2-bit values:
    //  *               row 0 = red channel, row 1 = green, row 2 = blue;
    //  *               columns 0–3 correspond to bit values 0–3
    //  */
 
    // public static void countLowRecurse(Pixel[][] pixels, int r, int c, int[][] counts){
    //     // Prevent infinite recusion
    //     if (r >= pixels.length) return;
    //     if (c >= pixels[0].length){
    //         countLowRecurse(pixels, r + 1, 0, counts); 
    //         return; 
    //     }

    //     // Process current pixel
    //     Pixel p = pixels[r][c];
    //     counts[0][p.getRed() % 4]++;
    //     counts[1][p.getGreen() % 4]++;
    //     counts[2][p.getBlue() % 4]++;
    //     countLowRecurse(pixels, r, c + 1, counts);
    // }

    /**
     * Computes how uneven the low 2 bit distribution is across all RGB channels.
     * A lower score means the distribution is closer to even, and a higher score
     * means the low bits are less evenly distributed.
     *
     * @param counts a 3 by 4 array of low bit frequencies for the RGB channels
     * @param source the image the counts came from
     * @return a normalized unevenness score based on the average difference
     *         between the expected and actual bucket counts.
     */

    public static double computeUnevennessScore(int[][] counts, Picture source){
        /* This score measures how far the image's low bit distribution is from perfectly even.
        Lower values are more uniform, while higher values are more uneven. */

        // First, we take the array and calculate the totalPx value
        Pixel[][] pixels = source.getPixels2D();
        int totalPx = pixels.length * pixels[0].length;

        // Next, we calculate the expected count per bucket
        double expectedCnt = totalPx / 4.0;
        double differenceSum = 0;

        /* We loop through the counts array and the difference sum increases 
        by the positive difference between expected and actual */

        for (int r = 0; r < 3; r++){
            for (int c = 0; c < 4; c++){
                differenceSum += Math.abs(expectedCnt - counts[r][c]);
            }
        }

        // Now, we find the average difference per bucket and return it
        return (differenceSum / 12.0) / expectedCnt;
    }

    /**
     * Converts an unevenness score into a suspicion percentage from 0 to 100.
     * Larger unevenness scores produce higher suspicion percentages.
     * 
     * @param unevenness the unevenness score calculated from the image data
     * @return the suspicion percentage for the image
     */

    public static double getSuspicionPercentage(double unevenness){
        // We set a maxUnevenness to a relative max
        double maxUnevenness = 0.1;

        // Then, we normalize
        double normalizedUnevenness = unevenness / maxUnevenness;

        /* We use if statements to ensure that the unevenness
        stays within 0.0 and 1.0 to ensure valid percentages. */

        if (normalizedUnevenness > 1.0) {
            normalizedUnevenness = 1.0;
        }

        if (normalizedUnevenness < 0.0) {
            normalizedUnevenness = 0.0;
        }

        return normalizedUnevenness * 100.0;
    }

    /**
     * Assigns a text label to a suspicion percentage.
     * 
     * @param percentage the suspicion percentage for the image
     * @return "Low Suspicion", "Medium Suspicion", or "High Suspicion"
     */

    public static String getSuspicionLabel(double percentage){
        // For Low, Medium, and High, we divide 100 by 3 and create bands as such
        if(percentage <= 33) return "Low Suspicion";
        else if(percentage <= 66) return "Medium Suspicion";
        else return "High Suspicion";
    }

    /**
     * Runs the full steganography detection process on an image by counting low
     * bits, computing the unevenness score, converting that score to a
     * suspicion percentage, and printing the result.
     * 
     * @param source the image to analyze
     * @param name the name printed to identify the image in the output
     */

    public static void detector(Picture source, String name){
        int[][] counts = countLowBits(source);
        double uneven = computeUnevennessScore(counts, source);
        double percent = Math.round(getSuspicionPercentage(uneven));
        String label = getSuspicionLabel(percent);
        System.out.println("Analyzing: " + name);
        System.out.println("The image has a Suspicion Percentage of " + percent + "%\nIt is labeled as " + label);
    }
}
