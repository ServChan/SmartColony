from pathlib import Path
from PIL import Image, ImageDraw, ImageFont, ImageOps
from tile import Sprite

ROOT=Path(__file__).resolve().parents[3]
MEDIA=ROOT/'docs/media'
ASSET=ROOT/'src/main/resources/assets/smartcolony/icon.png'

def village32():
    shape=Sprite(32)
    d=shape.draw
    d.polygon([(5,24),(9,22),(22,23),(26,24),(25,26),(5,26)],fill='#80649F')
    d.line([(5,24),(13,24),(16,23),(22,23),(26,24)],fill='#A38AC7')
    d.rectangle((16,13,25,23),fill='#80649F')
    d.polygon([(16,13),(20,9),(26,14),(26,15),(16,15)],fill='#C9B6EA')
    d.line([(17,12),(20,9),(25,13)],fill='#E9DFFF',width=2)
    d.rectangle((18,16,24,22),fill='#A38AC7')
    d.rectangle((20,17,22,19),fill='#534071')
    d.line([(23,19),(23,21)],fill='#C9B6EA')
    d.rectangle((6,12,17,24),fill='#C9B6EA')
    d.rectangle((14,14,17,24),fill='#A38AC7')
    d.polygon([(5,13),(11,6),(17,12),(17,14),(5,14)],fill='#E9DFFF')
    d.line([(6,12),(11,7),(16,12)],fill='#FFFAFF',width=2)
    d.line([(6,14),(16,14)],fill='#534071')
    d.rectangle((9,17,13,24),fill='#34244E')
    d.rectangle((10,18,12,23),fill='#F6C84F')
    d.line([(10,18),(12,18)],fill='#FFE995')
    d.line([(10,23),(12,23)],fill='#E6992D')
    d.rectangle((6,17,7,19),fill='#80649F')
    return shape.plate()

def village16():
    shape=Sprite(16)
    shape.stamp(2,2,"""
    ...........
    ...ww......
    ..wwaw..a..
    .waaawwama.
    wwlllllslma
    .kdkkmlslm.
    .llyglsvsm.
    .alyhlssms.
    .llyylsmmm.
    .ssssssssv.
    bbbbbbbbbbb
    """)
    return shape.plate()

def proof(large,small):
    out=Image.new('RGB',(744,293),'#111114')
    d=ImageDraw.Draw(out)
    face=lambda n: ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf',n)
    d.text((19,15),'SMART COLONY / SMALL VILLAGE',font=face(22),fill='white')
    d.text((20,50),'Optical 16 and JAR downscale at 100%; 32 shown with 3× detail.',font=face(14),fill='#B0B0BC')
    for n,(bg,no_color) in enumerate([('#19181f',False),('#fcf9f5',False),('#19181f',True),('#fcf9f5',True)]):
        x=19+179*n
        d.rectangle((x,81,x+165,278),fill=bg,outline='#624884')
        ink='#F4F4F6' if n%2==0 else '#201a2a'
        d.text((x+8,91),('Dark' if n%2==0 else 'Light')+(' / gray' if no_color else ' / color'),fill=ink,font=face(13))
        def draw(mark,size):
            im=Image.alpha_composite(Image.new('RGBA',(size,size),bg),mark.resize((size,size),Image.Resampling.LANCZOS)).convert('RGB')
            return ImageOps.grayscale(im).convert('RGB') if no_color else im
        for source,size,label,dx in [(small,16,'16 native',9),(large,16,'16 JAR',64),(large,32,'32 JAR',117)]:
            out.paste(draw(source,size),(x+dx,119))
            d.text((x+dx,155),label,fill=ink,font=face(11))
        out.paste(draw(large,32).resize((96,96),Image.Resampling.NEAREST),(x+34,174))
    return out

if __name__=='__main__':
    b=village32().resize((128,128),Image.Resampling.NEAREST)
    sm=village16()
    sm.save(MEDIA/'smart-colony-16.png',optimize=True)
    b.save(ASSET,optimize=True)
    proof(b,sm).save(MEDIA/'05-icon-proof.png',optimize=True)
