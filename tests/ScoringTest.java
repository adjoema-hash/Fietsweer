package nl.fietsweer.app;
public class ScoringTest {
 static int n=0;
 static void check(boolean b,String message){n++;if(!b)throw new AssertionError(message);}
 public static void main(String[] args){
  check(Scoring.beaufort(0)==0,"calm");check(Scoring.beaufort(6)==2,"2 Bft");check(Scoring.beaufort(12)==3,"3 Bft");
  check(Scoring.beaufort(20)==4,"4 Bft");check(Scoring.beaufort(29)==5,"5 Bft");check(Scoring.beaufort(39)==6,"6 Bft");
  check(Scoring.grade(0,2,2,2,2,3)==3,"top");check(Scoring.grade(0,2,1.9,2,2,3)==2,"good");
  check(Scoring.grade(0,3,7,2,2,3)==3,"3 top");check(Scoring.grade(0,4,7,2,2,3)==1,"4 moderate");
  check(Scoring.grade(0,3,1,2,2,3)==2,"3 good");check(Scoring.grade(0,5,7,2,2,3)==1,"5 moderate");
  check(Scoring.grade(0,3,7,2,2,2)==1,"strict cutoff");check(Scoring.grade(0,4,7,2,2,4)==3,"relaxed cutoff");
  check(Scoring.grade(0,5,7,2,2,5)==3,"5 top when allowed");check(Scoring.grade(0,1,7,2,2,0)==1,"calm only");
  check(Scoring.grade(0.1,1,7,2,2,3)==1,"slight rain");check(Scoring.grade(2,1,4,2,2,3)==1,"rain threshold");
  check(Scoring.grade(2.1,1,7,2,2,3)==0,"heavy rain");check(Scoring.grade(0,6,9,2,2,5)==0,"strong wind always poor");
  check(Scoring.compare(3,0,2,3,2,0,1,1)>0,"top beats good");
  check(Scoring.compare(1,0,4,0,1,.4,2,2)>0,"dry wins in same grade");
  check(Scoring.compare(3,0,3,3.1,3,0,1,2.0)>0,"Sunday beats Tuesday: sunshine first");
  check(Scoring.compare(3,0,1,2.0,3,0,3,3.1)<0,"reverse order yields same best");
  check(Scoring.compare(3,0,1,3.1,3,0,3,3.1)>0,"equal sunshine: calmer top day wins");
  check(Scoring.compare(2,0,1,.1,2,0,3,1.9)>0,"other categories unchanged");
  System.out.println(n+" scoring assertions passed.");
 }
}
