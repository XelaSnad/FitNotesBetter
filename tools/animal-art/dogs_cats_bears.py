"""Dogs, cats and bears, plus the shared body and pattern helpers."""
from first_set import *
import re,random,math
def sym(start,*segs):
    pts=[tuple(map(float,start.split()))]
    for s in segs:
        n=list(map(float,s.split())); pts+=[(n[i],n[i+1]) for i in range(0,6,2)]
    f=lambda p:f'{p[0]:g} {p[1]:g}'
    d='M'+f(pts[0])
    for i in range(1,len(pts),3): d+=' C'+' '.join(f(p) for p in pts[i:i+3])
    r=[(240-x,y) for x,y in reversed(pts)][1:]
    for i in range(0,len(r),3): d+=' C'+' '.join(f(p) for p in r[i:i+3])
    return d+'Z'
def G(dx,dy,s,inner,px=120,py=70,rot=0): return f'<g transform="translate({dx} {dy}) translate({px} {py}) rotate({rot}) scale({s}) translate({-px} {-py})">{inner}</g>'
def scatter(seed,x0,x1,y0,y1,step,fn):
    r=random.Random(seed);s='';row=0;y=y0
    while y<=y1:
        x=x0+(step/2 if row%2 else 0)
        while x<=x1: s+=fn(x+r.uniform(-1,1)*step*.17,y+r.uniform(-1,1)*step*.13,r); x+=step
        y+=step*.8; row+=1
    return s
def dot(c,a=4,b=3): return lambda x,y,r:E(round(x,1),round(y,1),round(a*r.uniform(.8,1.2),1),round(b*r.uniform(.8,1.2),1),c,r.randint(-30,30))
def rosette(c,inn,R=6,mid=False):
    def f(x,y,r):
        s=E(round(x,1),round(y,1),R,R*.85,inn); o=r.uniform(0,6)
        for i in range(4):
            a=o+i*math.pi/2; s+=E(round(x+math.cos(a)*R,1),round(y+math.sin(a)*R*.85,1),R*.5,R*.34,c,int(math.degrees(a)+90))
        return s+(E(round(x,1),round(y,1),1.7,1.7,c) if mid else '')
    return f
def stripes(c,xs,top,ln,w=7,lean=6): return ''.join(P(f'M{x-w/2} {top} C{x-w/2+lean} {top+ln*.3} {x-w/2-lean/2} {top+ln*.6} {x+lean} {top+ln*(1 if i%2 else .82)} C{x+w/2+2} {top+ln*.6} {x+w/2+lean} {top+ln*.3} {x+w/2+1} {top}Z',c) for i,x in enumerate(xs))
SH='#00000018'
def hue(h,f):
    v=[int(h[i:i+2],16) for i in(1,3,5)]
    v=[round(a*(1+f)) if f<0 else round(a+(255-a)*f) for a in v]
    return '#%02X%02X%02X'%tuple(v)
def leg(x,y,w,foot='paw',c='#000',fc=None,inner='',sock=None,toe=None):
    """x is the leg centre, y the top; ends at 219."""
    u,k=w*.66,w*.42
    if foot=='paw':
        d=f'M{x-u} {y} C{x-u} {y+22} {x-k} 185 {x-k} 206 C{x-k-2} 214 {x-k} 219 {x-k+4} 219 H{x+k+5} C{x+k+11} 219 {x+k+9} 208 {x+k} 206 C{x+k} 185 {x+u} {y+22} {x+u} {y}Z'
        s=C(d,c,inner+(f'<rect x="{x-40}" y="{sock[1]}" width="80" height="60" fill="{sock[0]}"/>' if sock else ''))
        return s+L(f'M{x-1} 218 V214 M{x+5} 218 V214',toe or hue(sock[0] if sock else c,-.25),1.8)
    d=f'M{x-u} {y} C{x-u} {y+20} {x-k} 178 {x-k*.85} 207 H{x+k*.85} C{x+k} 178 {x+u} {y+20} {x+u} {y}Z'
    s=C(d,c,inner+(f'<rect x="{x-40}" y="{sock[1]}" width="80" height="60" fill="{sock[0]}"/>' if sock else ''))
    return s+P(f'M{x-k*.95} 206 H{x+k*.95} L{x+k*1.3} 219 H{x-k*1.2}Z',fc or '#3B2E2A')
