// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.findme;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;
/** Pure, platform-independent sharing and movement rules. */
public final class Core {
 private Core() {}
 public static String coordinates(double lat,double lon) {
  if(!Double.isFinite(lat)||!Double.isFinite(lon)||Math.abs(lat)>90||Math.abs(lon)>180) throw new IllegalArgumentException("Invalid coordinates");
  return String.format(Locale.US,"%.6f,%.6f",lat,lon);
 }
 public static String google(double lat,double lon) {return "https://www.google.com/maps/search/?api=1&query="+coordinates(lat,lon).replace(",","%2C");}
 public static String waze(double lat,double lon) {return "https://www.waze.com/ul?ll="+coordinates(lat,lon).replace(",","%2C")+"&navigate=yes";}
 public static String clean(String s,int max) {return s==null?"":s.replaceAll("[\\p{Cntrl}&&[^\\n]]", "").trim().substring(0,Math.min(max,s.replaceAll("[\\p{Cntrl}&&[^\\n]]", "").trim().length()));}
 public static String message(String name,String note,long timestamp,double lat,double lon,float accuracy) {
  String sender=clean(name,60); if(sender.isEmpty()) sender="I";
  String time=new SimpleDateFormat("dd MMM yyyy, HH:mm z",Locale.UK).format(new Date(timestamp));
  String intro=sender.equals("I")?"I've shared my location with you.":sender+" has shared a location with you.";
  String n=clean(note,400);
  return intro+"\nShared: "+time+(n.isEmpty()?"":"\n"+n)+"\n\nGoogle Maps:\n"+google(lat,lon)+"\n\nWaze:\n"+waze(lat,lon)+"\n\nCoordinates: "+coordinates(lat,lon)+"\nGPS accuracy: about "+Math.round(accuracy)+" m"+"\n\nFixed location, not live tracking.";
 }
 public static boolean fresh(long nowNanos,long fixNanos) {long age=nowNanos-fixNanos; return fixNanos>0 && age>=0 && age<=120_000_000_000L;}
 /**
  * Whether a new fix should replace the one already held during the same search. Closer is better, but a fix that is
  * clearly somewhere else, or a good deal newer and still reasonable, wins even when its circle is a little wider.
  */
 public static boolean replaces(float heldAccuracy,long heldNanos,float newAccuracy,long newNanos,double metresApart) {
  if(newNanos<=heldNanos)return false;
  if(newAccuracy<=heldAccuracy)return true;
  if(metresApart>heldAccuracy+newAccuracy)return true;
  return newNanos-heldNanos>=15_000_000_000L&&newAccuracy<=heldAccuracy*2;
 }
 /** Only a fix taken after the search began counts as an answer to it. */
 public static boolean answers(long askedNanos,long fixNanos){return fixNanos>=askedNanos;}
 public static final class MovementGate {
  /** Readings are asked for every 10 seconds. Longer than this without one, and the evidence starts again. */
  public static final long MAX_GAP=45_000;
  private long first=-1,last=-1; private int samples;
  public void reset(){first=-1;last=-1;samples=0;}
  public boolean sample(double distance,float accuracy,float originalAccuracy,double threshold,long elapsed) {
   if(!Double.isFinite(distance)||!Float.isFinite(accuracy)||accuracy<=0||accuracy>50||!Float.isFinite(originalAccuracy)||!Double.isFinite(threshold)||threshold<=0||originalAccuracy<=0||originalAccuracy>50||distance-accuracy-originalAccuracy<threshold){reset();return false;}
   if(first<0||elapsed<last||elapsed-last>MAX_GAP){first=elapsed;last=elapsed;samples=1;return false;}
   last=elapsed;
   samples++;return samples>=3 && elapsed-first>=30_000;
  }
 }
}
