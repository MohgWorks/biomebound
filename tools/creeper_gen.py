import math, random, sys, os
from PIL import Image, ImageDraw, ImageFont
OUT=sys.argv[1]
os.makedirs(OUT+'/textures',exist_ok=True)

def hx(c): c=c.lstrip('#'); return tuple(int(c[i:i+2],16) for i in (0,2,4))+(255,)
def h3(x,y,z,s):
    n=(x*73856093)^(y*19349663)^(z*83492791)^(s*2654435761)
    n=(n^(n>>13))*1274126177&0xffffffff
    return ((n^(n>>16))&0xffff)/65535.0
def vnoise(x,y,z,s,sc):
    x/=sc;y/=sc;z/=sc
    xi,yi,zi=math.floor(x),math.floor(y),math.floor(z); fx,fy,fz=x-xi,y-yi,z-zi
    f=lambda t:t*t*(3-2*t); fx,fy,fz=f(fx),f(fy),f(fz)
    v=0
    for dx in (0,1):
        for dy in (0,1):
            for dz in (0,1):
                w=(fx if dx else 1-fx)*(fy if dy else 1-fy)*(fz if dz else 1-fz)
                v+=w*h3(xi+dx,yi+dy,zi+dz,s)
    return v

# ---- model: boxes (name, origin(x,y,z) y-up z-back, size(w,h,d), uv(u,v))
BASE=[('head',(-4,18,-4),(8,8,8),(0,0)),
      ('body',(-4,6,-2),(8,12,4),(16,16)),
      ('leg_bl',(-4,0,2),(4,6,4),(0,16)),('leg_br',(0,0,2),(4,6,4),(0,16)),
      ('leg_fl',(-4,0,-6),(4,6,4),(0,16)),('leg_fr',(0,0,-6),(4,6,4),(0,16))]
FACE={(1,2),(2,2),(5,2),(6,2),(1,3),(2,3),(5,3),(6,3),(3,4),(4,4),
      (2,5),(3,5),(4,5),(5,5),(2,6),(3,6),(4,6),(5,6),(2,7),(5,7)}
EYES={(1,2),(2,2),(5,2),(6,2),(1,3),(2,3),(5,3),(6,3)}

def faces(box):
    """yield (face, u0,v0, fw,fh, texel->3D center, normal)"""
    _,(ox,oy,oz),(w,h,d),(u,v)=box
    yield 'front',u+d,v+d,w,h,lambda i,j:(ox+i+.5,oy+h-j-.5,oz),(0,0,-1)
    yield 'top',u+d,v,w,d,lambda i,j:(ox+i+.5,oy+h,oz+(d-1-j)+.5),(0,1,0)
    yield 'bottom',u+d+w,v,w,d,lambda i,j:(ox+i+.5,oy,oz+(d-1-j)+.5),(0,-1,0)
    yield 'left',u+d+w,v+d,d,h,lambda i,j:(ox+w,oy+h-j-.5,oz+i+.5),(1,0,0)
    yield 'right',u,v+d,d,h,lambda i,j:(ox,oy+h-j-.5,oz+(d-1-i)+.5),(-1,0,0)
    yield 'back',u+2*d+w,v+d,w,h,lambda i,j:(ox+w-i-.5,oy+h-j-.5,oz+d),(0,0,1)

def corners(box,face,i,j):
    _,(ox,oy,oz),(w,h,d),_=box
    if face=='front': x0,y1=ox+i,oy+h-j; return [(x0,y1,oz),(x0+1,y1,oz),(x0+1,y1-1,oz),(x0,y1-1,oz)]
    if face=='top': z1=oz+d-j; return [(ox+i,oy+h,z1),(ox+i+1,oy+h,z1),(ox+i+1,oy+h,z1-1),(ox+i,oy+h,z1-1)]
    if face=='left': y1=oy+h-j; return [(ox+w,y1,oz+i),(ox+w,y1,oz+i+1),(ox+w,y1-1,oz+i+1),(ox+w,y1-1,oz+i)]

