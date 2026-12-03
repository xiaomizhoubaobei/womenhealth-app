import urllib.request
import re
import sys

try:
    url = sys.argv[1]
    req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
    html = urllib.request.urlopen(req).read().decode('utf-8')
    text = re.sub(r'<[^>]+>', ' ', html)
    lines = [line.strip() for line in text.splitlines() if line.strip()]
    for idx, line in enumerate(lines):
        if 'BehaviorStatus' in line or 'get' in line:
            print(line)
except Exception as e:
    print(e)
