import urllib.request
import re

url = "https://developer.huawei.com/consumer/cn/doc/HMSCore-References/ambientlightstatus-0000001050166029"
req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
try:
    html = urllib.request.urlopen(req).read().decode('utf-8')
    text = re.sub(r'<[^>]+>', ' ', html)
    lines = [line.strip() for line in text.split('\n') if line.strip()]
    
    # print lines containing keywords
    for idx, line in enumerate(lines):
        if 'getLightIntensity' in line or 'lux' in line.lower() or 'ambient' in line.lower() or '强度' in line:
            start = max(0, idx - 5)
            end = min(len(lines), idx + 5)
            print("\n".join(lines[start:end]))
            print("---")
except Exception as e:
    print("Error:", e)