def pick(ramp,t):
    t=max(0,min(.999,t)); return ramp[int(t*len(ramp))]
LIGHT={(0,1,0):.12,(0,-1,0):-.18,(0,0,-1):0,(1,0,0):-.04,(-1,0,0):-.04,(0,0,1):-.08}

class V:
    def __init__(s,**k): s.__dict__.update(k)

def mott(p,seed,sc=1.6):
    return .62*vnoise(*p,seed,sc)+.38*h3(int(p[0]*2),int(p[1]*2),int(p[2]*2),seed+7)

def paint(var):
    W,H=64,64
    tex=Image.new('RGBA',(W,H),(0,0,0,0)); emi=Image.new('RGBA',(W,H),(0,0,0,0))
    boxes=BASE+var.extras
    done=set()
    for box in boxes:
        name=box[0]
        if name.startswith('leg') and name!='leg_fl': continue  # legs share UV
        for f,u0,v0,fw,fh,P,n in faces(box):
            for j in range(fh):
                for i in range(fw):
                    if (u0+i,v0+j) in done: continue
                    p=P(i,j); c,e=var.shade(box,f,i,j,p,n)
                    if c: tex.putpixel((u0+i,v0+j),c)
                    if e: emi.putpixel((u0+i,v0+j),e)
                    done.add((u0+i,v0+j))
    return tex,emi,boxes

# ---------- shading helpers
def base_shade(ramp,p,n,seed,sc=1.6,bias=0):
    return pick(ramp,mott(p,seed,sc)+LIGHT[n]+bias)
def face_px(box,f,i,j):
    return box[0]=='head' and f=='front' and (i,j) in FACE
def def_face(cols,glow=None):
    def g(box,f,i,j):
        if not face_px(box,f,i,j): return None
        c=cols[1] if (i,j) in EYES else cols[0]
        if (i,j) in {(2,7),(5,7)}: c=cols[2] if len(cols)>2 else c
        return c
    return g

V_ALL=[]
def variant(**k): v=V(**k); V_ALL.append(v); return v

# extras get UVs in the lower half (y>=32)
def ex(name,o,s,uv): return (name,o,s,uv)

# 1 DAPPLED
G=[hx(c) for c in ('2c4a1e','3d6526','4f7d2c','6b9a36','93b545')]
SUN=[hx('b9cf5a'),hx('d6dc7a')]
LEAF=[hx(c) for c in ('7a8a2a','98a834','b8c242','d4d65a','ece47c')]
def dappled(box,f,i,j,p,n):
    fc=def_face([hx('101a0c'),hx('0a1007'),hx('1a2a10')])(box,f,i,j)
    if fc: return fc,None
    if box[0]=='crown':
        x,y,z=p
        edge=(f in('front','back','left','right')) and h3(int(x*2),int(y*2),int(z*2),5)<.35
        if f=='bottom' and h3(i,j,1,9)<.5: return None,None
        if edge: return None,None
        return base_shade(LEAF,p,n,11,1.2),None
    c=base_shade(G,p,n,1)
    if vnoise(*p,3,2.4)>.66 and n!=(0,-1,0): c=SUN[int(h3(*map(int,p),4)*2)]
    return c,None
variant(id='dappled',name='Dappled Creeper',biomes='Dappled Forest (new in 26.4), Flower Forest, Birch Forest',
  shade=dappled,extras=[ex('crown',(-5,25,-5),(10,3,10),(0,32))])

# 2 SULFUR
SUL=[hx(c) for c in ('5c5320','7f7428','a4972f','c7b83e','e1d35e')]
CRY=[hx(c) for c in ('b8a72a','dccb3c','f1e56a','fff3a6')]
def sulfur(box,f,i,j,p,n):
    fc=def_face([hx('2e2410'),hx('5a3e0c'),hx('2e2410')])(box,f,i,j)
    if fc: return fc,(hx('ffb43a') if (i,j) in EYES else None)
    if box[0].startswith('crystal'):
        c=pick(CRY,.35+LIGHT[n]*2+.3*h3(i,j,ord(f[0]),3)); return c,(c[:3]+(200,))
    c=base_shade(SUL,p,n,21,1.3)
    if vnoise(*p,22,1.1)>.72: c=hx('4a6b2a')  # greenish crust
    return c,None
