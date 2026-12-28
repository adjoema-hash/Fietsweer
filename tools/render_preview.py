from PIL import Image,ImageDraw,ImageFont
from math import sin,cos,pi
from pathlib import Path
S=2
bg="#293C49";ink="#132D3F";white="#F7FBFF";gold="#FFE28B"
im=Image.new("RGBA",(660,554),bg);d=ImageDraw.Draw(im)
font="/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf";bold="/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
def r(x,y,w,h,rad,fill,outline=None,width=1):d.rounded_rectangle((x*S,y*S,(x+w)*S,(y+h)*S),rad*S,fill=fill,outline=outline,width=width*S)
def txt(t,x,y,size,color,heavy=False,anchor="la"):
 d.text((x*S,y*S),t,font=ImageFont.truetype(bold if heavy else font,size*S),fill=color,anchor=anchor)
def ln(a,fill,width=1):
 d.line([(round(x*S),round(y*S)) for x,y in a],fill=fill,width=max(1,round(width*S)),joint="curve")
def ellipse(x,y,rx,ry,fill=None,outline=None,width=1):
 d.ellipse(((x-rx)*S,(y-ry)*S,(x+rx)*S,(y+ry)*S),fill=fill,outline=outline,width=max(1,round(width*S)))
def icon(x,y,k,sc=1,grade=1):
 cloud="#B8CCD9" if grade==0 else "#F4FAFD" if grade==3 else "#6D889C"
 rain="#D1E5F0" if grade==0 else "#3C7898"
 sun=gold if grade in (0,3) else "#E3AE3B"
 if k in ["sun","partly"]:
  a,b=(x,y) if k=="sun" else (x+5*sc,y-5*sc)
  ellipse(a,b,6*sc,6*sc,fill=sun)
  for i in range(8):
   angle=i*pi/4;ln([(a+8*sc*cos(angle),b+8*sc*sin(angle)),(a+10*sc*cos(angle),b+10*sc*sin(angle))],sun,1.3*sc)
 if k!="sun":
  x-=2*sc if k=="partly" else 0
  ellipse(x-7*sc,y,5*sc,5*sc,fill=cloud);ellipse(x,y-4*sc,7*sc,7*sc,fill=cloud);ellipse(x+7*sc,y,5*sc,5*sc,fill=cloud);r(x-12*sc,y,24*sc,6*sc,4*sc,cloud)
  if k=="rain":
   for i in [-1,0,1]:ln([(x+i*6*sc,y+9*sc),(x+i*6*sc-1.6*sc,y+13*sc)],rain,1.6*sc)
def bike(x,y,sc,col):
 ellipse(x-13*sc,y+3*sc,7.5*sc,7.5*sc,outline=col,width=1)
 ellipse(x+13*sc,y+3*sc,7.5*sc,7.5*sc,outline=col,width=1)
 for path in [[(-13,3),(-4,-9),(4,3),(-13,3)],[(-4,-9),(9,-7),(4,3)],[(9,-7),(13,3)],[(9,-7),(8,-11),(14,-11),(17,-9),(16,-5),(13,-4)],[(-7,-10),(-1,-10)]]:
  ln([(x+a*sc,y+b*sc) for a,b in path],col,1.8*sc)
def gradient(x,y,w,h,rad,a,b):
 ww,hh=round(w*S),round(h*S);tile=Image.new("RGBA",(ww,hh));td=ImageDraw.Draw(tile)
 a=tuple(int(a[i:i+2],16) for i in (1,3,5));b=tuple(int(b[i:i+2],16) for i in (1,3,5))
 for yy in range(hh):
  k=yy/max(1,hh-1);td.line((0,yy,ww,yy),fill=tuple(round(i+(j-i)*k) for i,j in zip(a,b))+(255,))
 mask=Image.new("L",(ww,hh));ImageDraw.Draw(mask).rounded_rectangle((0,0,ww-1,hh-1),round(rad*S),fill=255)
 im.paste(tile,(round(x*S),round(y*S)),mask)
r(12,6,36,36,8,"#354D5B")
# Small brand motif: pine, sun, gravel bike and the path.
d.polygon([(round(x*S),round(y*S)) for x,y in [(22,11),(18,17),(20,17),(17,21),(27,21),(24,17),(26,17)]],fill="#C5E4F2")
ellipse(38,14,2.5,2.5,fill=gold);bike(30,27,.56,white);ln([(20,36),(29,37),(39,35)],"#C5E4F2",1)
txt("Fietsweer",54,6,16,white,True);txt("Voorbeeld",54,25,11,"#C5E4F2",False)
txt("↻",282,12,20,"#C5E4F2",False,"ma");ellipse(310,19,5.5,5.5,outline="#C5E4F2",width=1.5);ln([(304.5,19),(310,29),(315.5,19)],"#C5E4F2",1.5);ellipse(310,19,1.7,1.7,outline="#C5E4F2",width=1)
cols=["#404B56","#AEC0CD","#C5E4F2","#329BDF"];upper=["#5C6B79","#CFDCE4","#E4F2F9","#75C4F1"]
grades=[1,0,1,2,3,2,1];wind=[3,6,3,2,1,2,3];temps=[11,12,10,13,16,14,12];icons=["rain","rain","rain","cloud","sun","cloud","partly"];days=["ma","di","wo","do","vr","za","zo"]
gap=4;cw=(306-6*gap)/7
for i in range(7):
 x=12+i*(cw+gap);g=grades[i];y=63;fg=white if g==0 else ink
 if g>=2:
  cx=x+cw/2;ln([(cx-6,37),(cx-6,59)],gold,2)
  d.polygon([(round(px*S),round(py*S)) for px,py in [(cx-6,39),(cx,36),(cx+5,39),(cx+10,37),(cx+10,47),(cx+5,49),(cx,46),(cx-6,49)]],fill=gold)
 gradient(x,y,cw,92,9,upper[g],cols[g]);txt(days[i],x+cw/2,y+5,14,fg,True,"ma");icon(x+cw/2,y+33,icons[i],.8,g)
 txt("↗ "+str(wind[i]),x+cw/2,y+53,14,fg,True,"ma");txt(str(temps[i])+"°",x+cw/2,y+72,14,fg,False,"ma")
 if g>=2:r(x,y,cw,92,9,None,gold,2)
for k,(lab,g,ic,sub,temp,ride) in enumerate([("Fietsdag · vrijdag",3,"sun","↗ 1 Bft ZW · 0,0 mm","12–16°","Droog 8–17 u · 9 u droog"),("Vandaag",1,"rain","↗ 3 Bft ZW · 1,2 mm","7–11°","Droog 11–15 u · 4 u droog")]):
 y=162+49*k;fg=white if g==0 else ink;r(12,y,306,46,10,cols[g],gold if g==3 else None);ellipse(30,y+22,13,13,fill=upper[g]);icon(30,y+21,ic,.7,g);txt(lab,49,y+4,13,fg,True);txt(sub,49,y+19,10,fg);txt(ride,49,y+32,10,fg,True);txt(temp,307,y+4,14,fg,True,"ra")
txt("Voorbeeld · geen actuele voorspelling",165,264,10,"#D0DFE9",False,"ma")
im.save(Path(__file__).resolve().parents[1]/"res/drawable-nodpi/widget_preview_art.png")
