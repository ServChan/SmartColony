from pathlib import Path
from tempfile import TemporaryDirectory
from PIL import Image,ImageDraw,ImageFont
import argparse,json,subprocess

ROOT=Path(__file__).resolve().parents[3]
MEDIA=ROOT/'docs/media'
CLI=Path(r'C:\Program Files\PhotoCraft\photocraft-cli.exe')
W,H=1440,704
PLATES=('01-found-colony','02-warehouse-to-build')
FONTS=Path('C:/Windows/Fonts')
def run(args):
    r=subprocess.run([str(CLI),*map(str,args)],capture_output=True)
    if r.returncode: raise RuntimeError(r.stderr.decode('utf-8','replace'))
def layer():
    image=Image.new('RGBA',(W,H))
    return image,ImageDraw.Draw(image)
def tx(d,x,y,s,size,paint='#F2EFE9',kind='regular'):
    faces={'regular':'segoeui.ttf','bold':'segoeuib.ttf','mono':'consola.ttf'}
    d.text((x,y),s,font=ImageFont.truetype(str(FONTS/faces[kind]),size),fill=paint)
def trace(d,points,color,width=2):
    d.line(points,fill=color,width=width)
def villager(d,x,y):
    d.polygon([(x-32,y-55),(x-21,y-71),(x+20,y-71),(x+34,y-57),(x+30,y-15),(x-29,y-15)],fill='#A8A1AE')
    d.polygon([(x-25,y-54),(x+31,y-54),(x+27,y-19),(x-22,y-19)],fill='#D2C9CF')
    d.rectangle((x-14,y-50,x-6,y-44),fill='#48434F')
    d.rectangle((x+8,y-50,x+16,y-44),fill='#48434F')
    d.rectangle((x-2,y-43,x+9,y-30),fill='#A39BA1')
    d.rectangle((x-26,y-17,x+29,y+68),fill='#5C5564')
    d.polygon([(x-25,y-1),(x-12,y-8),(x+27,y+13),(x+17,y+28),(x-21,y+12)],fill='#837888')
    d.rectangle((x-24,y+68,x-6,y+80),fill='#34323D')
    d.rectangle((x+8,y+68,x+26,y+80),fill='#34323D')