def stand(o,d,l,top=106,belly=164,x0=44,x1=180,w=22,foot='paw',fc=None,pat='',lp=lambda x:'',sock=None,sag=0,haunch=True):
    m=(belly-top)
    s=leg(x0+w*1.75,belly-24,w,foot,d,hue(fc,-.2) if fc else None,sock=(hue(sock[0],-.15),sock[1]) if sock else None)+leg(x1-w*.62,belly-26,w,foot,d,hue(fc,-.2) if fc else None,sock=(hue(sock[0],-.15),sock[1]) if sock else None)
    t=f'M{x0} {top+m*.45} C{x0} {top+4} {x0+16} {top} {x0+34} {top} C{x0+60} {top} {x1-60} {top+sag} {x1-26} {top-3} C{x1-4} {top-4} {x1+3} {top+16} {x1} {top+m*.55} C{x1-3} {belly-3} {x1-16} {belly+4} {x1-36} {belly+2} C{x1-66} {belly-3} {x0+66} {belly-6} {x0+36} {belly+3} C{x0+12} {belly+5} {x0} {belly-14} {x0} {top+m*.45}Z'
    s+=C(t,o,P(f'M{x0-5} {belly-6} C{x0+40} {belly-20} {x1-40} {belly-16} {x1+5} {belly-12} V{belly+20} H{x0-5}Z',l)+pat)
    if haunch:
        h=f'M{x0+4} {top+14} C{x0-5} {top+34} {x0-3} {belly-12} {x0+3} {belly+4} C{x0+7} {belly+16} {x0+w*.3} 194 {x0+w*.3} 206 C{x0+w*.3-3} 214 {x0+w*.3-1} 219 {x0+w*.3+4} 219 '
        k=x0+w*.3
        if foot=='paw': h+=f'H{k+w*.8+7} C{k+w*.8+13} 219 {k+w*.8+10} 208 {k+w*.8} 206 '
        else: h=h.replace(f'C{k-3} 214 {k-1} 219 {k+4} 219 ',''); h+=f'H{k+w*.72} '
        h+=f'C{k+w*.8} 192 {k+w*1.1} {belly+14} {x0+w*1.75} {belly-8} C{x0+w*2.3} {belly-30} {x0+w*1.7} {top+10} {x0+4} {top+14}Z'
        s+=C(h,o,pat+lp(x0+w*.7)+(f'<rect x="{x0-20}" y="{sock[1]}" width="90" height="60" fill="{sock[0]}"/>' if sock else ''))
        if foot=='paw': s+=L(f'M{k+w*.45} 218 V214 M{k+w*.75} 218 V214',hue(sock[0] if sock else o,-.25),1.8)
        else: s+=P(f'M{k-1} 206 H{k+w*.74} L{k+w*.9} 219 H{k-3}Z',fc or '#3B2E2A')
    s+=leg(x1-w*1.75,belly-34,w,foot,o,fc,lp(x1-w*1.75),sock)
    return s