variant(id='sulfur',name='Sulfur Creeper',biomes='Sulfur Caves (new in 26.x)',shade=sulfur,
  extras=[ex('crystal_a',(-3,26,-1),(2,4,2),(40,32)),ex('crystal_b',(1,26,1),(2,3,2),(48,32)),
          ex('crystal_c',(-1,15,2),(3,4,2),(40,40))])

# 3 GLACIAL
ICE=[hx(c) for c in ('3f6f9a','5c93c0','7fb6dc','a9d4ef','d8eefa')]
SNOW=[hx('e9f3fa'),hx('ffffff'),hx('d3e4f0')]
SHARD=[hx(c) for c in ('6ea8d8','94c6ea','bfe0f6','e6f6ff')]
def glacial(box,f,i,j,p,n):
    fc=def_face([hx('17324f'),hx('0b1a2b'),hx('17324f')])(box,f,i,j)
    if fc: return fc,(hx('7fd8ff') if (i,j) in EYES else None)
    if box[0].startswith('shard'):
        c=pick(SHARD,.3+LIGHT[n]*2+.4*h3(i,j,ord(f[0]),8)); return c,None
    if n==(0,1,0) or (p[1]>24.5 and box[0]=='head' and h3(int(p[0]),int(p[2]),1,2)<.7):
        return SNOW[int(h3(*map(int,p),3)*3)],None
    return base_shade(ICE,p,n,31,1.5),None
variant(id='glacial',name='Glacial Creeper',biomes='Ice Caves (new in 26.4), Frozen Peaks, Ice Spikes, Snowy Slopes',shade=glacial,
  extras=[ex('shard_a',(-3.5,26,-1),(2,4,2),(40,32)),ex('shard_b',(1,26,1),(2,6,2),(48,32)),ex('shard_c',(4,15,-1),(2,4,2),(56,32)),ex('shard_d',(-6,14,-1),(2,3,2),(40,40))])

# 4 DUNE
SAND=[hx(c) for c in ('a8834c','c4a062','dbbb7b','e8d099','f3e3b6')]
SSTN=hx('b48d55')
def dune(box,f,i,j,p,n):
    fc=def_face([hx('4a3218'),hx('2a1a0b'),hx('4a3218')])(box,f,i,j)
    if fc: return fc,None
    if box[0]=='bush':
        if f in('top','bottom') or h3(i,j,ord(f[0]),4)<.25: return None,None
        return pick([hx('6b4a26'),hx('8a6233'),hx('a57a42')],h3(i,j,2,3)),None
    if box[0]=='hood':
        return pick([hx('b48d55'),hx('cfac6f'),hx('e3c88d')],.5+LIGHT[n]*2+.2*h3(i,j,1,5)),None
    c=base_shade(SAND,p,n,41,1.4)
    if int(p[1])%5==0 and f!='top': c=SSTN
    return c,None
variant(id='dune',name='Dune Creeper',biomes='Desert',shade=dune,
  extras=[ex('hood',(-4.5,25,-4.5),(9,2,9),(0,46)),ex('bush',(0,27,0),(1,3,1),(40,46))])

