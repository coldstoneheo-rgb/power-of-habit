# 습관의 힘 스토어 대표 그림(피처 그래픽) 1024×500 만들기 (넓은 금띠 판, 12-03)
# 바탕 = 아이콘 바탕 #26211D · 왼쪽 = make-launcher-icon.py 가 만든 foreground-1024.png(고리 · 체크, 알파) · 오른쪽 = «습관의 힘»(Noto Sans KR Bold, 금색).
# 사용: python scripts/make-feature-graphic.py <foreground-1024.png> <글꼴 NotoSansKR-VF.ttf> <출력 png>
import sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont

if len(sys.argv) != 4:
    sys.exit('사용: python scripts/make-feature-graphic.py <foreground-1024.png> <NotoSansKR-VF.ttf> <출력.png>')
FG, FONT, OUT = sys.argv[1:]
W, H = 1024, 500
BG = (38, 33, 29)          # #26211D — 아이콘 바탕과 같다
RING_PX = 300              # 대표 그림 안 고리 지름(높이 500의 60% · 위아래 100px 여백)
TEXT = '습관의 힘'

fg = Image.open(FG).convert('RGBA')
arr = np.asarray(fg).astype(float)
ys, xs = np.nonzero(arr[..., 3] > 8)
x0, x1, y0, y1 = xs.min(), xs.max() + 1, ys.min(), ys.max() + 1
ring_src = max(x1 - x0, y1 - y0)
piece = arr[y0:y0 + ring_src, x0:x0 + ring_src]
# 알파 곱한 상태로 줄인다. PIL 의 'RGBA' resize 는 안에서 알파를 곱했다 다시 나누므로(곧 결과 RGB 는 곱하지 않은 색),
# 곱한 값을 'RGBA' 로 넘기면 가장자리에서 두 번 처리돼 순색 점 · 어두운 띠가 생긴다(v1 판의 결함). 'RGBa'(곱한 모드)로 줄인다.
small = np.asarray(fg.crop((x0, y0, x0 + ring_src, y0 + ring_src)).convert('RGBa').resize((RING_PX, RING_PX), Image.LANCZOS)).astype(float)
small[..., :3] = np.minimum(small[..., :3], small[..., 3:4])   # 곱한 색은 알파를 넘을 수 없다(LANCZOS 오버슈트 자름)

canvas = np.zeros((H, W, 3), float) + np.array(BG, float)
rx, ry = 120, (H - RING_PX) // 2
a = small[..., 3:4] / 255
region = canvas[ry:ry + RING_PX, rx:rx + RING_PX]
canvas[ry:ry + RING_PX, rx:rx + RING_PX] = small[..., :3] + region * (1 - a)

# 글자 색 = 고리에서 밝은 쪽 금색의 중간값(실측)
lum = piece[..., :3].mean(axis=2)
mask = (piece[..., 3] > 250) & (lum > 150)
gold = tuple(int(v) for v in np.median(piece[..., :3][mask], axis=0))

img = Image.fromarray(np.clip(canvas, 0, 255).astype(np.uint8), 'RGB')
draw = ImageDraw.Draw(img)
font = ImageFont.truetype(FONT, 104)
try:
    font.set_variation_by_name('Bold')
except Exception:
    font.set_variation_by_axes([700])
tb = draw.textbbox((0, 0), TEXT, font=font)
tw, th = tb[2] - tb[0], tb[3] - tb[1]
text_left = rx + RING_PX + 70
draw.text((text_left - tb[0], (H - th) // 2 - tb[1]), TEXT, font=font, fill=gold)
img.save(OUT)

# 검사 3-1: 고리 자리에서 «바탕 ~ 금색» 사이가 아닌 픽셀(순색 노랑 · 빨강 · 청록 · 흰색 점) 수
# 기준 = 원본 고리를 줄이지 않고 바탕에 합성했을 때 나오는 색 범위(고리 대부분이 반투명이라 불투명 픽셀만으로는 좁다)
pa = piece[..., 3:4] / 255
ref = (piece[..., :3] * pa + np.array(BG, float) * (1 - pa))[piece[..., 3] > 8]
lim_rg = (ref[:, 0] - ref[:, 1]).max() + 6      # 빨강 쪽 한계
lim_gb = (ref[:, 1] - ref[:, 2]).max() + 6      # 노랑 쪽 한계
lim_l = ref.max(axis=1).max() + 3               # 흰색 쪽 한계(원본 가장 밝은 값)
out = np.asarray(img).astype(float)[ry:ry + RING_PX, rx:rx + RING_PX]
R, G, B = out[..., 0], out[..., 1], out[..., 2]
bad = (R < G - 6) | (G < B - 6) | (R - G > lim_rg) | (G - B > lim_gb) | (out.max(axis=2) > lim_l)
print(f'검사 3-1 바탕~금색 밖 픽셀 = {int(bad.sum())}')

# 3-2: 4배 최근접 확대 크롭(체크 둘레 · 고리 오른쪽 위 반짝임)
def crop(box, name):
    c = img.crop(box); c.resize((c.width * 4, c.height * 4), Image.NEAREST).save(OUT.replace('.png', f'-{name}.png').replace('feature-1024x500-', 'feature-'))
crop((rx + 70, ry + 95, rx + 230, ry + 210), 'crop-check')
crop((rx + 170, ry + 0, rx + 300, ry + 110), 'crop-ring')
if bad.sum():
    sys.exit(1)
print(f'saved {OUT} · gold={gold} · 고리 {RING_PX}px @({rx},{ry}) · 글자 {tw}×{th} @x={text_left} · 오른쪽 여백 {W - text_left - tw}px')