def sit(o,d,l,chest=None,sock=None,pat='',lp=''):
    s=C('M120 92 C88 98 72 142 72 182 C72 206 80 217 98 217 L146 217 C170 217 174 194 168 168 C160 136 150 98 120 92Z',o,P('M150 100 C156 140 150 170 136 217 L190 217 V100Z',d)+P('M84 126 C74 150 70 180 78 214 L60 214 V120Z',l)+pat)
    s+=C('M168 186 C168 168 150 160 138 172 C126 186 126 204 130 217 H160 C168 212 170 198 168 186Z',o,E(172,206,18,34,d)+pat)
    b=sock or o
    s+=P('M130 217 C130 208 140 205 148 206 C158 206 164 211 163 217Z',b)
    if chest: s+=P('M120 100 C98 106 90 130 97 150 L104 146 L106 160 L114 156 L120 172 L126 156 L134 160 L136 146 L143 150 C150 130 142 106 120 100Z',chest)
    s+=C('M99 150 C97 174 96 194 92 208 C91 215 95 217 101 217 H116 C119 217 119 212 119 206 L120 164Z',o,(P('M80 184 L102 188 L122 182 V220 H80Z',b) if sock else '')+lp)
    s+=C('M141 150 C143 174 142 194 145 208 C147 215 143 217 137 217 H124 C120 217 120 212 120 206 L119 164Z',d,(P('M116 183 L136 188 L150 184 V220 H116Z',hue(b,-.1)) if sock else '')+lp)
    return s+L('M102 216 V212 M109 216 V212 M130 216 V212 M137 216 V212',hue(b,-.3),1.8)
def nose(y,c='#2B2226',w=8): return P(f'M{120-w} {y} Q120 {y-4.5} {120+w} {y} Q{120+w*.8} {y+7} 120 {y+9} Q{120-w*.8} {y+7} {120-w} {y}Z',c)+E(117,y+.6,2.2,1.2,'#FFFFFF77')
def mouth(y,c='#2B2226',w=11,j=5): return L(f'M120 {y} V{y+j} Q{120-w/2} {y+j+6} {120-w} {y+j+1} M120 {y+j} Q{120+w/2} {y+j+6} {120+w} {y+j+1}',c,2.3)
def dogface(o,l,muz,inner='',e='#2B2226',eyey=74,tongue=False,wide=0):
    s=C(sym('120 36','96 36 78 48 76 70','75 88 88 96 97 106','104 117 111 122 120 122'),o,inner+(P(sym('120 78','106 80 102 88 96 96','88 108 100 128 120 128'),muz) if muz else ''))
    if tongue: s+=P('M113 109 H127 V120 Q127 128 120 128 Q113 128 113 120Z','#EF7D85')+L('M120 110 V119','#C9565F',1.6)
    return s+M(eye(99,eyey,5.2))+nose(92)+mouth(101,'#2B2226')
FLOP=lambda c:M(P('M92 40 C74 34 60 46 58 66 C56 84 60 96 68 98 C80 98 82 78 84 66 C86 54 92 48 92 40Z',c))
def PRICK(o,i,h=0): return M(P(f'M76 66 C72 44 74 {24-h} 81 {13-h} C96 {20-h} 108 34 113 46Z',o)+P(f'M83 54 C81 42 82 {31-h} 85 {26-h} C94 {31-h} 100 38 103 47Z',i))
def tailup(c,tip=None,w=9): return L('M54 128 C34 126 24 108 30 88',c,w)+(L('M29 98 C28 94 29 91 30 88',tip,w) if tip else '')
# ---------- dogs
def corgi():
    o,d,w='#E59A4C','#C67C31','#FFF7EA'
    s=P('M46 146 C30 140 26 152 34 160 C40 166 50 162 54 158Z',o)+stand(o,d,w,top=128,belly=188,x0=42,x1=186,w=23,sock=(w,203))
    s+=P('M144 128 C140 156 150 180 166 184 C184 178 192 150 184 126Z',w)
    return s+G(44,22,1.08,PRICK(o,'#F3B9A0',8)+dogface(o,w,w,P('M114 30 L111 88 H129 L126 30Z',w)+M(P('M70 86 C84 84 92 92 98 104 L104 130 H64Z',w)),tongue=True))
