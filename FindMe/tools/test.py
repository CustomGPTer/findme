#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
# FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
# Forks must keep the torusapps.com credit. See NOTICE.
from pathlib import Path
import subprocess,os,xml.etree.ElementTree as ET,re
ROOT=Path(__file__).resolve().parents[1];TC=Path(os.environ.get('FINDME_TOOLCHAIN',ROOT/'toolchain'));OUT=ROOT/'build/core-tests';OUT.mkdir(parents=True,exist_ok=True)
java=TC/'jdk/bin/java'
if not os.access(java,os.X_OK):java.chmod(java.stat().st_mode|0o111)
subprocess.run([str(java),'-jar',str(TC/'ecj-3.42.0.jar'),'-1.8','-nowarn','-d',str(OUT),str(ROOT/'app/src/main/java/com/jonjackson/findme/Core.java'),str(ROOT/'tests/CoreTest.java')],check=True)
subprocess.run([str(TC/'jdk/bin/java'),'-cp',str(OUT),'CoreTest'],check=True)
manifest=ET.parse(ROOT/'app/src/main/AndroidManifest.xml').getroot();ns='{http://schemas.android.com/apk/res/android}'
permissions={n.attrib[ns+'name'] for n in manifest.findall('uses-permission')}
for unwanted in ('INTERNET','ACCESS_NETWORK_STATE','READ_CONTACTS','SEND_SMS','READ_SMS','ACCESS_BACKGROUND_LOCATION','SCHEDULE_EXACT_ALARM'):
 assert 'android.permission.'+unwanted not in permissions,unwanted
assert manifest.find('uses-sdk').attrib[ns+'minSdkVersion']=='29'
app=manifest.find('application');assert app.attrib[ns+'allowBackup']=='false';assert app.attrib[ns+'fullBackupContent']=='false'
assert all(n.attrib.get(ns+'exported')=='false' for n in app.findall('receiver') if n.attrib.get(ns+'name')=='.ReminderReceiver')
source='\n'.join(p.read_text() for p in (ROOT/'app/src/main/java').rglob('*.java'))
assert 'http://' not in source
assert not any(t in source for t in ['HttpURLConnection','WebView','new Socket(','NETWORK_PROVIDER','Log.d(','Log.e('])
assert 'AES/GCM/NoPadding' in source and 'AndroidKeyStore' in source
assert 'FLAG_SECURE' in source and 'FLAG_IMMUTABLE' in source
print('PASS: manifest, network absence, backup, encryption and component checks')
