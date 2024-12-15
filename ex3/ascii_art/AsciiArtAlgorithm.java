package ascii_art;

import image_char_matching.SubImgCharMatcher;

public class AsciiArtAlgorithm {
    public AsciiArtAlgorithm(){}

    public char [][] run(){
        char[] b = {'b', 'a', 'k'};
        char[][] c = {{'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'}};
        SubImgCharMatcher a = new SubImgCharMatcher(b);
        a.addChar('k');
        a.addChar('a');
        a.removeChar('a');
        a.removeChar('s');
        a.getCharByImageBrightness(8);
        return c;
    }

    public static void main(String[] args) {
        AsciiArtAlgorithm a = new AsciiArtAlgorithm();
        System.out.println(a.run());
    }
}