def husky():
    o,d,w='#66758C','#4C596E','#FFFFFF'
    s=C('M146 212 C196 220 222 186 204 154 C194 138 172 140 170 154 C186 156 184 176 164 178Z',o,P('M146 216 C190 214 206 190 196 168 L230 160 V230Z',d)+P('M160 130 H214 V158 C196 162 180 160 164 160Z',w))
    s+=sit(o,d,hue(o,.15),w,w)
    return s+PRICK(o,'#F1C5C0')+dogface(o,w,w,M(P('M70 66 C84 62 96 58 106 66 C110 76 110 86 112 96 L100 130 H60Z',w)+E(103,56,6,4.5,w,-20)))+M(E(99,74,5.2,5.8,'#5AB4E8')+E(99,74,2.7,3,'#15202B')+E(100.6,72,1.6,1.6,'#fff'))
def golden():
    o,d,l='#E2AC58','#C48A38','#F3CC86'
    s=C('M146 214 C190 222 226 206 232 176 C224 180 218 178 212 172 C200 178 176 186 158 188Z',o,P('M146 220 C190 216 222 200 232 180 V226Z',d))+sit(o,d,l,l)
    return s+G(0,0,1,dogface(o,l,l,P('M112 30 C116 50 116 66 120 80 C124 66 124 50 128 30Z',l),tongue=True)+FLOP(d))
def wolf():
    o,d,l='#7C8694','#5C6675','#C9CFD6'
    s=C('M58 122 C30 124 18 146 16 176 C18 186 26 186 30 182 C44 172 56 156 66 146Z',o,P('M10 164 L24 158 L28 166 L38 160 L40 190 H8Z','#454D5A'))
    s+=stand(o,d,l,top=104,belly=158,x0=44,x1=178,w=20,pat=P('M40 98 H184 V112 L172 120 L160 113 L148 121 L134 113 L120 121 L104 113 L90 121 L74 113 L60 120 L40 114Z',d))
    s+=P('M136 96 L130 124 L140 122 L142 140 L152 134 L160 152 L168 136 L178 140 L180 122 L190 122 L184 92Z',l)
    return s+G(42,2,1,PRICK(o,'#454D5A',3)+M(P('M80 74 L64 92 L74 94 L70 106 L84 106 L98 114Z',l))+dogface(o,l,l,P('M108 30 L120 74 L132 30Z',d)))+G(42,2,1,M(E(99,74,5.2,5.4,'#F4C542')+E(99,74,2.6,3,'#1E1A1D')+E(100.4,72,1.4,1.4,'#fff')+L('M88 67 L104 70',d,3)))
def chihuahua():
    o,d,l='#D9A566','#B98345','#FBEBCB'
    s=L('M160 206 C186 208 200 190 190 170',o,8)+G(0,22,.82,sit(o,d,hue(o,.2),l,l),120,150)
    ears=M(P('M84 78 C58 66 42 42 44 18 C68 18 96 34 108 56Z',o)+P('M80 66 C64 56 54 42 54 28 C70 32 88 42 98 56Z','#F0B5A4'))
    return s+G(0,20,1,ears+C(sym('120 36','92 36 74 52 74 74','74 92 94 98 101 106','107 115 112 118 120 118'),o,P(sym('120 82','108 82 104 90 101 98','96 112 106 122 120 122'),l)+P('M114 30 L117 82 H123 L126 30Z',l))+M(eye(97,76,7.2))+nose(94,w=6)+mouth(102,w=8,j=3))
def dog():
    o,d,w='#FBF4E8','#DCCFBC','#FFFFFF'; b='#8A5A3B'
    s=tailup(b,None,9)+stand(o,d,w,top=112,belly=168,x0=46,x1=178,w=20,pat=E(76,116,24,18,b)+E(122,112,13,9,b))
    s+=P('M146 122 C156 132 174 132 186 120 L186 112 L146 112Z','#E5484D')+E(166,134,6,6,'#F9C23C')
    return s+G(46,8,1,dogface(o,w,w,P('M66 30 H112 C114 56 112 78 100 90 C88 92 76 86 66 80Z',b),tongue=True)+FLOP(b))
