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
 public static synchronized JSONObject read(Context c) {
  String raw=c.getSharedPreferences("vault",0).getString("cipher",null);if(raw==null)return new JSONObject();
  try{String[] p=raw.split(":");Cipher ci=Cipher.getInstance("AES/GCM/NoPadding");ci.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Base64.decode(p[0],2)));return new JSONObject(new String(ci.doFinal(Base64.decode(p[1],2)),"UTF-8"));}
  catch(Exception e){throw new IllegalStateException("Private storage could not be unlocked. Reset FindMe in Android settings to start again.",e);}
 }
 public static synchronized void write(Context c,JSONObject obj) {
  try{Cipher ci=Cipher.getInstance("AES/GCM/NoPadding");ci.init(Cipher.ENCRYPT_MODE,key());String raw=Base64.encodeToString(ci.getIV(),2)+":"+Base64.encodeToString(ci.doFinal(obj.toString().getBytes("UTF-8")),2);if(!c.getSharedPreferences("vault",0).edit().putString("cipher",raw).commit())throw new IllegalStateException("Storage is full");}
  catch(Exception e){throw new IllegalStateException("FindMe could not save private data.",e);}
 }
 public static synchronized void put(Context c,String k,Object value){try{JSONObject o=read(c);if(value==null)o.remove(k);else o.put(k,value);write(c,o);}catch(org.json.JSONException e){throw new IllegalStateException(e);}}
 public static synchronized JSONObject object(Context c,String k){return read(c).optJSONObject(k);}
 public static synchronized void reset(Context c){c.getSharedPreferences("vault",0).edit().clear().commit();try{KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);ks.deleteEntry(ALIAS);}catch(Exception ignored){}}
}
