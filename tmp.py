import urllib.request
import os

req = urllib.request.Request(
    'https://image2url.com/r2/default/images/1774376310958-ab798dbe-e445-463a-a7ab-fa49d59213a7.jpg',
    data=None, 
    headers={
        'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)'
    }
)

p = os.path.join('C:\\', 'Users', 'AISHWARYA', 'AndroidStudioProjects', 'EEGFilterPro', 'app', 'src', 'main', 'res', 'drawable', 'splash_ref_final.jpg')
with urllib.request.urlopen(req) as response, open(p, 'wb') as out_file:
    data = response.read()
    out_file.write(data)