# 5 MESA
BANDS=[hx('a15325'),hx('c2703a'),hx('d8b27a'),hx('8c4f3a'),hx('c78a32'),hx('a15325'),hx('e0c39a'),hx('7a3f2c')]
def mesa(box,f,i,j,p,n):
    fc=def_face([hx('3a1a10'),hx('1e0d08'),hx('3a1a10')])(box,f,i,j)
    if fc: return fc,None
    if box[0].startswith('rock'):
        return pick([hx('6e3a28'),hx('8a4b33'),hx('a86a48'),hx('c58a62')],.4+LIGHT[n]*2+.3*h3(i,j,ord(f[0]),6)),None
    b=BANDS[int(p[1]/2.5)%len(BANDS)] if n[1]==0 else BANDS[int(vnoise(*p,5,2)*8)%8]
    k=.85+.25*mott(p,51)+LIGHT[n]
    c=tuple(max(0,min(255,int(ch*k))) for ch in b[:3])+(255,)
    if h3(*map(int,(p[0]*2,p[1]*2,p[2]*2)),52)>.965: c=hx('f6d33c')  # gold flecks
    return c,None
variant(id='mesa',name='Mesa Creeper',biomes='Badlands, Wooded Badlands, Eroded Badlands',shade=mesa,
  extras=[ex('rock_l',(4,14,-2),(2,3,3),(40,32)),ex('rock_r',(-6,12,-1),(2,2,2),(52,32))])

# 6 MIRE
MIRE=[hx(c) for c in ('2a2f17','3b4220','4f5a28','667334','7f8c40')]
MUD=[hx('3a2a1e'),hx('4c3828'),hx('5e4633')]
MOSS=[hx(c) for c in ('3d5a1e','557a26','6e9631','8bb03d')]
def mire(box,f,i,j,p,n):
    fc=def_face([hx('12140a'),hx('2b2a10'),hx('12140a')])(box,f,i,j)
    if fc: return fc,(hx('c9d65a') if (i,j) in EYES else None)
    if box[0]=='drape':
        if f=='bottom': return None,None
        return base_shade(MOSS,p,n,61,1.1),None
    if box[0].startswith('strand'):
        return pick(MOSS,.3+.4*h3(i,j,ord(f[0]),1)),None
    if p[1]<4.5-1.5*vnoise(*p,62,1.5): return pick(MUD,mott(p,63)),None
    return base_shade(MIRE,p,n,64,1.4),None
variant(id='mire',name='Mire Creeper',biomes='Swamp, Mangrove Swamp',shade=mire,
  extras=[ex('drape',(-4.5,25.5,-4.5),(9,1,9),(0,32)),ex('strand_a',(-4.5,21,-4.5),(1,4,1),(40,32)),
          ex('strand_b',(3.5,22,-4.5),(1,3,1),(44,32)),ex('strand_c',(-1,22.5,-4.5),(1,3,1),(48,32))])

# 7 BLOOM
BL=[hx(c) for c in ('2d5a2a','3f7a35','58993f','76b54b','9ccd5e')]
AZ=[hx('3f6e2a'),hx('5a8f35'),hx('d36fb4'),hx('e99ad0'),hx('f5c5e6')]
def bloom(box,f,i,j,p,n):
    fc=def_face([hx('102010'),hx('061006'),hx('102010')])(box,f,i,j)
    if fc: return fc,None
    if box[0]=='azalea':
        r=h3(i,j,ord(f[0]),71); 
        c=AZ[2+int(r*3)] if r>.62 else AZ[int(r*2.9)%2]
        return c,None
    if box[0].startswith('berry'):
        c=hx('ffb347') if (i+j)%2==0 else hx('ff8c1a'); return c,c
    c=base_shade(BL,p,n,72,1.3)
    if n==(0,1,0) and h3(*map(int,p),73)>.8: c=hx('e99ad0')
    return c,None
variant(id='bloom',name='Bloom Creeper',biomes='Lush Caves',shade=bloom,
  extras=[ex('azalea',(-2,26,-2),(5,3,5),(0,32)),ex('berry_a',(-4.5,20,-4.6),(1,2,1),(40,32)),ex('berry_b',(4,21,0),(1,2,1),(44,32))])

