package image_char_matching;

import ascii_art.Shell;

import java.util.*;

/**
 * Handles the matching of sub-image brightness values to ASCII characters.
 */
public class SubImgCharMatcher {
    /**
     * A set of ASCII characters used for matching.
     */
    public TreeSet<Character> asciiArray;
    /**
     * Maps brightness values to ASCII characters (step 1 of normalization).
     */
    public HashMap<Double, Character> brightnessAsciiMapStep1;
    /**
     * Maximum brightness encountered among characters.
     */
    public double maxBrightness;
    /**
     * Minimum brightness encountered among characters.
     */
    public double minBrightness;
    /**
     * Maps normalized brightness values to ASCII characters (step 2 of normalization).
     */
    public TreeMap<Double, Character> brightnessAsciiMapStep2;
    /**
     * Determines the rounding behavior when matching brightness to characters.
     */
    public String kindOfRound;



    /**
     * Constructs a new `SubImgCharMatcher` with a given set of ASCII characters.
     * @param charset the array of ASCII characters to use for brightness matching.
     */
    public SubImgCharMatcher(char[] charset) {
        this.kindOfRound = Shell.ABSOLUTE_ROUND;
        this.asciiArray = new TreeSet<>();
        for (char c : charset) {
            this.asciiArray.add(c);
        }
        this.brightnessAsciiMapStep1 = new HashMap<>();
        this.brightnessAsciiMapStep2 = new TreeMap<>();
        this.maxBrightness = 0;
        this.minBrightness = 1;
        createAsciiBrightnessMapStep1(charset);
        createAsciiBrightnessMapStep2(brightnessAsciiMapStep1);
    }

    /**
     * Gets the current list of ASCII characters in the matcher.
     * @return a `TreeSet` of ASCII characters.
     */
    public TreeSet<Character> getAsciiList() {
        return this.asciiArray;
    }

    /**
     * Sets the rounding mode for matching brightness values.
     * @param kindOfRound the type of rounding to use (`UP`, `DOWN`, or `ABSOLUTE`).
     */
    public void setRound(String kindOfRound){
        this.kindOfRound = kindOfRound;
    }


    private void createAsciiBrightnessMapStep1(char[] asciiCharSet) {
        for (Character asciiChar : asciiCharSet) {
            double charBrightness = createAsciiCharBrightnessValue(asciiChar);
            updateMaxMinBrightness(charBrightness);
            if (brightnessAsciiMapStep1.containsKey(charBrightness)) {
                if (brightnessAsciiMapStep1.get(charBrightness) < asciiChar) {
                    continue;
                }
            } else {
                brightnessAsciiMapStep1.put(charBrightness, asciiChar);
            }
        }
    }


    private void createAsciiBrightnessMapStep2(HashMap<Double, Character> brightnessAsciiMapStep1) {
        for (HashMap.Entry<Double, Character> entry : brightnessAsciiMapStep1.entrySet()) {
            double newBrightness = (entry.getKey() - minBrightness) / (maxBrightness - minBrightness);
            brightnessAsciiMapStep2.put(newBrightness, entry.getValue());
        }
    }

    private boolean updateMaxMinBrightness(double charBrightness) {
        boolean flagMaxOrMinChanged = false;
        if (charBrightness >= maxBrightness) {
            maxBrightness = charBrightness;
            flagMaxOrMinChanged = true;
        }
        if (charBrightness <= minBrightness) {
            minBrightness = charBrightness;
            flagMaxOrMinChanged = true;
        }
        return flagMaxOrMinChanged;
    }

    private double createAsciiCharBrightnessValue(char asciiChar) {
        boolean[][] asciiCharArray = CharConverter.convertToBoolArray(asciiChar);
        int numOfWhite = 0;
        for (int y = 0; y < CharConverter.DEFAULT_PIXEL_RESOLUTION; y++) {
            for (int x = 0; x < CharConverter.DEFAULT_PIXEL_RESOLUTION; x++) {
                if (asciiCharArray[y][x]) {
                    numOfWhite++;
                }
            }
        }
        return (numOfWhite / Math.pow(CharConverter.DEFAULT_PIXEL_RESOLUTION, 2));
    }

