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
# every language has the same wording as English, with the same values in it
RES=ROOT/'app/src/main/res'
def wording(folder):
 root=ET.parse(RES/folder/'strings.xml').getroot();return {n.attrib['name']:n.text or '' for n in root.findall('string')},{n.attrib['name']:[i.text for i in n] for n in root.findall('plurals')}
english,counted=wording('values');values=lambda s:sorted(re.findall(r'%\d\$s',s))
for folder in ('values-b+zh+Hans','values-de','values-es','values-fr','values-pt','values-ru','values-hi'):
 there,plural=wording(folder);assert set(there)==set(english)-{'app_name'},(folder,set(there)^set(english));assert set(plural)==set(counted),folder
 for name,text in there.items():assert values(text)==values(english[name]),(folder,name)
core=(ROOT/'tests/CoreTest.java').read_text()
for name in ('message_from_me','message_from_name','message_time','message_body'):assert '"'+english[name].replace("\\'","'")+'"' in core,name
assert {n.attrib[ns+'name'] for n in ET.parse(RES/'xml/locales_config.xml').getroot()}=={'en','zh-CN','de','es','fr','pt-BR','ru','hi'}
print('PASS: wording in eight languages')
