package nl.perry.quiz;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class QuizTest {
 private List<Quiz.Question> questions(int count){List<Quiz.Question> q=new ArrayList<>();for(int i=0;i<count;i++)q.add(new Quiz.Question("Categorie "+i%3,"Vraag "+i,"Antwoord "+i));return q;}
 @Test public void roundsNeverRepeatAndReviewOrderIsIdentical(){
  Quiz quiz=new Quiz(questions(25),new Random(7));Set<Quiz.Question> seen=new HashSet<>();
  for(int round=0;round<2;round++){
   assertTrue(quiz.start());assertFalse(quiz.start());List<Quiz.Question> order=new ArrayList<>();
   for(int i=0;i<10;i++){assertEquals(Quiz.Phase.QUESTIONS,quiz.phase());assertTrue(seen.add(quiz.current()));order.add(quiz.current());quiz.reveal();assertFalse(quiz.revealed());quiz.next();}
   for(int i=0;i<10;i++){assertEquals(Quiz.Phase.REVIEW,quiz.phase());assertEquals(order.get(i),quiz.current());assertFalse(quiz.revealed());quiz.next();assertEquals(i,quiz.index());quiz.reveal();assertTrue(quiz.revealed());quiz.next();}
   assertEquals(Quiz.Phase.DONE,quiz.phase());
  }
  assertEquals(5,quiz.remaining());assertFalse(quiz.start());
 }
 @Test(expected=IllegalArgumentException.class) public void rejectsDuplicateQuestions(){List<Quiz.Question> q=questions(10);q.add(new Quiz.Question("Andere"," VRAAG 0 ","Anders"));new Quiz(q,new Random(1));}
 @Test public void newSessionStartsFresh(){Quiz q=new Quiz(questions(10),new Random(1));assertTrue(q.start());assertEquals(0,q.remaining());assertEquals(10,new Quiz(questions(10),new Random(2)).remaining());}
}
