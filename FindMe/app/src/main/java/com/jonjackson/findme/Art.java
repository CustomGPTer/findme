// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.findme;
import android.content.Context;import android.graphics.*;import android.view.View;
/** Original vector artwork. No remote map tiles, images or fonts. */
public class Art extends View {
 private final Paint p=new Paint(3);private final int accent;private final boolean light;private final boolean logoOnly;private float arrival=1;private android.animation.ValueAnimator animator;
 public Art(Context c,int color,boolean light,boolean logoOnly){super(c);accent=color;this.light=light;this.logoOnly=logoOnly;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 protected void onAttachedToWindow(){super.onAttachedToWindow();try{if(!logoOnly&&!Vault.read(getContext()).optBoolean("reduced")&&android.animation.ValueAnimator.areAnimatorsEnabled()){arrival=0;animator=android.animation.ValueAnimator.ofFloat(0,1);animator.setDuration(650);animator.setInterpolator(new android.view.animation.DecelerateInterpolator());animator.addUpdateListener(a->{arrival=(Float)a.getAnimatedValue();invalidate();});animator.start();}}catch(Exception ignored){arrival=1;}}
 protected void onDetachedFromWindow(){if(animator!=null)animator.cancel();super.onDetachedFromWindow();}
 protected void onDraw(Canvas canvas){super.onDraw(canvas);float w=getWidth(),h=getHeight();
 // one scale for both directions, centred, so circles stay round and lettering keeps its shape at any width
 float s=Math.min(w/360f,h/(logoOnly?360f:220f));canvas.save();
 if(logoOnly){canvas.translate((w-360*s)/2,(h-360*s)/2);canvas.scale(s,s);pin(canvas,180,180,105);canvas.restore();return;}
 p.setShader(new LinearGradient(0,0,w,h,light?new int[]{0xFFE5F5EF,0xFFF0F7FA}:new int[]{0xFF15332F,0xFF102130,0xFF0C1C2C},null,Shader.TileMode.CLAMP));canvas.drawRoundRect(0,0,w,h,22*s,22*s,p);p.setShader(null);
 Path edge=new Path();edge.addRoundRect(0,0,w,h,22*s,22*s,Path.Direction.CW);canvas.clipPath(edge);
 float cover=Math.max(w/360f,h/220f);canvas.save();canvas.translate((w-360*cover)/2,(h-220*cover)/2);canvas.scale(cover,cover);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.7f);p.setColor(light?0x22739385:0x2563B69F);
 for(int i=-7;i<14;i++){Path path=new Path();path.moveTo(-100,i*24);path.cubicTo(100,i*24-80,110,i*24+180,450,i*24+25);canvas.drawPath(path,p);}p.setStyle(Paint.Style.FILL);canvas.restore();
 canvas.save();canvas.translate((w-360*s)/2,(h-220*s)/2);canvas.scale(s,s);
 p.setShader(new RadialGradient(238,95,110,new int[]{withAlpha(accent,45),withAlpha(accent,0)},null,Shader.TileMode.CLAMP));canvas.drawCircle(238,95,110,p);p.setShader(null);
 p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.8f);p.setColor(withAlpha(accent,55));canvas.drawOval(192,136,286,163,p);canvas.drawOval(177,127,301,172,p);p.setStyle(Paint.Style.FILL);
 pin(canvas,239,92-(1-arrival)*14,46*(.9f+.1f*arrival));
 text(canvas,Str.t(R.string.a_moment_a_meeting),22,30,9,light?0xFF45665D:0xFF9CBDB4,true,148);
 text(canvas,Str.t(R.string.your_location),22,166,24,light?0xFF142A2A:0xFFF1FAF6,true,230);text(canvas,Str.t(R.string.your_choice),22,195,24,accent,true,316);
 p.setColor(accent);canvas.drawCircle(23,66,2.8f,p);text(canvas,Str.t(R.string.no_live_tracking),32,69,8,light?0xFF45665D:0xFFA8C6BC,true,136);
 canvas.restore();canvas.restore();}
 private void pin(Canvas c,float x,float y,float r){p.setColor(withAlpha(accent,18));c.drawCircle(x,y,r*1.45f,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);p.setColor(withAlpha(accent,55));c.drawCircle(x,y,r*1.2f,p);p.setStyle(Paint.Style.FILL);Path path=new Path();path.moveTo(x,y+r*1.35f);path.cubicTo(x-r*1.8f,y-r*.2f,x-r*.85f,y-r*1.3f,x,y-r*1.3f);path.cubicTo(x+r*.85f,y-r*1.3f,x+r*1.8f,y-r*.2f,x,y+r*1.35f);p.setColor(accent);c.drawPath(path,p);p.setColor(light?0xFF173E35:0xFF10282A);c.drawCircle(x,y-r*.3f,r*.42f,p);p.setColor(0xFFFFFFFF);c.drawCircle(x,y-r*.3f,r*.15f,p);}
 /** Draws a line of words, a little smaller if it would run past [room]. */
 private void text(Canvas c,String t,float x,float y,int size,int color,boolean bold,float room){p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif"+(bold?"-medium":""),0));float w=p.measureText(t);if(w>room)p.setTextSize(size*room/w);c.drawText(t,x,y,p);}
 private int withAlpha(int color,int alpha){return(color&0xffffff)|(alpha<<24);}
}
