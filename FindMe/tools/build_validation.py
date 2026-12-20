#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
# FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
# Forks must keep the torusapps.com credit. See NOTICE.
from pathlib import Path
import subprocess,os,zipfile,json
ROOT=Path(__file__).resolve().parents[1];TC=ROOT/'toolchain';BT=TC/'sdk/build-tools/37.0.0';AJ=TC/'sdk/platforms/android-37.2/android.jar';B=ROOT/'build/validation';B.mkdir(parents=True,exist_ok=True);(B/'classes').mkdir(exist_ok=True);(B/'dex').mkdir(exist_ok=True)
env=os.environ.copy();env['JAVA_HOME']=str(TC/'jdk');env['PATH']=str(TC/'jdk/bin')+os.pathsep+env['PATH']
def run(*a):subprocess.run([str(x) for x in a],check=True,env=env)
run(BT/'aapt2','link','-o',B/'unsigned.apk','-I',AJ,'--manifest',ROOT/'tests/android/AndroidManifest.xml')
run(TC/'jdk/bin/java','-jar',TC/'ecj-3.42.0.jar','-1.8','-nowarn','-bootclasspath',AJ,'-classpath',str(AJ)+os.pathsep+str(ROOT/'build/classes')+os.pathsep+str(BT/'core-lambda-stubs.jar'),'-d',B/'classes',*sorted((ROOT/'tests/android').rglob('*.java')))
with zipfile.ZipFile(B/'classes.jar','w') as z:
 for p in (B/'classes').rglob('*.class'):z.write(p,p.relative_to(B/'classes'))
run(BT/'d8','--min-api','29','--lib',AJ,'--classpath',ROOT/'build/classes.jar','--output',B/'dex',B/'classes.jar')
with zipfile.ZipFile(B/'unsigned.apk','a',zipfile.ZIP_DEFLATED) as z:
 for p in (B/'dex').glob('*.dex'):z.write(p,p.name)
run(BT/'zipalign','-f','4',B/'unsigned.apk',B/'aligned.apk')
s=json.loads((ROOT/'private/signing.json').read_text());env['FINDME_STORE_PASS']=s['storePassword'];env['FINDME_KEY_PASS']=s['keyPassword']
run(BT/'apksigner','sign','--ks',ROOT/'private/findme-release.p12','--ks-type','PKCS12','--ks-key-alias',s['alias'],'--ks-pass','env:FINDME_STORE_PASS','--key-pass','env:FINDME_KEY_PASS','--out',B/'FindMe_Validation.apk',B/'aligned.apk')
print(B/'FindMe_Validation.apk')
