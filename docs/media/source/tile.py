from PIL import Image,ImageDraw
from itertools import groupby

palette={
    'k':'#09090B','d':'#251834','v':'#534071','s':'#80649F','m':'#A38AC7',
    'l':'#C9B6EA','a':'#E9DFFF','w':'#FFFAFF','b':'#34244E',
    'o':'#B56825','g':'#E6992D','y':'#F6C84F','h':'#FFE995','i':'#FFF8CB'
}

def cut(draw,xy,steps,color):
    x,y,u,v=xy
    for z in range(len(steps)+1):
        inset=steps[z] if z<len(steps) else 0
        draw.rectangle((x+inset,y+z,u-inset,v-z),color)

def tile(n):
    im=Image.new('RGBA',(n,n))
    draw=ImageDraw.Draw(im)
    if n==32:
        cut(draw,(0,0,31,31),(4,2,2,1),'#211633')
        cut(draw,(1,1,30,30),(3,1,1),'#624884')
        cut(draw,(2,2,29,29),(2,2),'#211633')
        cut(draw,(2,3,29,28),(2,),'#301F49')
        draw.rectangle((4,1,27,1),'#9275B1')
        draw.rectangle((2,2,3,3),'#8867AA')
        draw.rectangle((28,2,29,3),'#8867AA')
        draw.rectangle((4,30,27,30),'#51386E')
        draw.rectangle((2,28,3,29),'#624884')
        draw.rectangle((28,28,29,29),'#624884')
    elif n==16:
        cut(draw,(0,0,15,15),(2,1),'#624884')
        cut(draw,(1,1,14,14),(1,),'#301F49')
        draw.rectangle((2,14,13,14),'#211633')
        draw.point((1,1),'#967ABB')
    else:
        raise ValueError(n)
    return im

class Sprite:
    def __init__(self,n=32):
        self.n=n
        self.im=Image.new('RGBA',(n,n))
        self.draw=ImageDraw.Draw(self.im)
    def rect(self,c,x,y,u=None,v=None):
        self.draw.rectangle((x,y,x if u is None else u,y if v is None else v),palette[c])
    def stamp(self,x,y,grid):
        for j,row in enumerate(grid.strip().split()):
            for i,c in enumerate(row):
                if c!='.':
                    self.rect(c,x+i,y+j)
    def plate(self):
        im=tile(self.n)
        a=self.im.getchannel('A')
        if self.n==32:
            im.paste('#1A102B',(0,2,32,34),a)
        for x,y in [(0,1),(1,0),(-1,0),(0,-1)]:
            im.paste(palette['k'],(x,y,x+self.n,y+self.n),a)
        im.alpha_composite(self.im)
        return im

def vector(im):
    n=im.width
    rows=[f'<svg xmlns="http://www.w3.org/2000/svg" width="{n}" height="{n}" viewBox="0 0 {n} {n}" shape-rendering="crispEdges">']
    paths={}
    for y in range(n):
        x=0
        for color,group in groupby(im.getpixel((x,y)) for x in range(n)):
            run=len(list(group))
            if color[3]:
                key='#%02X%02X%02X'%color[:3]
                paths.setdefault(key,[]).append(f'M{x} {y}h{run}v1h-{run}z')
            x+=run
    for k,path in paths.items():
        rows.append(f'<path fill="{k}" d="{"".join(path)}"/>')
    return '\n'.join(rows+['</svg>',''])
