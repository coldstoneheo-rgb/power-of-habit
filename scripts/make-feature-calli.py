# 습관의 힘 대표 그림 캘리그래피 시안(12-03) — 지금 판(make-feature-graphic.py)의 고리 자리는 그대로, 오른쪽 글자 자리에 생성형 AI 글자 그림을 떼어 얹는다.
# 글자 그림: 어두운 단색 바탕 위 금색 «습관의 힘»(1376×768 · 오른쪽 아래 생성 도구 표식). 획은 고치지 않고 받은 그대로 떼어 낸다.
# 사용: python scripts/make-feature-calli.py <foreground-1024.png> <글자.png> <출력 feature-1024x500.png>
# 12-03 사용자 선택 = 시안 B(«둥글고 또렷함»). 글자 오른쪽 끝 = 왼쪽 여백(고리 왼쪽 120px)과 같은 120px.
import sys, os
import numpy as np
from PIL import Image, ImageDraw, ImageFont

FG, TEXT_SRC, OUT_PNG = sys.argv[1:4]
OUT = os.path.dirname(OUT_PNG)
SRCS = [('B', TEXT_SRC)]
W, H = 1024, 500
BG = np.array([38, 33, 29], float)      # #26211D
RING_PX, RX = 300, 120
RY = (H - RING_PX) // 2
TEXT_GAP, TEXT_MAX_H = 60, 150   # 고리와 글자 사이 최소 60px · 글자 높이 상한(Noto 판 98px과 비슷한 균형)
NOISE = 0.06                              # 바탕 결(노이즈)로 생기는 아주 옅은 알파는 버린다

# 고리: 지금 판과 같은 방법('RGBa' 곱한 모드로 줄이기)
fg = Image.open(FG).convert('RGBA')
farr = np.asarray(fg).astype(float)
ys, xs = np.nonzero(farr[..., 3] > 8)
n = max(xs.max() + 1 - xs.min(), ys.max() + 1 - ys.min())
ring_piece = farr[ys.min():ys.min() + n, xs.min():xs.min() + n]
ring = np.asarray(fg.crop((xs.min(), ys.min(), xs.min() + n, ys.min() + n)).convert('RGBa').resize((RING_PX, RING_PX), Image.LANCZOS)).astype(float)
ring[..., :3] = np.minimum(ring[..., :3], ring[..., 3:4])

def ref_colors(piece_rgba):
    pa = piece_rgba[..., 3:4] / 255
    return (piece_rgba[..., :3] * pa + BG * (1 - pa))[piece_rgba[..., 3] > 8]

def extract_text(path):
    src = np.asarray(Image.open(path).convert('RGB')).astype(float)
    h, w, _ = src.shape
    # 바탕색 = 네 귀퉁이(표식 자리 제외) 중앙값
    corners = np.concatenate([src[8:60, 8:60].reshape(-1, 3), src[8:60, -60:-8].reshape(-1, 3), src[-60:-8, 8:60].reshape(-1, 3)])
    b = np.median(corners, axis=0)
    d = src - b
    a = np.clip((d / (255.0 - b)).max(axis=2), 0, 1)
    a = np.clip((a - NOISE) / (1 - NOISE), 0, 1)
    # 생성 도구 표식(오른쪽 아래 별 · 딱지) 자리는 지운다: 글자 덩어리 밖 오른쪽 아래 사분면
    yy, xx = np.mgrid[0:h, 0:w]
    a[(xx > w * 0.80) & (yy > h * 0.72)] = 0
    F = np.where(a[..., None] > 1e-4, b + d / np.maximum(a[..., None], 1e-4), b)
    F = np.clip(F, 0, 255)
    ys, xs = np.nonzero(a > 0.15)
    x0, x1, y0, y1 = xs.min() - 6, xs.max() + 7, ys.min() - 6, ys.max() + 7
    rgba = np.dstack([F, a * 255])[y0:y1, x0:x1]
    return rgba, b

results = {}
for key, path in SRCS:
    text, srcbg = extract_text(path)
    th, tw = text.shape[:2]
    max_w = W - RX - (RX + RING_PX + TEXT_GAP)   # 오른쪽 여백 = 왼쪽 여백(RX)
    s = min(max_w / tw, TEXT_MAX_H / th)
    nw, nh = int(round(tw * s)), int(round(th * s))
    t_img = Image.fromarray(text.astype(np.uint8), 'RGBA').convert('RGBa').resize((nw, nh), Image.LANCZOS)
    t = np.asarray(t_img).astype(float)
    t[..., :3] = np.minimum(t[..., :3], t[..., 3:4])

    canvas = np.zeros((H, W, 3), float) + BG
    a = ring[..., 3:4] / 255
    canvas[RY:RY + RING_PX, RX:RX + RING_PX] = ring[..., :3] + canvas[RY:RY + RING_PX, RX:RX + RING_PX] * (1 - a)
    tx, ty = W - RX - nw, (H - nh) // 2
    a = t[..., 3:4] / 255
    canvas[ty:ty + nh, tx:tx + nw] = t[..., :3] + canvas[ty:ty + nh, tx:tx + nw] * (1 - a)
    img = Image.fromarray(np.clip(np.round(canvas), 0, 255).astype(np.uint8), 'RGB')
    out = OUT_PNG
    img.save(out)

    # 검사 3-1: 기준 = 고리 · 글자를 줄이지 않고 #26211D에 합성했을 때의 색 범위(글자 금색을 기준에 더함)
    ref = np.concatenate([ref_colors(ring_piece), ref_colors(text)])
    lim_rg = (ref[:, 0] - ref[:, 1]).max() + 6
    lim_gb = (ref[:, 1] - ref[:, 2]).max() + 6
    lim_l = ref.max(axis=1).max() + 3
    o = np.asarray(img).astype(float)
    R, G, B = o[..., 0], o[..., 1], o[..., 2]
    bad = (R < G - 6) | (G < B - 6) | (R - G > lim_rg) | (G - B > lim_gb) | (o.max(axis=2) > lim_l)
    # 바탕이 한 색인지: 고리 · 글자 밖 픽셀이 모두 #26211D
    mask = np.ones((H, W), bool)
    mask[RY:RY + RING_PX, RX:RX + RING_PX] = False
    mask[ty:ty + nh, tx:tx + nw] = False
    bg_off = int((np.abs(o[mask] - BG).max(axis=1) > 0).sum())
    # 글자 상자 안의 바탕(글자 알파 0인 곳)도 #26211D
    tb = (t[..., 3] == 0)
    bg_box_off = int((np.abs(o[ty:ty + nh, tx:tx + nw][tb] - BG).max(axis=1) > 0).sum())
    # 4배 크롭: 글자 앞쪽(«습관») 둘레
    cw = min(160, nw)
    img.crop((tx, ty, tx + cw, ty + nh)).resize((cw * 4, nh * 4), Image.NEAREST).save(os.path.join(OUT, 'feature-crop-text.png'))
    results[key] = img
    print(f'{key}: 원본 바탕 {tuple(srcbg.round(1))} · 글자 {nw}×{nh} @({tx},{ty}) · 3-1 바탕~금색 밖 = {int(bad.sum())} · 바탕 밖 픽셀(상자 밖 {bg_off} · 상자 안 {bg_box_off})')

img.resize((330, round(H * 330 / W)), Image.LANCZOS).save(os.path.join(OUT, 'feature-small-330.png'))
if bad.sum() or bg_off or bg_box_off:
    sys.exit(1)