def crate(d,x,y,n,lit=False):
    base=['#625B6B','#3D3945','#292731'] if not lit else ['#887863','#51463C','#2E292A']
    d.polygon([(x,y),(x+n,y-n//3),(x+2*n,y),(x+n,y+n//3)],fill=base[0])
    d.polygon([(x,y),(x+n,y+n//3),(x+n,y+n),(x,y+n*2//3)],fill=base[1])
    d.polygon([(x+n,y+n//3),(x+2*n,y),(x+2*n,y+n*2//3),(x+n,y+n)],fill=base[2])
    for i in (1,2):
        u=y+n*i//4
        trace(d,[(x,u),(x+n,u+n//3),(x+2*n,u)],'#A398A4')
    trace(d,[(x,y),(x+n,y+n//3),(x+2*n,y)],'#B1A5AD')
def house(d,x,y):
    d.rectangle((x,y,x+135,y+96),fill='#BFB7BE')
    d.polygon([(x+135,y),(x+175,y-22),(x+175,y+75),(x+135,y+96)],fill='#766F7C')
    d.polygon([(x-11,y),(x+64,y-72),(x+149,y),(x+177,y-26),(x+113,y-94),(x+64,y-72)],fill='#8D8093')
    d.polygon([(x-11,y),(x+64,y-72),(x+149,y)],fill='#D2C7CD')
    trace(d,[(x-11,y),(x+64,y-72),(x+149,y)],'#F2EAE6',4)
    d.rectangle((x+52,y+29,x+80,y+96),fill='#3A3543')
    d.rectangle((x+60,y+38,x+73,y+95),fill='#F6C84F')
    d.rectangle((x+97,y+22,x+117,y+45),fill='#5C5663')
def make(i):
    bg,a=layer(); art,d=layer(); type_,t=layer()
    a.rectangle((0,0,W,H),fill='#111114')
    a.rectangle((0,0,7,H-1),fill='#F2EFE9')
    trace(a,[(53,99),(1387,99)],'#52525E');trace(a,[(53,627),(1387,627)],'#52525E')
    tx(t,53,36,'LTS  /  SMART COLONY',26,kind='bold')
    tx(t,1130,38,f'SETTLEMENT  /  0{i}',23,kind='mono')
    tx(t,53,650,'MINECRAFT  /  26.3                                        FABRIC  /  SINGLEPLAYER',20,'#BBB8C0','mono')
    tx(t,1275,650,f'0{i} / 02',20,'#BBB8C0','mono')
    if i==1:
        tx(t,53,143,'01  /  ОСНОВАНИЕ',24,'#BFBBC2','mono')
        tx(t,44,222,'Трое',90,kind='bold')
        tx(t,44,314,'у колокола',69,kind='bold')
        tx(t,53,466,'Деревня может стать колонией,',31)
        tx(t,53,517,'если рядом трое взрослых.',30,'#BCB9C2')
        d.polygon([(643,452),(1005,321),(1335,447),(1021,579)],fill='#22212A')
        trace(d,[(643,452),(1005,321),(1335,447),(1021,579),(643,452)],'#615D67')
        d.rectangle((937,239,948,404),fill='#77707C')
        d.rectangle((1091,239,1102,404),fill='#4D4954')
        d.rectangle((921,232,1118,247),fill='#A49AA5')
        d.polygon([(1002,251),(1037,251),(1052,266),(1052,292),(1065,311),(976,311),(988,292),(988,267)],fill='#F6C84F')
        d.polygon([(1003,253),(1022,253),(1022,303),(984,307),(993,288),(993,270)],fill='#FFE995')
        d.rectangle((985,311,1058,318),fill='#BC742F')
        d.ellipse((1012,315,1027,330),fill='#F2B24E')
        for x,y in ((789,407),(1027,468),(1248,406)): villager(d,x,y)
        for n,x in enumerate((760,998,1219),1): tx(t,x,557,f'0{n}',24,'#D1CBD3','mono')
        tx(t,1154,186,'КОЛОКОЛ',21,'#E8B356','mono')
        trace(d,[(1144,204),(1033,204),(1033,232)],'#E8B356')
    else:
        tx(t,53,143,'02  /  ОБЩИЙ СКЛАД',24,'#BFBBC2','mono')
        tx(t,44,214,'От бочки',79,kind='bold')
        tx(t,44,307,'до дома',76,kind='bold')
        tx(t,53,459,'Строители берут материалы',32)
        tx(t,53,510,'из запасов колонии.',30,'#BCB9C2')
        for j,(label,offset) in enumerate((('ДРЕВЕСИНА',0),('НЕДРА',102),('АМБАР',204),('ЖИВОТНЫЕ',306),('АРСЕНАЛ',408))):
            x=637+offset
            yy=444-j*42
            for k in (2,1,0): crate(d,x,yy-k*41,38,j==0)
            tx(t,x,yy+72,label,17,'#C0BAC4','mono')
        house(d,1190,218)
        trace(d,[(712,485),(746,516),(1034,562),(1235,552),(1280,467),(1280,336)],'#E8B356',4)
        trace(d,[(1268,351),(1280,336),(1292,351)],'#E8B356',4)
        tx(t,875,570,'МАТЕРИАЛЫ  →  СТРОЙКА',20,'#E8B356','mono')
    return [('Grid and stock',bg),('Colony scenes and annotation',art),('Editorial typography',type_)]
def compile_plate(i,slug):
    png=MEDIA/(slug+'.png'); project=MEDIA/'source'/(slug+'.pcraft')
    with TemporaryDirectory() as folder:
        args=['run','--new',json.dumps(dict(width=W,height=H,mode='rgb',depth=8,background='transparent',name=slug,resolution=72,profile='srgb'))]
        for number,(label,image) in enumerate(make(i)):
            f=Path(folder)/f'{number}.png';image.save(f)
            args.extend(['--cmd','file.placeEmbedded','--params',json.dumps(dict(path=str(f),fit=False,smartObject=False,center=[W//2,H//2])),'--cmd','layer.renameLayer','--params',json.dumps(dict(name=label))])
        run(args+['--no-gpu','--out',project])
    run(['run',project,'--no-gpu','--metadata','scrub','--out',png])
def verify(slug):
    with TemporaryDirectory() as folder:
        old=MEDIA/(slug+'.png'); new=Path(folder)/(slug+'.png')
        run(['run',MEDIA/'source'/(slug+'.pcraft'),'--no-gpu','--metadata','scrub','--out',new])
        if new.read_bytes()!=old.read_bytes(): raise ValueError('Export changed: '+slug)
        print(slug,'identical')
if __name__=='__main__':
    c=argparse.ArgumentParser()
    c.add_argument('mode',choices=['regenerate','verify'])
    mode=c.parse_args().mode
    for j,s in enumerate(PLATES,1):
        if mode=='regenerate': compile_plate(j,s)
        else: verify(s)
