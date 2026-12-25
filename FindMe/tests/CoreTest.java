// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
import com.jonjackson.findme.Core;
import java.util.TimeZone;
public final class CoreTest {
 /** The English message, as in res/values/strings.xml. tools/test.py checks they stay the same. */
 static final Core.Words EN=new Core.Words("I've shared my location with you.","%1$s has shared a location with you.","dd MMM yyyy, HH:mm z","%1$s\nShared: %2$s%3$s\n\nGoogle Maps:\n%4$s\n\nWaze:\n%5$s\n\nCoordinates: %6$s\nGPS accuracy: about %7$s m\n\nFixed location, not live tracking.",java.util.Locale.UK);
 static int count;static void check(boolean condition,String label){count++;if(!condition)throw new AssertionError(label);}
 public static void main(String[] args){
  check(Core.coordinates(53.480759,-2.242631).equals("53.480759,-2.242631"),"coordinate precision and UK locale independence");
  check(Core.google(0,0).equals("https://www.google.com/maps/search/?api=1&query=0.000000%2C0.000000"),"Google URL valid zero coordinates");
  check(Core.waze(-90,180).endsWith("ll=-90.000000%2C180.000000&navigate=yes"),"Waze coordinates and direction request");
  boolean invalid=false;try{Core.coordinates(Double.NaN,0);}catch(IllegalArgumentException e){invalid=true;}check(invalid,"NaN coordinate rejected");
  invalid=false;try{Core.coordinates(91,0);}catch(IllegalArgumentException e){invalid=true;}check(invalid,"latitude bounds");
  check(Core.clean("  Jon\u0000  ",60).equals("Jon"),"control character removed");
  check(Core.clean("abcdefgh",3).equals("abc"),"message field limit");
  TimeZone.setDefault(TimeZone.getTimeZone("Europe/London"));
  String m=Core.message(EN,"Jon","Main entrance",1795528800000L,53.48,-2.24,12);
  check(m.contains("Jon has shared a location with you."),"sender name");check(m.contains("Main entrance"),"meeting note");check(m.contains("GPS accuracy: about 12 m"),"accuracy disclosed");check(m.contains("Fixed location, not live tracking."),"snapshot disclosure");check(!m.contains("utm_")&&!m.contains("findme.com"),"no tracking or intermediary");
  check(Core.message(EN,"","",0,0,0,5).startsWith("I've shared"),"no-name message");
  check(Core.fresh(130_000_000_000L,10_000_000_000L),"freshness at boundary");check(!Core.fresh(130_000_000_001L,10_000_000_000L),"stale fix rejected");check(!Core.fresh(10L,20L),"future monotonic fix rejected");check(!Core.fresh(10L,0L),"missing timestamp rejected");
  check(m.contains("Shared: 24 Nov 2026, 14:00 GMT"),"English time");check(Core.message(new Core.Words("a","%1$s b","dd. MMM yyyy, HH:mm","%1$s|%2$s%3$s|%4$s|%5$s|%6$s|%7$s",java.util.Locale.GERMANY),"100% Jon","50 %s",1795528800000L,53.5,-2.25,12).startsWith("100% Jon b|24. Nov. 2026, 14:00\n50 %s|https://www.google.com/maps/search/?api=1&query=53.500000%2C-2.250000|"),"another language keeps links, coordinates and typed text unchanged");
  Core.MovementGate g=new Core.MovementGate();
  check(!g.sample(280,10,12,250,0),"first movement sample never triggers");check(!g.sample(280,10,12,250,10_000),"second sample never triggers");check(!g.sample(280,10,12,250,29_999),"30s confirmation boundary");check(g.sample(280,10,12,250,30_000),"confirmed real movement");
  g.reset();check(!g.sample(260,10,12,250,0),"accuracy overlap cannot trigger");g.sample(280,10,12,250,0);check(!g.sample(280,100,12,250,30_000),"poor accuracy resets evidence");check(!g.sample(280,10,12,250,40_000),"fresh evidence after noisy sample");check(!g.sample(280,10,12,250,50_000),"confirmation restarts after noise");check(g.sample(280,10,12,250,70_000),"confirmation eventually resumes");
  g.reset();check(!g.sample(1000,10,Float.NaN,250,0),"invalid baseline rejected");check(!g.sample(1000,10,Float.NaN,250,10_000),"invalid baseline rejected twice");check(!g.sample(1000,10,Float.NaN,250,30_000),"invalid baseline never triggers");
  g.reset();g.sample(1000,10,10,250,0);check(!g.sample(1000,10,10,250,40_000),"two widely separated samples insufficient");check(g.sample(1000,10,10,250,41_000),"three confirmed samples");
  for(float metres:new float[]{25,100,101,150})check(Core.message(EN,"Jon","",0,1,1,metres).contains("GPS accuracy: about "+(int)metres+" m"),"accuracy is always in the message");
  g.reset();check(!g.sample(400,12,12,250,0)&&!g.sample(400,12,12,250,10_000),"evidence begins");check(!g.sample(400,12,12,250,900_000),"a long loss of signal starts the evidence again");check(!g.sample(400,12,12,250,910_000)&&!g.sample(400,12,12,250,920_000)&&g.sample(400,12,12,250,930_000),"a continuous half minute after the gap counts");
  long sec=1_000_000_000L;
  check(!Core.answers(100*sec,10*sec),"a fix from before the search is not an answer");check(Core.answers(100*sec,100*sec),"a fix from the search is");
  check(Core.replaces(30,0,20,sec,0),"a closer fix wins");check(!Core.replaces(30,0,40,sec,5),"a wider fix in the same place does not");check(Core.replaces(30,0,40,sec,200),"a fix clearly somewhere else wins");check(Core.replaces(30,0,45,20*sec,10),"a newer reasonable fix wins in time");check(!Core.replaces(30,5*sec,10,4*sec,0),"an older fix never wins");
  System.out.println("PASS: "+count+" core checks");
 }
}
