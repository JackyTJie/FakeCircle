"""Download Picsum/Unsplash demo assets and record original author/source. No user photos."""
import concurrent.futures, json, pathlib, urllib.request, time
ROOT = pathlib.Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'app/src/main/assets'
def get(url):
    last = None
    for attempt in range(4):
        try:
            with urllib.request.urlopen(urllib.request.Request(url, headers={'User-Agent':'FakeCircle/0.1 (open source demo assets)'}), timeout=30) as res: return res.read()
        except Exception as e:
            last = e
            time.sleep(attempt + 1)
    raise last

def main():
    items = []
    for page in (1,2): items += json.loads(get(f'https://picsum.photos/v2/list?page={page}&limit=100'))
    unique = list({i['id']: i for i in items}.values())
    assert len(unique) >= 200
    (ASSETS/'avatars').mkdir(parents=True,exist_ok=True)
    def download(pair):
        n, item = pair
        target = ASSETS/'avatars'/f'{n:03d}.jpg'
        if not target.exists(): target.write_bytes(get(f"https://picsum.photos/id/{item['id']}/160/160"))
        return {'file':f'avatars/{n:03d}.jpg','author':item['author'],'source':item['url'],'download':f"https://picsum.photos/id/{item['id']}/160/160"}
    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool: sources = list(pool.map(download,enumerate(unique[:200])))
    ids = [29, 10, 15, 42, 43, 49, 54, 57, 58, 71, 76, 82]
    for n, pid in enumerate(ids):
        info = json.loads(get(f'https://picsum.photos/id/{pid}/info'))
        name = 'cover.jpg' if n == 0 else f'photo_{n-1}.jpg'
        target = ASSETS/name
        if not target.exists(): target.write_bytes(get(f'https://picsum.photos/id/{pid}/900/900'))
        sources.append({'file':name,'author':info['author'],'source':info['url'],'download':f'https://picsum.photos/id/{pid}/900/900'})
    (ASSETS/'asset_sources.json').write_text(json.dumps(sources,ensure_ascii=False,indent=2))
    print(f'Prepared {len(sources)} images with source records')
if __name__ == '__main__': main()