    /**
     * Matches the ascii character to the given sub-image by the closest brightness.
     * Creating the normalized brightness-char map if its empty.
     * @param brightness The brightness of the sub-image.
     * @return The ascii character closest in brightness to the brightness of the sub-image.
     */
    public char getCharByImageBrightness(double brightness) {
        if (brightnessAsciiMapStep2.isEmpty()) {
            createAsciiBrightnessMapStep2(brightnessAsciiMapStep1);
        }
        Double closestFromBottom = brightnessAsciiMapStep2.floorKey(brightness);
        Double closestFromAbove = brightnessAsciiMapStep2.ceilingKey(brightness);
        if (closestFromBottom == null) {
            return brightnessAsciiMapStep2.get(closestFromAbove); // No smaller key, return ceiling
        }
        if (closestFromAbove == null) {
            return brightnessAsciiMapStep2.get(closestFromBottom); // No larger key, return floor
        }
        if (this.kindOfRound.equals(Shell.DOWN_MESSAGE)) {
            return brightnessAsciiMapStep2.get(closestFromBottom);
        }
        if (this.kindOfRound.equals(Shell.UP_MESSAGE)) {
            return brightnessAsciiMapStep2.get(closestFromAbove);
        }
        else{
            return (Math.abs(brightness - closestFromBottom) <= Math.abs(closestFromAbove - brightness)) ?
                    brightnessAsciiMapStep2.get(closestFromBottom) :
                    brightnessAsciiMapStep2.get(closestFromAbove);
        }
    }
//    public char getCharByImageBrightness(double brightness){
//        if (brightnessAsciiMapStep2.isEmpty()){
//            createAsciiBrightnessMapStep2(brightnessAsciiMapStep1);
//        }
//        Double closestFromBottom = brightnessAsciiMapStep2.floorKey(brightness);
//        Double closestFromAbove = brightnessAsciiMapStep2.ceilingKey(brightness);
//        if (closestFromBottom == null) {
//            return brightnessAsciiMapStep2.get(closestFromAbove); // No smaller key, return ceiling
//        }
//        if (closestFromAbove == null) {
//            return brightnessAsciiMapStep2.get(closestFromBottom); // No larger key, return floor
//        }
//        // Compare which key is closer
//        return (Math.abs(brightness - closestFromBottom) <= Math.abs(closestFromAbove - brightness)) ?
//                brightnessAsciiMapStep2.get(closestFromBottom) :
//                brightnessAsciiMapStep2.get(closestFromAbove);
//    }

    /**
     * Adds an ascii character and its value to the two ascii maps.
     * Updates the max and min brightness. If one of them is changed, then resets the normalized brightness
     * TreeMap.
     * @param c An ascii character to add to the collection.
     */
    public void addChar(char c) {
        if (brightnessAsciiMapStep1.containsValue(c) || asciiArray.contains(c)) {
            return;
        }
        double charBrightness = createAsciiCharBrightnessValue(c);
        if (brightnessAsciiMapStep1.containsKey(charBrightness)) {
            if (brightnessAsciiMapStep1.get(charBrightness) <= c) {
                this.asciiArray.add(c); // TODO: check if its okay;
                return;
            }
        }
        boolean maxOrMinBrightnessChanged = updateMaxMinBrightness(charBrightness);
        if (maxOrMinBrightnessChanged) {
            brightnessAsciiMapStep2.clear();
        }
        this.brightnessAsciiMapStep1.put(charBrightness, c);
        this.asciiArray.add(c);
    }

    /**
     * Removes an ascii character from the two ascii maps. Checks if the min or max brightness values
     * have changes, and change the maps accordingly.
     * @param c An ascii character to remove from the collection.
     */
    public void removeChar(char c) {
        this.asciiArray.remove(c);
        double charBrightness = createAsciiCharBrightnessValue(c);
        if (charBrightness == maxBrightness || c == minBrightness) {
            brightnessAsciiMapStep2.clear();
        }
        brightnessAsciiMapStep1.remove(charBrightness);
    }

}