def dane():
    o,d,l='#8792A3','#67717F','#A9B3C1'
    s=L('M50 104 C32 112 26 134 28 156',o,7)+stand(o,d,l,top=88,belly=142,x0=44,x1=176,w=19)
    s+=P('M134 92 C142 78 146 62 148 50 L186 50 C186 74 186 96 178 116 C162 124 142 112 134 92Z',o)+P('M150 116 C156 122 168 122 178 114 L176 130 L164 138 L152 128Z',w:='#F3F5F8')
    return s+L('M146 84 Q164 96 184 86','#D9534F',6)+G(46,-14,.86,dogface(o,l,l)+M(P('M92 40 C76 34 66 46 66 60 C66 74 72 80 78 78 C84 66 88 52 92 40Z',d)))
# ---------- cats
def catface(o,muz='#FFF6E4',inner='',ear='#F0B0A0',ec='#7DB53F',back=None,y=0):
    s=M(E(82,46,14,14,back or o)+E(83,48,8,8,ear))
    s+=C(sym('120 38','94 38 74 52 74 78','74 102 96 116 120 116'),o,inner+M(E(110,99,13,11,muz))+M(E(98,64,8,5,muz,-20)))
    return s+M(E(98,76,6.6,6.2,ec)+E(99,76,3.3,5,'#1E1A1D')+E(100.5,73.6,1.5,1.5,'#fff'))+nose(88,'#B9535A',6.5)+mouth(96,'#4A2B22',10,3)+M(L('M100 98 L78 95 M100 102 L80 105','#FFFFFFBB',1.4))
def cat():
    o,d,l='#F0A04B','#D27A28','#FFE2B8'; st=''.join(P(f'M{x} {y} q14 3 24 -2 q-10 9 -24 8z',d) for x,y in[(70,134),(68,152),(68,170)])
    s=L('M156 206 C196 214 214 190 202 166 C196 154 202 144 212 146',o,13)+L('M203 186 L212 190 M203 168 L212 163',d,5)+sit(o,d,hue(o,.2),l,l,pat=st)
    ears=M(P('M78 68 C70 48 70 28 76 18 C92 24 104 34 110 46Z',o)+P('M83 56 C79 44 80 34 82 30 C92 34 98 40 102 47Z','#F4B7A5'))
    f=C(sym('120 38','94 38 74 52 74 78','74 102 96 116 120 116'),o,M(E(110,99,13,11,'#FFF6E4')+P('M70 80 L88 86 L70 90Z M70 94 L86 97 L72 102Z',d))+P('M116 34 L118 58 L120 60 L122 58 L124 34Z M104 34 L108 52 L111 34Z M129 34 L132 52 L136 34Z',d))
    return s+ears+f+M(E(98,76,7,7,'#8CC152')+E(98.6,76,3,5.8,'#1E1A1D')+E(100.5,73,1.7,1.7,'#fff'))+nose(88,'#D8656C',6)+mouth(96,'#5A2E1E',10,3)+M(L('M98 97 L70 93 M98 101 L72 105','#FFFFFFDD',1.6))
def bigcat(o,d,l,pat,face,tail,lp=lambda x:'',top=108,belly=164,w=22,hs=1,ec='#D9A62E',hy=6):
    s=L('M52 124 C26 126 16 148 24 166 C30 178 22 186 14 184',o,9)+tail+stand(o,d,l,top=top,belly=belly,x0=44,x1=182,w=w,pat=pat,lp=lp)
    return s+P(f'M138 {top} C136 {top+24} 146 {top+42} 164 {top+44} C182 {top+40} 190 {top+20} 184 {top-6}Z',l)+G(46,hy,hs,catface(o,inner=face,ec=ec))
def leopard():
    o,d,l,k='#F0BC5E','#D39A3C','#FFF1CF','#4A3222'
    s=L('M156 208 C200 216 222 190 206 160 C200 148 206 138 214 140',o,11)+''.join(E(x,y,3.6,3.6,k) for x,y in[(176,209),(194,204),(206,190),(208,172),(203,156)])
    s+=sit(o,d,hue(o,.2),l,None,pat=scatter(3,74,172,122,214,21,rosette(k,"#D08F35",6)),lp=scatter(2,92,150,168,204,9,dot(k,1.8,1.8)))
    return s+catface(o,inner=scatter(5,84,156,44,66,9,dot(k,1.9,1.6))+M(E(80,88,2.2,1.6,k)+E(84,96,2,1.6,k)),back=k,ec='#8DBB52')