# 8 PALE
PL=[hx(c) for c in ('5d5a57','7a7672','9a9590','b9b4ad','d6d1c9')]
PMOSS=[hx('6b6f66'),hx('878b80'),hx('a3a69a')]
def pale(box,f,i,j,p,n):
    if face_px(box,f,i,j):
        if (i,j) in EYES: return hx('f08a24'),hx('ff9a2e')
        return hx('2a2724'),None
    if box[0].startswith('moss'):
        return pick(PMOSS,.2+.6*h3(i,j,ord(f[0]),81)),None
    c=base_shade(PL,p,n,82,1.2)
    if n[1]==0 and int(p[0]+p[2]+8)%3==0 and vnoise(*p,83,1.5)>.55: c=hx('4a4744')  # bark grain
    return c,None
variant(id='pale',name='Pale Creeper',biomes='Pale Garden',shade=pale,
  extras=[ex('moss_a',(-4.5,19,-4.5),(1,6,1),(40,32)),ex('moss_b',(2.5,20,-4.5),(1,5,1),(44,32)),ex('moss_c',(3.5,8,-2.5),(1,8,1),(48,32))])

# 9 TIDE
TD=[hx(c) for c in ('1f4c4a','2b6662','3b8379','56a08f','7fbda6')]
BARN=[hx('c9c2a7'),hx('e2dcc4'),hx('8e8670')]
def tide(box,f,i,j,p,n):
    fc=def_face([hx('0a1f1e'),hx('06110f'),hx('0a1f1e')])(box,f,i,j)
    if fc: return fc,None
    if box[0].startswith('coral'):
        return pick([hx('b8365a'),hx('d9506f'),hx('ef7a8f')],.3+LIGHT[n]*2+.3*h3(i,j,ord(f[0]),91)),None
    if box[0]=='kelp': return pick([hx('3f6b1f'),hx('58872a'),hx('6fa034')],h3(i,j,2,92)),None
    c=base_shade(TD,p,n,93,1.3)
    b=vnoise(*p,94,1.3)
    if b>.72: c=BARN[2] if b>.8 and h3(*map(int,p),95)>.5 else BARN[int(h3(*map(int,p),96)*2)]
    return c,None
variant(id='tide',name='Tide Creeper',biomes='Beach, Stony Shore, Warm/Lukewarm Ocean shores',shade=tide,
  extras=[ex('coral_a',(1,26,-1),(1,4,1),(40,32)),ex('coral_b',(2,28,-1),(2,1,1),(44,32)),ex('coral_c',(-1,27,-1),(1,2,1),(40,38)),
          ex('kelp',(-4.6,7,-2.6),(1,9,1),(52,32))])

# 10 BLOSSOM
BS=[hx(c) for c in ('3d6b39','4f8545','67a052','86b768','a9cc86')]
PET=[hx(c) for c in ('c76a99','e08bb7','f2abcc','fbcfe3')]
def blossom(box,f,i,j,p,n):
    fc=def_face([hx('3a1630'),hx('22091b'),hx('3a1630')])(box,f,i,j)
    if fc: return fc,None
    if box[0]=='canopy':
        if f=='bottom' and h3(i,j,1,101)<.6: return None,None
        if f!='top' and f!='bottom' and h3(i,j,ord(f[0]),102)<.3: return None,None
        return base_shade(PET,p,n,103,1.1),None
    c=base_shade(BS,p,n,104,1.4)
    if h3(*map(int,(p[0]*2,p[1]*2,p[2]*2)),105)>.9: c=PET[2]
    return c,None
variant(id='blossom',name='Blossom Creeper',biomes='Cherry Grove',shade=blossom,
  extras=[ex('canopy',(-5,25,-5),(10,3,10),(0,32))])

# 11 VINE
VN=[hx(c) for c in ('1d3d1a','285222','34692a','468536','5fa142')]
VINE=[hx('2d5c1b'),hx('3f7b24'),hx('5a9c30')]
def vine(box,f,i,j,p,n):
    fc=def_face([hx('0a1608'),hx('d4c23a'),hx('0a1608')])(box,f,i,j)
    if fc: return fc,(hx('e8d94a') if (i,j) in EYES else None)
    if box[0].startswith('leaf'):
        if f=='bottom': return None,None
        return base_shade([hx('2f6a20'),hx('3f8a2a'),hx('57a838'),hx('7cc449')],p,n,111,1.0),None
    c=base_shade(VN,p,n,112,1.4)
    # vine strands drawn as winding vertical lines
    if n[1]==0:
        k=p[0]+p[2]; w=math.sin(p[1]*.9+k)*1.2
        if abs(((k+w)%5)-2.5)<.6: c=VINE[int(h3(*map(int,p),113)*3)]
    return c,None
