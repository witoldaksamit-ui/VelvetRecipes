#!/usr/bin/env python3
"""Buduje samodzielną stronę artefaktu (dane i zdjęcia wbudowane) z recipes.json + index.html.
Użycie: python3 tools/build_artifact.py [katalog_wyjściowy]  (domyślnie /home/claude/artifact)"""
import base64, io, json, os, sys
from PIL import Image

root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
out = sys.argv[1] if len(sys.argv) > 1 else '/home/claude/artifact'
os.makedirs(out, exist_ok=True)

data = json.load(open(os.path.join(root, 'recipes.json'), encoding='utf8'))
# każdy przepis dostaje stały numer (pole num); nowe przepisy dostają kolejny wolny numer
_n = max([r.get('num', 0) for r in data] + [0])
_changed = False
for r in data:
    if not r.get('num'):
        _n += 1; r['num'] = _n; _changed = True
if _changed:
    json.dump(data, open(os.path.join(root, 'recipes.json'), 'w', encoding='utf8'), ensure_ascii=False, indent=1, sort_keys=True)
for r in data:
    img = r.get('image')
    if img and not img.startswith(('https://', 'data:')):
        im = Image.open(os.path.join(root, img)).convert('RGB')
        im.thumbnail((640, 640))
        buf = io.BytesIO()
        im.save(buf, 'JPEG', quality=72, optimize=True)
        r['image'] = 'data:image/jpeg;base64,' + base64.b64encode(buf.getvalue()).decode()

html = open(os.path.join(root, 'index.html'), encoding='utf8').read()
old_re = r"/^(images\/[\w.-]+|https:\/\/)/"
assert old_re in html
html = html.replace(old_re, r"/^(data:image\/jpeg;base64,|images\/[\w.-]+|https:\/\/)/")
# usuń manifest/service worker i podmień pobieranie JSON-a na dane wbudowane
lines = [l for l in html.split('\n')
         if 'serviceWorker' not in l and 'rel="manifest"' not in l and 'rel="icon"' not in l and 'theme-color' not in l]
html = '\n'.join(lines)
fi = html.index("fetch('recipes.json'")
fe = html.index("\n", fi)
html = html[:fi] + "items=JSON.parse(document.getElementById('d').textContent);loaded=true;render();" + html[fe:]
payload = json.dumps(data, ensure_ascii=False).replace('</', '<\\/')
html = html.replace('<script>\nvar items=', '<script type="application/json" id="d">' + payload + '</script>\n<script>\nvar items=', 1)
assert 'id="d"' in html
open(os.path.join(out, 'index.html'), 'w', encoding='utf8').write(html)
print(len(data), 'przepisów,', round(len(html) / 1024), 'KB ->', out)
