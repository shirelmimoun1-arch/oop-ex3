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
    private TreeSet<Character> asciiSet;
    /**
     * Maps brightness values to ASCII characters (step 1 of normalization).
     */
    private TreeMap<Double, ArrayList<Character>> brightnessAsciiMapStep1;
    /**
     * Maps normalized brightness values to ASCII characters (step 2 of normalization).
     */
    private TreeMap<Double, Character> brightnessAsciiMapStep2;
    /**
     * Determines the rounding behavior when matching brightness to characters.
     */
    private String kindOfRound;


    /**
     * Constructs a new `SubImgCharMatcher` with a given set of ASCII characters.
     * @param charset the array of ASCII characters to use for brightness matching.
     */
    public SubImgCharMatcher(char[] charset) {
        this.kindOfRound = Shell.ABSOLUTE_ROUND;
        this.asciiSet = new TreeSet<>();
        for (char c : charset) {
            this.asciiSet.add(c);
        }
        this.brightnessAsciiMapStep1 = new TreeMap<>();
        this.brightnessAsciiMapStep2 = new TreeMap<>();
        createAsciiBrightnessMapStep1(charset);
    }

    public TreeSet<Character> getAsciiSet(){
        return this.asciiSet;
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
            addCharToMapStep1(asciiChar);
        }
    }

    private void createAsciiBrightnessMapStep2(TreeMap<Double,
            ArrayList<Character>> brightnessAsciiMapStep1) {
        for (Map.Entry<Double, ArrayList<Character>> entry : brightnessAsciiMapStep1.entrySet()) {
            Double minBrightness = brightnessAsciiMapStep1.firstKey();
            Double maxBrightness = brightnessAsciiMapStep1.lastKey();
            Double oldBrightness = entry.getKey();
            double newBrightness = (oldBrightness - minBrightness) / (maxBrightness - minBrightness);
            Character minCharacter = Collections.min(entry.getValue());
            brightnessAsciiMapStep2.put(newBrightness, minCharacter);
        }
    }

    private boolean changeInMaxMinBrightness(double charBrightness) {
        if (brightnessAsciiMapStep1.isEmpty()){
            return true;
        }
        Double minBrightness = brightnessAsciiMapStep1.firstKey();
        Double maxBrightness = brightnessAsciiMapStep1.lastKey();
        return charBrightness == minBrightness || charBrightness == maxBrightness;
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

    /**
     * Adds an ascii character and its value to the two ascii maps.
     * Updates the max and min brightness. If one of them is changed, then resets the normalized brightness
     * TreeMap.
     * @param c An ascii character to add to the collection.
     */
    public void addChar(char c) {
        if (asciiSet.contains(c)) {
            return;
        }
        addCharToMapStep1(c);
        double charBrightness = createAsciiCharBrightnessValue(c);
        this.asciiSet.add(c);
        boolean maxOrMinBrightnessChanged = changeInMaxMinBrightness(charBrightness);
        if (maxOrMinBrightnessChanged) {
            brightnessAsciiMapStep2.clear();
        }
    }

    private void addCharToMapStep1(char c) {
        double charBrightness = createAsciiCharBrightnessValue(c);
        if (brightnessAsciiMapStep1.containsKey(charBrightness)) {
            brightnessAsciiMapStep1.get(charBrightness).add(c);
        } else {
            ArrayList<Character> brightnessAsciiList = new ArrayList<>();
            brightnessAsciiList.add(c);
            brightnessAsciiMapStep1.put(charBrightness, brightnessAsciiList);
        }
    }

    /**
     * Removes an ascii character from the two ascii maps. Checks if the min or max brightness values
     * have changes, and change the maps accordingly.
     * @param c An ascii character to remove from the collection.
     */
    public void removeChar(char c) {
        if (this.asciiSet.isEmpty() || !this.asciiSet.contains(c)) {
            return;
        }
        double charBrightness = createAsciiCharBrightnessValue(c);
        boolean maxOrMinBrightnessChanged = changeInMaxMinBrightness(charBrightness);
        if (maxOrMinBrightnessChanged) {
            brightnessAsciiMapStep2.clear();
        }
        this.asciiSet.remove(c);
        brightnessAsciiMapStep1.get(charBrightness).remove(Character.valueOf(c));
        if (brightnessAsciiMapStep1.get(charBrightness).isEmpty()) {
            brightnessAsciiMapStep1.remove(charBrightness);
        }
    }

}
