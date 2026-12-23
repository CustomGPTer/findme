#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
# FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
# Forks must keep the torusapps.com credit. See NOTICE.
"""Offline Linux x86_64 build. Python 3 + bundled OpenJDK/Android SDK. No Gradle/network."""
from pathlib import Path
import subprocess, shutil, os, zipfile, json, sys
ROOT=Path(__file__).resolve().parents[1]
TC=Path(os.environ.get('FINDME_TOOLCHAIN',ROOT/'toolchain'))
JAVA=TC/'jdk/bin/java';JAVAC=TC/'jdk/bin/javac';KEYTOOL=TC/'jdk/bin/keytool'
BT=TC/'sdk/build-tools/37.0.0';ANDROID=TC/'sdk/platforms/android-37.2/android.jar'
BUILD=ROOT/'build';RES=ROOT/'app/src/main/res';SRC=ROOT/'app/src/main/java'
ENV=os.environ.copy();ENV['JAVA_HOME']=str(TC/'jdk');ENV['PATH']=str(TC/'jdk/bin')+os.pathsep+ENV['PATH']
def run(*args):subprocess.run([str(a) for a in args],check=True,cwd=ROOT,env=ENV)
def main():
 for executable in list((TC/'jdk/bin').iterdir())+[BT/name for name in ('aapt2','d8','zipalign','apksigner')]:
  if executable.is_file() and not os.access(executable,os.X_OK):executable.chmod(executable.stat().st_mode|0o111)
 BUILD.mkdir(exist_ok=True)
 for folder in ('classes','dex','generated'):
  shutil.rmtree(BUILD/folder,ignore_errors=True);(BUILD/folder).mkdir()
 run(BT/'aapt2','compile','--dir',RES,'-o',BUILD/'resources.zip')
 run(BT/'aapt2','link','-o',BUILD/'unsigned.apk','-I',ANDROID,'--manifest',ROOT/'app/src/main/AndroidManifest.xml','--java',BUILD/'generated','--auto-add-overlay',BUILD/'resources.zip')
 sources=sorted(SRC.rglob('*.java'))+list((BUILD/'generated').rglob('*.java'))
 run(JAVA,'-jar',TC/'ecj-3.42.0.jar','-1.8','-encoding','UTF-8','-bootclasspath',ANDROID,'-classpath',str(ANDROID)+os.pathsep+str(BT/'core-lambda-stubs.jar'),'-d',BUILD/'classes',*sources)
 with zipfile.ZipFile(BUILD/'classes.jar','w') as z:
  for p in (BUILD/'classes').rglob('*.class'):z.write(p,p.relative_to(BUILD/'classes'))
 run(BT/'d8','--min-api','29','--lib',ANDROID,'--output',BUILD/'dex',BUILD/'classes.jar')
 with zipfile.ZipFile(BUILD/'unsigned.apk','a',zipfile.ZIP_DEFLATED) as z:
  for p in (BUILD/'dex').glob('*.dex'):z.write(p,p.name)
 run(BT/'zipalign','-f','-p','4',BUILD/'unsigned.apk',BUILD/'aligned.apk')
 signing=ROOT/'private/signing.json'
 if not signing.is_file():
  # The release key is kept privately and is never published. Without it the
  # build stops with an unsigned APK, which is enough to check that a published
  # release was built from this source (see .github/verify_apk.py).
  import re as _r;v=_r.search(r'android:versionName="([^"]+)"',(ROOT/'app/src/main/AndroidManifest.xml').read_text()).group(1)
  out=BUILD/f'FindMe_{v}-unsigned.apk';shutil.copyfile(BUILD/'aligned.apk',out);print(out);return
 s=json.loads(signing.read_text());env=ENV.copy();env['FINDME_STORE_PASS']=s['storePassword'];env['FINDME_KEY_PASS']=s['keyPassword']
 import re as _re;version=_re.search(r'android:versionName="([^"]+)"',(ROOT/'app/src/main/AndroidManifest.xml').read_text()).group(1);out=BUILD/f'FindMe_{version}.apk'
 ks=ROOT/'private/findme-release.p12';kt='PKCS12'
 if not ks.is_file():ks=ROOT/'private/findme-release.jks';kt='JKS'
 subprocess.run([str(BT/'apksigner'),'sign','--ks',str(ks),'--ks-type',kt,'--ks-key-alias',s['alias'],'--ks-pass','env:FINDME_STORE_PASS','--key-pass','env:FINDME_KEY_PASS','--v1-signing-enabled','false','--v2-signing-enabled','false','--v3-signing-enabled','true','--out',str(out),str(BUILD/'aligned.apk')],check=True,env=env)
 run(BT/'apksigner','verify','--verbose',out)
 print(out)
if __name__=='__main__':main()
