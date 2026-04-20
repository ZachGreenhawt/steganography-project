import java.awt.Point;
import java.util.ArrayList;

public class main {
   public static void main(String[] args) {
        // Picture objects
        Picture srcImg = new Picture("resources/seagull.jpg");
        Picture secImg = new Picture("resources/whiteFlower.jpg");
        Picture robot = new Picture("resources/robot.jpg");
        Picture msg = new Picture("resources/msg.jpg");

        // Method calls
        // First, see if possible:
        boolean canHide1 = Steganography.canHide(srcImg, secImg);
        boolean canHide2 = Steganography.canHide(msg, robot);

        // Next, if possible, logic:
        if (canHide1){
            // First, hide the img
            Picture hidden = Steganography.hidePicture(srcImg, secImg);

            // Next, reveal the img
            Picture revealed = Steganography.revealPicture(hidden);

            // Last, explore the imgs
            hidden.explore();
            revealed.explore();
        } else System.out.println("Source and Secret images must be the same size");

        if (canHide2){

            // First, we hide the img with a start row and column
            Picture hidden2 = Steganography.hidePicture(msg, robot, 10, 60);

            // Next, reveal the img
            Picture revealed2 = Steganography.revealPicture(hidden2);

            // Then we compare the og and changed source imgs
            System.out.println(Steganography.isSame(msg, hidden2));

            // Next, we find all the px differences between the imgs
            ArrayList<Point> diffs = Steganography.findDifferences(msg, hidden2);

            //And then we highlight the area where the imgs differ
            Picture highlightedDiff = Steganography.showDifferentArea(msg, diffs);

            //Last, we explore the imgs
            highlightedDiff.explore();
            revealed2.explore();
            hidden2.explore();
        } else System.out.println("Source and Secret images must be the same size or one must be smaller");

       Picture hiddenZG = Steganography.hideText(msg, "Zach Greenhawt");
       System.out.println(Steganography.revealText(hiddenZG));
       hiddenZG.explore();
    }
}