def cheetah():
    o,d,l,k='#F2C46B','#D8A244','#FFF6DF','#33241C'
    f=scatter(4,82,158,42,60,8,dot(k,1.6,1.5))+M(L('M104 82 C104 90 100 96 101 106',k,3))
    return bigcat(o,d,l,scatter(8,46,180,98,150,11,dot(k,2.9,2.6)),f,L('M20 176 C20 182 17 184 14 184 M26 170 V169',k,9.4)+L('M20 150 H28 M21 160 H30',k,3),lambda x:scatter(9,x-16,x+16,150,196,9,dot(k,2,1.9)),top=98,belly=146,w=18,hs=.84,hy=-10)
def jaguar():
    o,d,l,k='#DE9A3E','#BC7828','#FBE3B4','#33221A'
    return bigcat(o,d,l,scatter(6,48,182,116,156,24,rosette(k,"#B8731F",7.4,True)),scatter(5,84,156,44,66,10,dot(k,2.1,1.8)),L('M20 184 L14 184',k,9.4),lambda x:scatter(9,x-16,x+16,160,204,11,dot(k,2.8,2.4)),w=26,hs=1.06)
def tiger():
    o,d,l,k='#F08A33','#CF6A1C','#FFF3DF','#2C2024'
    f=P('M116 34 L118 60 H122 L124 34Z M100 36 L108 54 L110 36Z M130 36 L132 54 L140 36Z',k)+M(P('M70 74 L90 82 L70 84Z M70 90 L88 94 L72 98Z M76 102 L92 103 L84 110Z',k)+P('M70 98 C80 96 90 104 98 118 H70Z','#FFF3DF'))
    s=bigcat(o,d,l,stripes(k,[56,70,86,102,118,134],100,50,7),f,L('M23 150 H29 M20 162 L30 160 M22 176 L30 174',k,4)+L('M18 184 H14',k,9.4),lambda x:P(f'M{x-20} 162 L{x+6} 167 L{x-20} 171Z M{x+20} 176 L{x-4} 180 L{x+20} 184Z M{x-20} 190 L{x+4} 193 L{x-20} 197Z',k),w=25,hs=1.08)
    return s
# ---------- bears
def bear(o,d,l,muz,k,sc=1):
    s=E(46,128,9,8,d)+stand(o,d,o,top=92,belly=164,x0=40,x1=190,w=32)
    s+=L('M66 218 V213 M160 218 V213',d,2)
    h=M(E(84,46,13,13,o)+E(85,48,7,7,muz if muz!='#FFFFFF' else '#E9C9C0'))+C(sym('120 38','96 38 80 52 80 76','80 98 98 114 120 114'),o,P(sym('120 78','104 78 98 90 98 98','98 112 108 118 120 118'),muz)+P('M150 40 C160 80 146 104 110 116 H170 V40Z',SH))
    return s+G(46,14,1.08,h+M(eye(102,73,4.8))+nose(86,k,8)+mouth(95,k,10,3))
def blackbear(): return bear('#37353F','#25232C','#4B4854','#C69363','#17151B')
def polar(): return bear('#FBFAF3','#DCDFDD','#FFFFFF','#FFFFFF','#25252D')
B1=[('Corgi',corgi,'park'),('Siberian husky',husky,'snow'),('Golden retriever',golden,'park'),('Wolf',wolf,'forest'),('Chihuahua',chihuahua,'park'),('Dog',dog,'park'),('Great Dane',dane,'park'),('Cat',cat,'park'),('Leopard',leopard,'savanna'),('Cheetah',cheetah,'savanna'),('Jaguar',jaguar,'jungle'),('Tiger',tiger,'jungle'),('Black bear',blackbear,'forest'),('Polar bear',polar,'ice')]