variant(id='vine',name='Vine Creeper',biomes='Jungle, Bamboo Jungle, Sparse Jungle',shade=vine,
  extras=[ex('leaf_l',(-6,16,-2),(3,1,4),(40,32)),ex('leaf_r',(3,17,-2),(3,1,4),(40,38))])

# 12 EMBER
BAS=[hx(c) for c in ('1e1c22','2b2930','3a3740','4b4752','5e5965')]
MAG=[hx('a3290f'),hx('e2531a'),hx('ff8a2b'),hx('ffc25a')]
def ember(box,f,i,j,p,n):
    if face_px(box,f,i,j):
        return (MAG[3],MAG[3]) if (i,j) in EYES else (hx('120f14'),None)
    if box[0].startswith('pillar'):
        return pick([hx('3a3740'),hx('4f4b57'),hx('68636f'),hx('86808c')],.3+LIGHT[n]*2+.3*h3(i,j,ord(f[0]),121)),None
    c=base_shade(BAS,p,n,122,1.4)
    cr=abs(vnoise(*p,123,2.2)-.5)
    if cr<.03 and not (box[0]=='head' and f=='front'): k=MAG[1+int(h3(*map(int,p),124)*2)]; return k,k
    return c,None
variant(id='ember',name='Ember Creeper',biomes='Basalt Deltas, Nether Wastes (adds creepers to the Nether)',shade=ember,
  extras=[ex('pillar_l',(-5,18,-1),(2,4,2),(40,32)),ex('pillar_r',(3,18,0),(2,3,2),(48,32))])

# ---------- render
S=9
def proj(p,cx,cy):
    x,y,z=p; return (cx+(x*.866+z*.866)*S, cy+(x*.5-z*.5-y)*S)
def render(tex,emi,boxes,size=(300,330)):
    im=Image.new('RGBA',size,(0,0,0,0)); dr=ImageDraw.Draw(im)
    cx,cy=size[0]*.47,size[1]*.9
    # shadow
    dr.ellipse([cx-95,cy-28,cx+95,cy+22],fill=(0,0,0,55))
    quads=[]
    for box in boxes:
        for f,u0,v0,fw,fh,P,n in faces(box):
            if f not in ('front','top','left'): continue
            for j in range(fh):
                for i in range(fw):
                    c=tex.getpixel((u0+i,v0+j))
                    if c[3]==0: continue
                    q=corners(box,f,i,j); m=[sum(a[t] for a in q)/4 for t in range(3)]
                    quads.append((m[0]+m[1]-m[2],f,c,q))
    quads.sort(key=lambda t:t[0])
    for _,f,c,q in quads:
        shade={'front':1.0,'top':1.08,'left':.78}[f]
        col=tuple(min(255,int(ch*shade)) for ch in c[:3])+(255 if c[3]>250 else c[3],)
        dr.polygon([proj(p,cx,cy) for p in q],fill=col)
    return im

