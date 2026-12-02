# 습관의 힘 런처 · 스토어 아이콘 만들기 (넓은 금띠 판, 12-03)
# 원본에서 고리와 체크만 떼어(바탕색 역합성 알파 × 반지름 마스크) adaptive 전경 · 단색 · 옛 아이콘 · 스토어 512를 만든다.
# 사용: python scripts/make-launcher-icon.py <원본.png> <레포 res 폴더> <출력 폴더>
import sys, os
import numpy as np
from PIL import Image, ImageDraw

if len(sys.argv) != 4:
    sys.exit('사용: python scripts/make-launcher-icon.py <원본.png> <res 폴더> <출력 폴더>')
SRC, RES, OUT = sys.argv[1], sys.argv[2], sys.argv[3]
# 아래 BG · CX · R_RING · R_CUT 은 12-03 확정 원본(1024px) 한 장에서 잰 값이다 — 다른 원본이면 다시 재야 한다.
BG = np.array([38, 33, 29], float)          # 원본 바탕(#26211D) — 네 귀퉁이 안쪽 측정값
CX = CY = 512.0                              # 고리 중심(원본 1024)
R_RING = 362.0                               # 고리 바깥 끝(밝기 > 100 은 357, 테두리 그늘 포함 362)
R_CUT0, R_CUT1 = 366.0, 374.0                # 이 밖(번쩍임 빛살 · 흰 귀퉁이 · 표식)은 버린다
RING_FRAC = 0.58                             # adaptive 108dp 캔버스에서 고리 지름 비율(= 62.6dp < 안전 영역 66dp)
MONO_FRAC = 0.44                             # 단색(테마) 층 고리 지름 = 108dp의 44% = 47.5dp = 보이는 원(72dp)의 66% — 다른 앱 테마 그림과 크기를 맞춤(LC 12-03)
STORE_FRAC = 0.70                            # 스토어 512에서 고리 지름 비율(원본 둥근 네모 안 비율 0.707과 같게)

src = np.asarray(Image.open(SRC).convert('RGB')).astype(float)
h, w, _ = src.shape
yy, xx = np.mgrid[0:h, 0:w]
rr = np.hypot(xx - CX, yy - CY)

# 1) 바탕 위 합성을 되돌린다: C = a·F + (1-a)·B → a = max_c (C-B)/(255-B), F = B + (C-B)/a
d = src - BG
a = np.clip((d / (255.0 - BG)).max(axis=2), 0, 1)
radial = np.clip((R_CUT1 - rr) / (R_CUT1 - R_CUT0), 0, 1)
a = a * radial
F = np.where(a[..., None] > 1e-4, BG + d / np.maximum(a[..., None], 1e-4), BG)
F = np.clip(F, 0, 255)
fg = np.dstack([F, a * 255]).astype(np.uint8)
fg_img = Image.fromarray(fg, 'RGBA')

def fg_canvas(px, frac):
    """px 정사각 캔버스 가운데에 고리 지름 = frac·px 로 놓은 전경."""
    ring_d = frac * px
    s = ring_d / (2 * R_RING)                # 원본 → 출력 배율
    crop = int(round(2 * R_CUT1))
    box = (int(CX - R_CUT1), int(CY - R_CUT1), int(CX - R_CUT1) + crop, int(CY - R_CUT1) + crop)
    piece = fg_img.crop(box)
    # 알파 곱한 상태로 줄여야 테두리에 검은 테가 생기지 않는다
    arr = np.asarray(piece).astype(float)
    prem = np.dstack([arr[..., :3] * arr[..., 3:4] / 255, arr[..., 3]])
    side = max(1, int(round(crop * s)))
    pr = Image.fromarray(prem.astype(np.uint8), 'RGBA').resize((side, side), Image.LANCZOS)
    pa = np.asarray(pr).astype(float)
    al = pa[..., 3:4]
    rgb = np.where(al > 0, np.clip(pa[..., :3] * 255 / np.maximum(al, 1), 0, 255), 0)
    small = Image.fromarray(np.dstack([rgb, al]).astype(np.uint8), 'RGBA')
    canvas = Image.new('RGBA', (px, px), (0, 0, 0, 0))
    off = (px - side) // 2
    canvas.paste(small, (off, off))   # 마스크 없이 — 투명 캔버스에 마스크 붙이면 알파가 a² 로 어두워진다
    # 줄일 때 번진 희미한 픽셀이 안전 원(지름 66/108) 밖으로 나가지 않게 자른다
    arr = np.asarray(canvas).copy(); yy2, xx2 = np.mgrid[0:px, 0:px]
    lim = px * 33.0 / 108
    arr[..., 3] = (arr[..., 3] * np.clip(lim - np.hypot(xx2 - px / 2 + 0.5, yy2 - px / 2 + 0.5) + 0.5, 0, 1)).astype(np.uint8)
    return Image.fromarray(arr, 'RGBA')

