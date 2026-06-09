#!/usr/bin/env python3
"""批量生成电影封面占位图"""
import subprocess, json, os
from PIL import Image, ImageDraw, ImageFont

# 从数据库读取所有电影
result = subprocess.run(
    ['mysql', '-u', 'root', '-pkali', 'movieus', '-N', '-e',
     'SELECT id, title, release_year, avg_rating FROM movie ORDER BY id'],
    capture_output=True, text=True
)

movies = []
for line in result.stdout.strip().split('\n'):
    if not line.strip():
        continue
    parts = line.split('\t')
    movies.append({
        'id': int(parts[0]),
        'title': parts[1],
        'year': parts[2] if parts[2] != 'NULL' else '',
        'rating': parts[3] if parts[3] != 'NULL' else '',
    })

OUT_DIR = '/home/entonces/movieus/src/main/resources/static/uploads/posters'
os.makedirs(OUT_DIR, exist_ok=True)

W, H = 400, 560  # 海报比例

# 配色方案（基于分类色调）
colors = [
    ('#1a1a2e', '#e94560'),  # 深蓝+红
    ('#16213e', '#0f3460'),  # 深蓝+海军蓝
    ('#0f0f1a', '#533483'),  # 黑+紫
    ('#1b1b2f', '#2d6a4f'),  # 深黑+绿
    ('#2d132c', '#c73e3e'),  # 深紫+红
]

# 尝试加载中文字体
FONT_PATHS = [
    '/usr/share/fonts/truetype/noto/NotoSansCJK-Regular.ttc',
    '/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc',
    '/usr/share/fonts/noto-cjk/NotoSansCJK-Regular.ttc',
    '/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc',
    '/usr/share/fonts/truetype/droid/DroidSansFallbackFull.ttf',
]

font_title = None
font_small = None
for fp in FONT_PATHS:
    if os.path.exists(fp):
        try:
            font_title = ImageFont.truetype(fp, 28)
            font_small = ImageFont.truetype(fp, 18)
            break
        except Exception:
            continue

if font_title is None:
    font_title = ImageFont.load_default()
    font_small = ImageFont.load_default()
    print("⚠️ No CJK font found, using default")

for i, m in enumerate(movies):
    bg_color, accent = colors[i % len(colors)]
    
    img = Image.new('RGB', (W, H), bg_color)
    draw = ImageDraw.Draw(img)
    
    # 装饰条纹
    for y in range(0, H, 40):
        alpha = 0.03 if y % 80 == 0 else 0.01
        overlay = Image.new('RGBA', (W, 2), (255, 255, 255, int(alpha * 255)))
        img.paste(overlay, (0, y), overlay)
    
    # 左侧装饰条
    bar = Image.new('RGBA', (6, H), accent)
    img.paste(bar, (0, 0), bar)
    
    # 底部装饰块
    footer = Image.new('RGBA', (W, 80), accent + '40')  # 带透明度的 accent
    img.paste(footer, (0, H - 80), footer)
    
    # 标题（自动换行）
    title = m['title']
    max_width = W - 60
    lines = []
    current = ''
    for ch in title:
        test = current + ch
        bbox = draw.textbbox((0, 0), test, font=font_title)
        if bbox[2] - bbox[0] > max_width and current:
            lines.append(current)
            current = ch
        else:
            current = test
    if current:
        lines.append(current)
    
    y_start = 160
    for line in lines:
        bbox = draw.textbbox((0, 0), line, font=font_title)
        tw = bbox[2] - bbox[0]
        x = (W - tw) // 2
        draw.text((x, y_start), line, fill='#e0e0e0', font=font_title)
        y_start += 36
    
    # 年份
    if m['year']:
        year_text = m['year']
        bbox = draw.textbbox((0, 0), year_text, font=font_small)
        tw = bbox[2] - bbox[0]
        draw.text(((W - tw) // 2, y_start + 20), year_text, fill='#a0a0b8', font=font_small)
    
    # 评分
    if m['rating']:
        rating_text = f"⭐ {m['rating']}"
        bbox = draw.textbbox((0, 0), rating_text, font=font_small)
        tw = bbox[2] - bbox[0]
        draw.text(((W - tw) // 2, H - 55), rating_text, fill='#ffd700', font=font_small)
    
    # 底部品牌
    brand_text = 'MOVIEUS'
    bbox = draw.textbbox((0, 0), brand_text, font=font_small)
    tw = bbox[2] - bbox[0]
    draw.text(((W - tw) // 2, H - 30), brand_text, fill='#666680', font=font_small)
    
    path = os.path.join(OUT_DIR, f'{m["id"]}.jpg')
    img.save(path, quality=85)
    print(f'  [{m["id"]:2d}] {title}')

print(f'\n✅ Done! {len(movies)} covers in {OUT_DIR}')