font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',20) if os.path.exists('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf') else ImageFont.load_default()
small=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',13) if os.path.exists('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf') else ImageFont.load_default()
cols=4; cw,ch=330,400
sheet=Image.new('RGBA',(cols*cw,3*ch+70),(28,32,44,255)); sd=ImageDraw.Draw(sheet)
sd.text((20,20),'Biomebound Creepers: 12 biome variants (preview, not final)',font=font,fill=(235,235,240))
for k,v in enumerate(V_ALL):
    tex,emi,boxes=paint(v)
    tex.save(f'{OUT}/textures/{v.id}_creeper.png')
    if emi.getbbox(): emi.save(f'{OUT}/textures/{v.id}_creeper_glow.png')
    r=render(tex,emi,boxes)
    r.save(f'{OUT}/textures/{v.id}_preview.png')
    x=(k%cols)*cw; y=70+(k//cols)*ch
    sd.rounded_rectangle([x+8,y+4,x+cw-8,y+ch-8],12,fill=(40,46,62,255))
    sheet.alpha_composite(r,(x+15,y+10))
    sd.text((x+22,y+ch-62),v.name,font=font,fill=(255,255,255))
    b=v.biomes if len(v.biomes)<44 else v.biomes[:42]+'…'
    sd.text((x+22,y+ch-36),b,font=small,fill=(180,190,205))
sheet.convert('RGB').save(f'{OUT}/biomebound_creepers_preview.png')
# texture sheet
ts=Image.new('RGBA',(cols*270,3*270),(28,32,44,255))
for k,v in enumerate(V_ALL):
    t=Image.open(f'{OUT}/textures/{v.id}_creeper.png').resize((256,256),Image.NEAREST)
    ts.alpha_composite(t,((k%cols)*270+7,(k//cols)*270+7))
ts.convert('RGB').save(f'{OUT}/texture_sheet.png')
print('ok',len(V_ALL))

import json
json.dump([dict(id=v.id,name=v.name,extras=[dict(name=e[0],o=e[1],s=e[2],uv=e[3]) for e in v.extras]) for v in V_ALL],open(OUT+'/variants.json','w'),indent=1)
# spawn eggs 16x16
def egg(v):
    tex=Image.open(f'{OUT}/textures/{v.id}_creeper.png').convert('RGBA')
    # sample palette from front of body
    cols=sorted({tex.getpixel((x,y))[:3] for x in range(20,28) for y in range(20,32)},key=sum)
    base=cols[len(cols)//2]; dark=cols[max(0,len(cols)//6)]; light=cols[-max(1,len(cols)//6)]
    acc=sorted({tex.getpixel((x,y))[:3] for x in range(8,16) for y in range(0,8)},key=sum)[-1]
    im=Image.new('RGBA',(16,16),(0,0,0,0))
    for y in range(16):
        for x in range(16):
            dx=(x-7.5)/5.0; dy=(y-8.5)/6.9
            if dy<0: dy*=1.12
            if dx*dx+dy*dy<=1:
                im.putpixel((x,y),base+(255,))
    # outline
    out=im.copy()
    ol=tuple(max(0,int(c*.55)) for c in dark)+(255,)
    for y in range(16):
        for x in range(16):
            if im.getpixel((x,y))[3]==0: continue
            edge=any(not(0<=x+a<16 and 0<=y+b<16) or im.getpixel((x+a,y+b))[3]==0 for a,b in((1,0),(-1,0),(0,1),(0,-1)))
            if edge: out.putpixel((x,y),ol)
            elif x+y>17 and any(x+a>15 or y+b>15 or im.getpixel((x+a,y+b))[3]==0 for a,b in((2,0),(0,2),(1,1))): out.putpixel((x,y),dark+(255,))
    # spots + highlight
    for (x,y) in [(9,4),(10,5),(5,8),(6,8),(9,10),(10,10),(10,11),(6,12),(7,12)]:
        if out.getpixel((x,y))[3] and out.getpixel((x,y))[:3]!=ol[:3]: out.putpixel((x,y),acc+(255,))
    for (x,y) in [(5,4),(5,5),(4,6)]:
        out.putpixel((x,y),light+(255,))
    return out
os.makedirs(OUT+'/eggs',exist_ok=True)
es=Image.new('RGBA',(12*18,18),(28,32,44,255))
for k,v in enumerate(V_ALL):
    e=egg(v); e.save(f'{OUT}/eggs/{v.id}_creeper_spawn_egg.png'); es.alpha_composite(e,(k*18+1,1))
es.resize((es.width*6,es.height*6),Image.NEAREST).save(OUT+'/eggs_preview.png')
