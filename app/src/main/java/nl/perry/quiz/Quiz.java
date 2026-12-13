package nl.perry.quiz;
import java.util.*;
final class Quiz {
 static final int SIZE=10;
 record Question(String category,String question,String answer) {}
 enum Phase { START, QUESTIONS, REVIEW, DONE }
 private final List<Question> pool;
 private int used=0, index=0, round=0;
 private boolean revealed=false;
 private Phase phase=Phase.START;
 Quiz(List<Question> input, Random random) {
  pool=new ArrayList<>(input);
  Set<String> seen=new HashSet<>();
  for(Question q:pool) {
   String key=q.question().trim().replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);
   if(key.isEmpty() || q.answer().trim().isEmpty() || q.category().trim().isEmpty() || !seen.add(key))
    throw new IllegalArgumentException("Lege of dubbele vraag in vragenbestand.");
  }
  Collections.shuffle(pool,random);
 }
 int remaining(){return pool.size()-used;}
 int round(){return round;}
 int index(){return index;}
 Phase phase(){return phase;}
 boolean revealed(){return revealed;}
 Question current(){if(phase!=Phase.QUESTIONS && phase!=Phase.REVIEW)throw new IllegalStateException();return pool.get(used-SIZE+index);}
 boolean start(){if((phase!=Phase.START && phase!=Phase.DONE)||remaining()<SIZE)return false;used+=SIZE;round++;index=0;revealed=false;phase=Phase.QUESTIONS;return true;}
 void reveal(){if(phase==Phase.REVIEW)revealed=true;}
 void next(){
  if(phase==Phase.QUESTIONS){if(index==SIZE-1){phase=Phase.REVIEW;index=0;}else index++;}
  else if(phase==Phase.REVIEW && revealed){revealed=false;if(index==SIZE-1){phase=Phase.DONE;}else index++;}
 }
}
