package nl.fietsweer.app;
import android.graphics.*;

public class Art{
 // Scandinavian sky palette: overcast graphite to a bright, sunny blue.
 static final int BG=0xFF293C49, INK=0xFF132D3F, SKY=0xFFE9F2F7, WHITE=0xFFF7FBFF,
  CLOUD=0xFF6D889C, LIME=0xFFC5E4F2, TOP=0xFF329BDF, GOLD=0xFFFFE28B,
  SUN=0xFFE3AE3B, RAIN=0xFF3C7898, MUTED=0xFFD0DFE9;
 static final Typeface BOLD=Typeface.create("sans-serif-medium",Typeface.NORMAL),NORMAL=Typeface.create("sans-serif",Typeface.NORMAL);
 static int ink(int grade){return grade==0?WHITE:INK;}
 static int upper(int grade){return new int[]{0xFF5C6B79,0xFFCFDCE4,0xFFE4F2F9,0xFF75C4F1}[grade];}
 static int cloudInk(int grade){return grade==0?0xFFB8CCD9:grade==3?0xFFF4FAFD:CLOUD;}
 static int rainInk(int grade){return grade==0?0xFFD1E5F0:RAIN;}
 static Paint p(int color){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(color);return p;}
 static void box(Canvas c,float x,float y,float w,float h,float r,int color){c.drawRoundRect(x,y,x+w,y+h,r,r,p(color));}
 static void outline(Canvas c,float x,float y,float w,float h,float r,float width,int color){Paint a=p(color);a.setStyle(Paint.Style.STROKE);a.setStrokeWidth(width);c.drawRoundRect(x,y,x+w,y+h,r,r,a);}
 static void text(Canvas c,String s,float x,float y,float size,int color,boolean bold,Paint.Align align){Paint p=p(color);p.setTextSize(size);p.setTypeface(bold?BOLD:NORMAL);p.setTextAlign(align);c.drawText(s,x,y,p);}
 static void line(Canvas c,float x,float y,float x2,float y2,float stroke,int color){Paint p=p(color);p.setStrokeWidth(stroke);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y,x2,y2,p);}
 static void sun(Canvas c,float x,float y,float r,int grade){
  int sun=grade==0||grade==3?GOLD:SUN; c.drawCircle(x,y,r,p(sun));for(int i=0;i<8;i++){double a=Math.PI*i/4;line(c,x+(float)Math.cos(a)*r*1.35f,y+(float)Math.sin(a)*r*1.35f,x+(float)Math.cos(a)*r*1.75f,y+(float)Math.sin(a)*r*1.75f,r*.16f,sun);}
 }
 static void cloud(Canvas c,float x,float y,float scale,int grade){
  Paint p=p(cloudInk(grade));c.drawCircle(x-10*scale,y+1*scale,8*scale,p);c.drawCircle(x,y-5*scale,11*scale,p);c.drawCircle(x+11*scale,y+1*scale,7*scale,p);c.drawRoundRect(x-18*scale,y,x+18*scale,y+9*scale,6*scale,6*scale,p);
 }
 static void icon(Canvas c,String icon,float x,float y,float s,int grade){
  c.save();c.translate(x,y);c.scale(s,s);
  if(icon.equals("sun"))sun(c,0,0,10,grade);
  else if(icon.equals("partly")||icon.equals("sunrain")){sun(c,7,-6,9,grade);cloud(c,-3,4,.85f,grade);if(icon.equals("sunrain"))for(int i=-1;i<=1;i++)line(c,i*8,14,i*8-2,19,2,rainInk(grade));}
  else {cloud(c,0,-3,.95f,grade);
   if(icon.equals("rain"))for(int i=-1;i<=1;i++)line(c,i*9+2,11,i*9,17,2.4f,rainInk(grade));
   if(icon.equals("snow"))for(int i=-1;i<=1;i++){line(c,i*10-3,13,i*10+3,13,1.8f,rainInk(grade));line(c,i*10,10,i*10,16,1.8f,rainInk(grade));}
   if(icon.equals("storm")){Path a=new Path();a.moveTo(2,7);a.lineTo(-5,17);a.lineTo(1,17);a.lineTo(-1,23);a.lineTo(9,12);a.lineTo(3,12);a.close();c.drawPath(a,p(SUN));}
  }c.restore();
 }
 static void arrow(Canvas c,float x,float y,float size,int dir,int color){
  // meteorological direction is where wind comes FROM; arrow points where it blows TO
  c.save();c.translate(x,y);c.rotate(dir+180);line(c,0,size*.35f,0,-size*.33f,size*.13f,color);
  Path a=new Path();a.moveTo(0,-size*.52f);a.lineTo(-size*.32f,-size*.05f);a.lineTo(size*.32f,-size*.05f);a.close();c.drawPath(a,p(color));c.restore();
 }
 static void spark(Canvas c,float x,float y,float r,int color){
  Path a=new Path();a.moveTo(x,y-r);a.lineTo(x+r*.27f,y-r*.27f);a.lineTo(x+r,y);a.lineTo(x+r*.27f,y+r*.27f);a.lineTo(x,y+r);a.lineTo(x-r*.27f,y+r*.27f);a.lineTo(x-r,y);a.lineTo(x-r*.27f,y-r*.27f);a.close();c.drawPath(a,p(color));
 }
 static void bike(Canvas c,float x,float y,float s,int color){
  c.save();c.translate(x,y);c.scale(s,s);Paint p=p(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.95f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
  c.drawCircle(-13,4,8,p);c.drawCircle(13,4,8,p);
  Path frame=new Path();frame.moveTo(-13,4);frame.lineTo(-4,-9);frame.lineTo(4,4);frame.close();frame.moveTo(-4,-9);frame.lineTo(9,-7);frame.lineTo(4,4);frame.moveTo(9,-7);frame.lineTo(13,4);frame.moveTo(9,-7);frame.lineTo(8,-11);frame.lineTo(13,-11);frame.cubicTo(19,-11,19,-4,14,-3);frame.lineTo(12,-3);frame.moveTo(-7,-10);frame.lineTo(-1,-10);
  c.drawPath(frame,p);c.restore();
 }
 static void routeFlag(Canvas c,float x,float y,float s,int color){
  c.save();c.translate(x,y);c.scale(s,s);
  // A small waving trail flag, without a badge or circle behind it.
  line(c,-7,-12,-7,12,2.1f,color);
  Path f=new Path();f.moveTo(-7,-10);f.cubicTo(-1,-14,4,-6,11,-10);f.lineTo(11,1);f.cubicTo(4,5,-1,-3,-7,1);f.close();c.drawPath(f,p(color));
  c.restore();
 }
 static Bitmap preferenceIcon(String name,int px){
  Bitmap b=Bitmap.createBitmap(px,px,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.scale(px/36f,px/36f);
  Paint a=p(LIME);a.setStyle(Paint.Style.STROKE);a.setStrokeWidth(2.2f);a.setStrokeCap(Paint.Cap.ROUND);a.setStrokeJoin(Paint.Join.ROUND);
  if(name.equals("wind")){
   Path path=new Path();path.moveTo(3,10);path.lineTo(24,10);path.cubicTo(32,10,32,1,25,3);path.moveTo(2,17);path.lineTo(29,17);path.cubicTo(37,17,36,26,29,25);path.moveTo(5,24);path.lineTo(20,24);path.cubicTo(26,24,26,32,20,31);c.drawPath(path,a);
  }else if(name.equals("temp")){
   Path path=new Path();path.moveTo(14,22);path.lineTo(14,7);path.cubicTo(14,1,22,1,22,7);path.lineTo(22,22);path.cubicTo(31,28,24,36,18,33);path.cubicTo(10,33,7,26,14,22);c.drawPath(path,a);line(c,18,13,18,27,2,LIME);c.drawCircle(18,27,3,p(LIME));
  }else if(name.equals("sun"))sun(c,18,18,9,3);
  else icon(c,"rain",18,16,.78f,0);
  return b;
 }
 static Bitmap iconBitmap(String icon,int px,int grade){Bitmap b=Bitmap.createBitmap(px,px,Bitmap.Config.ARGB_8888);icon(new Canvas(b),icon,px/2f,px/2f,px/45f,grade);return b;}
 static Bitmap arrowBitmap(int dir,int color,int px){Bitmap b=Bitmap.createBitmap(px,px,Bitmap.Config.ARGB_8888);arrow(new Canvas(b),px/2f,px/2f,px*.8f,dir,color);return b;}
 static Bitmap bikeBitmap(int px){return bikeBitmap(px,WHITE);}
 static Bitmap bikeBitmap(int px,int color){Bitmap b=Bitmap.createBitmap(px,px,Bitmap.Config.ARGB_8888);bike(new Canvas(b),px/2f,px/2f,px/48f,color);return b;}
 static Bitmap flagBitmap(int w,int h,int color){Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);routeFlag(new Canvas(b),w/2f,h/2f,Math.min(w/27f,h/27f),color);return b;}
 static Bitmap widget(Forecast f,int width,int height){
  int w=Math.max(240,Math.min(width,520)), h=Math.max(90,Math.min(height,500));float scale=2f;
  Bitmap b=Bitmap.createBitmap(Math.round(w*scale),Math.round(h*scale),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.scale(scale,scale);
  if(f==null){bike(c,w/2f,h*.24f,1.1f,WHITE);text(c,"Open Fietsweer",w/2f,h*.54f,19,WHITE,true,Paint.Align.CENTER);text(c,"Geef toegang tot je locatie",w/2f,h*.72f,13,WHITE,false,Paint.Align.CENTER);return b;}
  int best=f.best();float gap=4, cw=(w-6*gap)/7f;
  float top=27,tileH=Math.min(h-top-3,Math.min(96,Math.max(63,h*.56f))),split=tileH*.54f;
  float dateSize=Math.min(16,cw*.37f),dataSize=Math.min(16,cw*.34f);
  for(int i=0;i<7;i++){
   Forecast.Day d=f.days.get(i);float x=i*(cw+gap),cx=x+cw/2;int ink=ink(d.grade);
   if(d.dryness.flagged())routeFlag(c,cx,13,Math.min((cw-2)/27f,.88f),GOLD);
   c.save();Path clip=new Path();clip.addRoundRect(x+1,top,x+cw-1,top+tileH,9,9,Path.Direction.CW);c.clipPath(clip);
   Paint sky=p(Forecast.COLOR[d.grade]);sky.setShader(new LinearGradient(x,top,x,top+tileH,upper(d.grade),Forecast.COLOR[d.grade],Shader.TileMode.CLAMP));
   c.drawRect(x,top,x+cw,top+tileH,sky);
   text(c,d.shortName(),cx,top+dateSize+2,dateSize,ink,true,Paint.Align.CENTER);
   icon(c,d.icon(),cx,top+split*.72f,Math.min(.66f,cw/58f),d.grade);
   if(d.grade==3)spark(c,x+cw-6,top+7,3.3f,GOLD);
   if(!d.caution().isEmpty())text(c,"!",x+6,top+11,10,ink,true,Paint.Align.CENTER);
   float windY=tileH>=85?top+tileH-31:top+split+(tileH-split)*.42f;
   if(d.bft>0)arrow(c,cx-cw*.17f,windY-dataSize*.26f,dataSize*.78f,d.dir,ink);
   text(c,""+d.bft,cx+cw*.12f,windY,dataSize,ink,true,Paint.Align.CENTER);
   text(c,Double.isFinite(d.max)?Math.round(d.max)+"°":"—",cx,top+tileH-(tileH>=85?17:5),dataSize,ink,false,Paint.Align.CENTER);
   if(tileH>=85)text(c,d.dryness.dryRemaining+" u",cx,top+tileH-4,9.5f,ink,true,Paint.Align.CENTER);
   c.restore();
   if(d.dryness.flagged()||d.grade==3)outline(c,x+.7f,top,x+cw-0.7f-(x+.7f),tileH,9,d.dryness.flagged()?2.2f:1.35f,d.grade==3?GOLD:WHITE);
  }
  float y=top+tileH+7,available=h-y; Forecast.Day d=best>=0?f.days.get(best):null;
  if(available>=25){
   int rows=Math.min(7,Math.max(1,(int)((available+3)/50)));
   float rowH=Math.min(63,(available-(rows-1)*3)/rows);
   int[] idx=new int[rows];int j=0;if(best>=0)idx[j++]=best;for(int i=0;i<7&&j<rows;i++)if(i!=best)idx[j++]=i;
   for(int k=0;k<rows;k++){
    d=f.days.get(idx[k]);float yy=y+k*(rowH+3);int ink=ink(d.grade);
    box(c,0,yy,w,rowH,10,Forecast.COLOR[d.grade]);float r=Math.min(15,rowH*.32f);
    if(d.dryness.flagged()||d.grade==3)outline(c,.8f,yy+.8f,w-1.6f,rowH-1.6f,10,1.4f,d.grade==3?GOLD:SKY);
    c.drawCircle(18,yy+rowH/2,r,p(upper(d.grade)));icon(c,d.icon(),18,yy+rowH/2,r/23,d.grade);
    float sz=Math.min(15,Math.max(10,rowH*.31f)),left=38;
    String label=d.displayName(idx[k]);text(c,label,left,yy+sz+(rowH<32?1:3),sz,ink,true,Paint.Align.LEFT);
    float bottom=yy+rowH-4,small=Math.min(12,Math.max(9,rowH*.26f));
    if(d.dryness!=null){
     if(rowH>=46){float middle=bottom-small-3;
      if(d.bft>0)arrow(c,left+4,middle-small*.32f,small*.8f,d.dir,ink);
      text(c,d.bft+" Bft "+d.dirName()+" · "+d.rainText(),left+12,middle,small,ink,false,Paint.Align.LEFT);
     }
     text(c,d.dryness.compact(),left,bottom,small,ink,true,Paint.Align.LEFT);
    }else{
     if(d.bft>0)arrow(c,left+4,bottom-small*.32f,small*.8f,d.dir,ink);
     text(c,d.bft+" Bft "+d.dirName()+" · "+d.rainText(),left+12,bottom,small,ink,false,Paint.Align.LEFT);
    }
    text(c,d.temp(),w-8,yy+sz+(rowH<32?1:3),sz,ink,true,Paint.Align.RIGHT);
   }
  }else if(available>=13&&d!=null&&d.dryness!=null){text(c,d.dryness.compact(),w/2f,h-2,10.5f,WHITE,true,Paint.Align.CENTER);}
  return b;
 }
}
