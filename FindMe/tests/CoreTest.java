// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
import com.jonjackson.findme.Core;
import java.util.TimeZone;
public final class CoreTest {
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
  String m=Core.message("Jon","Main entrance",1795528800000L,53.48,-2.24,12,false);
  check(m.contains("Jon has shared a location with you."),"sender name");check(m.contains("Main entrance"),"meeting note");check(m.contains("GPS accuracy: about 12 m"),"accuracy disclosed");check(m.contains("Fixed location, not live tracking."),"snapshot disclosure");check(!m.contains("utm_")&&!m.contains("findme.com"),"no tracking or intermediary");
  check(Core.message("","",0,0,0,5,true).startsWith("I've shared"),"no-name message");
  check(Core.fresh(130_000_000_000L,10_000_000_000L),"freshness at boundary");check(!Core.fresh(130_000_000_001L,10_000_000_000L),"stale fix rejected");check(!Core.fresh(10L,20L),"future monotonic fix rejected");check(!Core.fresh(10L,0L),"missing timestamp rejected");
  Core.MovementGate g=new Core.MovementGate();
  check(!g.sample(280,10,12,250,0),"first movement sample never triggers");check(!g.sample(280,10,12,250,10_000),"second sample never triggers");check(!g.sample(280,10,12,250,29_999),"30s confirmation boundary");check(g.sample(280,10,12,250,30_000),"confirmed real movement");
  g.reset();check(!g.sample(260,10,12,250,0),"accuracy overlap cannot trigger");g.sample(280,10,12,250,0);check(!g.sample(280,100,12,250,30_000),"poor accuracy resets evidence");check(!g.sample(280,10,12,250,40_000),"fresh evidence after noisy sample");check(!g.sample(280,10,12,250,50_000),"confirmation restarts after noise");check(g.sample(280,10,12,250,70_000),"confirmation eventually resumes");
  g.reset();check(!g.sample(1000,10,Float.NaN,250,0),"invalid baseline rejected");check(!g.sample(1000,10,Float.NaN,250,10_000),"invalid baseline rejected twice");check(!g.sample(1000,10,Float.NaN,250,30_000),"invalid baseline never triggers");
  g.reset();g.sample(1000,10,10,250,0);check(!g.sample(1000,10,10,250,40_000),"two widely separated samples insufficient");check(g.sample(1000,10,10,250,41_000),"three confirmed samples");
  System.out.println("PASS: "+count+" core checks");
 }
}
