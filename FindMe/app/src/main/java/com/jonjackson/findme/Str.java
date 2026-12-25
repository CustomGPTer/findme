// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.findme;
import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.os.LocaleList;
import java.util.Locale;
/** On-screen text, read from res/values/strings.xml in the phone's language or the one chosen in Settings. */
public final class Str {
 private static volatile Context app,fixed;
 private static volatile String fixedTag="",chosen;
 /** Languages FindMe has text for, in the order shown. Keep res/xml/locales_config.xml in step. */
 static final String[] LANGUAGES={"en","zh-CN","de","es","fr","pt-BR","ru","hi"};
 /** Each language's name written in that language, matching LANGUAGES. */
 private static final String[] NAMES={"English","简体中文","Deutsch","Español","Français","Português (Brasil)","Русский","हिन्दी"};
 private Str(){}
 /** Called first by every screen, service and receiver that shows text. */
 public static void init(Context c){Context a=c.getApplicationContext();app=a==null?c:a;}
 public static String t(int id){return context().getString(id);}
 public static String f(int id,Object... args){return context().getString(id,args);}
 /** Counted text, with the right plural form for the language. */
 public static String q(int id,int n,Object... args){return context().getResources().getQuantityString(id,n,args);}
 /** The language in use: "" follows the phone (and Android's App languages), a tag from LANGUAGES fixes it. Kept in the encrypted store with the other settings. */
 public static String language(){String l=chosen;if(l==null){try{l=valid(Vault.read(app).optString("language"));}catch(Exception e){return "";}chosen=l;}return l;}
 private static String valid(String tag){for(String l:LANGUAGES)if(l.equals(tag))return tag;return "";}
 public static void choose(String tag){Vault.put(app,"language",tag.isEmpty()?null:tag);chosen=tag;}
 /** The name shown in Settings, written in its own language. */
 public static String name(String tag){for(int i=0;i<LANGUAGES.length;i++)if(LANGUAGES[i].equals(tag))return NAMES[i];return t(R.string.language_automatic);}
 /** For dates, capitals and thousands in what is shown. Anything stored, compared or put in a link never uses this. */
 public static Locale locale(){String code=t(R.string.language_code);return code.equals("en")?Locale.UK:Locale.forLanguageTag(code);}
 /** Space between letters. Hindi letters are joined along the top, so they are never spaced out. */
 public static float spacing(float space){return t(R.string.language_code).equals("hi")?0:space;}
 /** Called from attachBaseContext, so a screen and its dialogs all use the chosen language. */
 public static void apply(Activity a){String tag=language();if(!tag.isEmpty())a.applyOverrideConfiguration(only(tag));}
 private static Configuration only(String tag){Configuration c=new Configuration();c.setLocales(LocaleList.forLanguageTags(tag));return c;}
 private static Context context(){
  String tag=language();if(tag.isEmpty())return app;
  Context c=fixed;if(c==null||!tag.equals(fixedTag)){c=app.createConfigurationContext(only(tag));fixed=c;fixedTag=tag;}
  return c;
 }
}
