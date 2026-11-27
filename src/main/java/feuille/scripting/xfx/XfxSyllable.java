package feuille.scripting.xfx;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class XfxSyllable {

    private final List<XfxLetter> letters;
    private String syllable;

    public XfxSyllable(){
        letters = new ArrayList<>();
    }

    public List<XfxLetter> getLetters() {
        return letters;
    }

    public void setup(String kSyl){
        Pattern p = Pattern.compile("\\\\[kKfo]{1,2}(?<time>\\d+)}(?<syl>.*)");
        Matcher m = p.matcher(kSyl);

        if(m.find()){
            syllable = m.group("syl");
            int dur = Integer.parseInt(m.group("time")) * 10;
            int durSingle = (int) Math.floor((double) dur / syllable.length());
            int durLast = dur - (durSingle * (syllable.length() - 1));
            int startMs = 0;
            int endMs = 0;
            for(int i=0; i<syllable.length(); i++){
                char c = syllable.toCharArray()[i];
                XfxLetter letter = new XfxLetter();
                letter.setCharacter(c);
                if(i != syllable.length() - 1){
                    endMs += durSingle;
                    letter.setStartMs(startMs);
                    letter.setDurationMs(durSingle);
                    letter.setEndMs(endMs);
                    startMs += durSingle;
                }else{
                    endMs += durLast;
                    letter.setStartMs(startMs);
                    letter.setDurationMs(durLast);
                    letter.setEndMs(endMs);
                }
                getLetters().add(letter);
            }
        }
    }

    public String getSyllable() {
        return syllable;
    }

    public int getMsStart(){
        return letters.getFirst().getStartMs();
    }

    public int getMsEnd(){
        return letters.getLast().getEndMs();
    }

    public int getMsDuration(){
        return Math.max(getMsEnd(), getMsStart()) - Math.min(getMsEnd(), getMsStart());
    }
}