def composite(px, frac):
    bg = Image.new('RGBA', (px, px), tuple(int(v) for v in BG) + (255,))
    return Image.alpha_composite(bg, fg_canvas(px, frac))

def mono(px, frac):
    c = fg_canvas(px, frac)
    al = np.asarray(c)[..., 3].astype(float) / 255
    al = np.clip((al - 0.04) / 0.12, 0, 1)    # 어두운 청동 부분도 몸통으로(빈틈 없이) · 바탕 잡티는 버림
    yy2, xx2 = np.mgrid[0:px, 0:px]; rmax = frac * px / 2
    al = al * np.clip(rmax - np.hypot(xx2 - px / 2 + 0.5, yy2 - px / 2 + 0.5) + 0.5, 0, 1)   # 번쩍임 혹은 고리 밖으로 안 나가게
    out = np.zeros((px, px, 4), np.uint8); out[..., :3] = 255; out[..., 3] = (al * 255).astype(np.uint8)
    return Image.fromarray(out, 'RGBA')

def mask(px, shape, ss=4):
    m = Image.new('L', (px * ss, px * ss), 0); dr = ImageDraw.Draw(m)
    if shape == 'circle':
        dr.ellipse((0, 0, px * ss - 1, px * ss - 1), fill=255)
    else:
        dr.rounded_rectangle((0, 0, px * ss - 1, px * ss - 1), radius=int(px * ss * 0.22), fill=255)
    return m.resize((px, px), Image.LANCZOS)

DENS = {'mdpi': 1, 'hdpi': 1.5, 'xhdpi': 2, 'xxhdpi': 3, 'xxxhdpi': 4}
for name, k in DENS.items():
    d = os.path.join(RES, f'mipmap-{name}'); os.makedirs(d, exist_ok=True)
    p108 = int(round(108 * k))
    fg_canvas(p108, RING_FRAC).save(os.path.join(d, 'ic_launcher_foreground.webp'), lossless=True)
    mono(p108, MONO_FRAC).save(os.path.join(d, 'ic_launcher_monochrome.webp'), lossless=True)
    # API 24 ~ 25 옛 아이콘: adaptive 의 보이는 72dp 영역을 그대로 44dp 모양 안에(가장자리 2dp)
    p48 = int(round(48 * k)); inner = int(round(44 * k)); pad = (p48 - inner) // 2
    full = composite(inner * 3 // 2 if (inner * 3) % 2 == 0 else inner * 3 // 2 + 1, RING_FRAC)
    vis = full.crop(((full.width - inner) // 2, (full.width - inner) // 2, (full.width - inner) // 2 + inner, (full.width - inner) // 2 + inner))
    for fname, shape in (('ic_launcher.webp', 'rr'), ('ic_launcher_round.webp', 'circle')):
        out = Image.new('RGBA', (p48, p48), (0, 0, 0, 0))
        v = vis.copy(); v.putalpha(mask(inner, shape)); out.paste(v, (pad, pad))
        out.save(os.path.join(d, fname), lossless=True)

os.makedirs(OUT, exist_ok=True)
composite(512, STORE_FRAC).convert('RGB').save(os.path.join(OUT, 'icon-512.png'))
fg_canvas(1024, RING_FRAC).save(os.path.join(OUT, 'foreground-1024.png'))
mono(1024, MONO_FRAC).save(os.path.join(OUT, 'monochrome-1024.png'))

# 확인판: 원 · 둥근 네모 마스크(72dp 보이는 영역) 192/96/64/48 + 단색 + 스토어
def launcher_view(px, shape):
    full = composite(int(round(px * 1.5)), RING_FRAC)
    o = (full.width - px) // 2
    vis = full.crop((o, o, o + px, o + px))
    vis = vis.copy(); vis.putalpha(mask(px, shape)); return vis
sheet = Image.new('RGBA', (1180, 560), (236, 236, 232, 255))
x = 20
for shape, y in (('circle', 30), ('rr', 290)):
    x = 20
    for px in (192, 96, 64, 48):
        sheet.alpha_composite(launcher_view(px, shape), (x, y)); x += px + 30
    m = mono(int(192 * 1.5), MONO_FRAC); o = (m.width - 192) // 2
    mv = m.crop((o, o, o + 192, o + 192)); tile = Image.new('RGBA', (192, 192), (60, 64, 72, 255))
    mm = Image.new('RGBA', (192, 192), (0, 0, 0, 0)); mm.paste(tile, (0, 0), mask(192, shape)); mm.alpha_composite(Image.composite(Image.new('RGBA', (192, 192), (200, 220, 255, 255)), Image.new('RGBA', (192, 192), (0, 0, 0, 0)), mv.split()[3]))
    sheet.alpha_composite(mm, (x, y)); x += 222
st = composite(512, STORE_FRAC).resize((192, 192), Image.LANCZOS)
sheet.alpha_composite(st, (x, 30))
sheet.convert('RGB').save(os.path.join(OUT, 'check-sizes.png'))
print('ok')
