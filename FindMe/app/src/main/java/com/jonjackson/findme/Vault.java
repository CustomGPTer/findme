// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.findme;
import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import org.json.JSONObject;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
/** Every persisted user value is AES-GCM encrypted with an Android Keystore key. */
public final class Vault {
 private static final String ALIAS="findme.private.v1";
 private static SecretKey key() throws Exception {
  KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
  if(ks.containsAlias(ALIAS)) return (SecretKey)ks.getKey(ALIAS,null);
  KeyGenerator gen=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
  gen.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
  return gen.generateKey();
 }
 /** Changes the whole of the stored data in one go. */
 public interface Edit { void to(JSONObject all) throws org.json.JSONException; }

 // What is stored is held in memory after the first read. Changes show there at once, and one worker encrypts and
 // writes them in order, so screens never wait for storage. If a write fails the change is kept here to try again.
 private static JSONObject held;
 private static boolean unsaved;
 private static Runnable onFailure;
 private static final java.util.concurrent.ExecutorService WORKER=java.util.concurrent.Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"vault");t.setDaemon(true);return t;});
 private static final android.os.Handler MAIN=new android.os.Handler(android.os.Looper.getMainLooper());

 private static JSONObject load(Context c) {
  String raw=c.getSharedPreferences("vault",0).getString("cipher",null);if(raw==null)return new JSONObject();
  try{String[] p=raw.split(":");Cipher ci=Cipher.getInstance("AES/GCM/NoPadding");ci.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Base64.decode(p[0],2)));return new JSONObject(new String(ci.doFinal(Base64.decode(p[1],2)),"UTF-8"));}
  catch(Exception e){throw new IllegalStateException("Private storage could not be unlocked. Reset FindMe in Android settings to start again.",e);}
 }
 private static void save(Context c,String json) {
  try{Cipher ci=Cipher.getInstance("AES/GCM/NoPadding");ci.init(Cipher.ENCRYPT_MODE,key());String raw=Base64.encodeToString(ci.getIV(),2)+":"+Base64.encodeToString(ci.doFinal(json.getBytes("UTF-8")),2);if(!c.getSharedPreferences("vault",0).edit().putString("cipher",raw).commit())throw new IllegalStateException("Storage is full");}
  catch(Exception e){throw new IllegalStateException("FindMe could not save private data.",e);}
 }
 private static JSONObject copy(JSONObject o){try{return new JSONObject(o.toString());}catch(org.json.JSONException e){throw new IllegalStateException(e);}}
 private static JSONObject all(Context c){if(held==null)held=load(c);return held;}

 public static synchronized JSONObject read(Context c){return copy(all(c));}
 public static synchronized JSONObject object(Context c,String k){JSONObject o=all(c).optJSONObject(k);return o==null?null:copy(o);}
 public static void put(Context c,String k,Object value){edit(c,o->{if(value==null)o.remove(k);else o.put(k,value);});}
 public static synchronized void edit(Context c,Edit e){
  JSONObject next=copy(all(c));
  try{e.to(next);}catch(org.json.JSONException x){throw new IllegalStateException(x);}
  held=next;write(c);
 }
 private static void write(Context c){
  Context app=c.getApplicationContext()==null?c:c.getApplicationContext();
  WORKER.execute(()->{
   String json;synchronized(Vault.class){if(held==null)return;json=held.toString();}
   try{save(app,json);synchronized(Vault.class){unsaved=false;}}
   catch(RuntimeException e){Runnable r;synchronized(Vault.class){unsaved=true;r=onFailure;}if(r!=null)MAIN.post(r);}
  });
 }
 /** Tries again to write what couldn't be saved. */
 public static synchronized void retry(Context c){if(held!=null)write(c);}
 /** Told on the main thread each time a write fails. Pass null to stop. */
 public static synchronized void watch(Runnable r){onFailure=r;}
 /** Runs [then] on the main thread once everything asked for so far has been written, or has failed. */
 public static void after(java.util.function.Consumer<Boolean> then){WORKER.execute(()->{boolean ok;synchronized(Vault.class){ok=!unsaved;}MAIN.post(()->then.accept(ok));});}
 /** Waits briefly for outstanding writes. For receivers and services, whose process can end as soon as they return. */
 public static boolean flush(){
  try{WORKER.submit(()->{}).get(4,java.util.concurrent.TimeUnit.SECONDS);}catch(Exception e){return false;}
  synchronized(Vault.class){return !unsaved;}
 }
 /** Forgets what is held in memory, as a new process would. */
 static synchronized void forget(){held=null;unsaved=false;}
}
