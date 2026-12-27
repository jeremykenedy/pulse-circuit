precision highp float;
uniform vec2 uResolution;
uniform float uTime;
uniform vec4 uStyle;
uniform vec4 uDetail;
uniform vec3 uPrimary;
uniform vec3 uSecondary;
uniform vec3 uBackground;
uniform float uDensity;
float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}
float box(vec3 p,vec3 b){vec3 q=abs(p)-b;return length(max(q,0.0))+min(max(q.x,max(q.y,q.z)),0.0);}
vec2 scene(vec3 p){
 p.xz*=uDensity;
 vec2 cell=floor(p.xz/1.4);vec2 q=mod(p.xz,1.4)-.7;
 float seed=hash(cell);float height=.08+seed*.24;
 float board=p.y+.12;
 float body=box(vec3(q.x,p.y-height*.5,q.y),vec3(.33,height*.5,.29));
 float cap=box(vec3(q.x,p.y-height-.013,q.y),vec3(.285,.025,.245));
 float geometry=uStyle.w<.5?(seed<.33?3.:seed<.66?4.:6.):uStyle.w;
 float contour=geometry<3.5?max(abs(q.x)*.866+q.y*.5,-q.y)-.26:abs(q.x)+abs(q.y)-.43;
 if(geometry>5.5)contour=max(abs(q.x)*.866+abs(q.y)*.5,abs(q.y))-.30;
 body=max(body,contour);cap=max(cap,contour+.025);
 float d=min(body,cap)/max(1.,uDensity);
 vec3 pin=vec3(abs(q.x)-.34,p.y-.035,mod(q.y+.035,.07)-.035);
 float pins=max(box(pin,vec3(.072,.025,.018)),abs(q.y)-.27)/max(1.,uDensity);
 if(pins<d&&pins<board)return vec2(pins,3.+seed);
 return d<board?vec2(d,1.+seed):vec2(board,0.);
}
vec3 normal(vec3 p){vec2 e=vec2(.002,0);return normalize(vec3(scene(p+e.xyy).x-scene(p-e.xyy).x,scene(p+e.yxy).x-scene(p-e.yxy).x,scene(p+e.yyx).x-scene(p-e.yyx).x));}
float trace(vec2 p,float width){
 vec2 q=mod(p,1.4)-.7;vec2 a=abs(q);
 float lane=abs(a.y-.40);float line=min(lane,abs(a.x-.46));
 float hair=min(abs(a.x-.56),abs(a.y-.53));
 float diagonal=abs(abs(q.x+q.y*.8)-.64);
 return exp(-line*width)+.58*exp(-hair*width*1.7)+.52*exp(-diagonal*width)*step(.34,a.x);
}
vec3 shade(vec3 ro,vec3 rd){
 float distance=0.;vec2 hit=vec2(0.);
 for(int i=0;i<48;i++){hit=scene(ro+rd*distance);if(hit.x<.003||distance>14.)break;distance+=hit.x*.85;}
 vec3 fog=uBackground*.25+mix(uPrimary,uSecondary,.5)*.008;
 if(distance>14.)return fog;
 vec3 p=ro+rd*distance,n=normal(p);vec3 light=normalize(vec3(-.6,1.,-.4));
 float diff=max(dot(n,light),0.);float spec=pow(max(dot(reflect(-light,n),-rd),0.),48.);
 float fres=pow(1.-max(dot(n,-rd),0.),3.);
 p.xz*=uDensity;
 float micro=(sin(p.x*270.)*sin(p.z*270.))*.003;
 vec3 mat=vec3(.015,.022,.035);
 vec3 glow=vec3(0.);
 if(hit.y<.5){
  mat=vec3(.013,.032,.039)+micro;
  vec2 id=floor(p.xz/1.4);float h=hash(id);
  float t=uTime*uStyle.y;float wave=fract((p.x+p.z)*.21-t*.35-h);
  float len=.05+.055*uDetail.w;
  float packet=exp(-pow((wave-.5)/len,2.));
  float tracks=trace(p.xz,110.);
  float halo=trace(p.xz,27.);
  vec3 lightColor=mix(uPrimary,uSecondary,.5+.5*sin(h*6.28+uTime*.13));
  float junction=exp(-length(mod(p.xz+.7,1.4)-.7)*60.);
  glow=lightColor*(tracks*(.36+packet*5.)+halo*(.065+packet*.32)*uDetail.z+junction*(.4+packet*3.));
  float pins=pow(max(0.,sin(p.x*44.)),18.)*exp(-abs(abs(mod(p.z,1.4)-.7)-.335)*180.);
  mat+=vec3(.18,.16,.12)*pins;
 }else if(hit.y<2.){
  vec2 q=mod(p.xz,1.4)-.7;float seed=fract(hit.y);
  vec3 chipColor=mix(uPrimary,uSecondary,seed);
  float edge=1.-smoothstep(.0,.04,min(abs(abs(q.x)-.29),abs(abs(q.y)-.245)));
  float etched=exp(-abs(length(q*vec2(1.,1.18))-.115)*95.);
  float core=exp(-dot(q,q)*420.);
  float grid=exp(-abs(abs(q.x)-.19)*150.)*step(abs(q.y),.15);
  float ticks=pow(max(0.,cos(q.y*160.)),14.);
  float energy=.65+.35*sin(uTime*uStyle.y*1.8+seed*6.28);
  mat=mix(vec3(.014,.025,.041),chipColor*.12,seed)+micro;
  mat+=vec3(.10,.13,.16)*grid*ticks;
  glow=chipColor*((edge*.10+etched*.48*energy+core*1.6*energy)*max(n.y,0.));
  glow+=chipColor*core*.10*uDetail.z;
 }else{
  mat=vec3(.24,.19,.12);
  glow=mix(uPrimary,uSecondary,fract(hit.y))*.055;
 }

 float ao=clamp(scene(ro+rd*distance+n*.11).x/.11,.20,1.);
 vec3 specColor=mix(vec3(.65),mix(uPrimary,uSecondary,.4),.65);
 vec3 c=mat*(.30+diff*1.9)*ao+specColor*spec*(hit.y<.5?.055:.65)+fres*uPrimary*.07+glow*uStyle.z;
 return mix(c,fog,1.-exp(-distance*.13));
}
void main(){
 vec2 uv=(gl_FragCoord.xy-.5*uResolution)/uResolution.y;
 float t=uTime*uStyle.x;
 float move=uDetail.y;
 vec3 ro=vec3(1.35+sin(t*.10)*.35*min(move,1.),2.1+.3*uDetail.x,3.6);
 ro.z+=move>1.5?t*.21:sin(t*.08)*.35*move;
 ro.x+=move>1.5?t*.09:0.;
 vec3 target=vec3(ro.x-.8,0.,ro.z-2.0);
 vec3 w=normalize(target-ro),r=normalize(cross(w,vec3(0,1,0))),up=cross(r,w);
 vec3 rd=normalize(w*1.65+r*uv.x+up*uv.y);
 vec3 color=shade(ro,rd);
 float vignette=1.-.30*dot(uv,uv);color*=vignette;
 color=vec3(1.)-exp(-color*1.7);
 color=pow(max(color,vec3(0.)),vec3(.4545));
 gl_FragColor=vec4(color,1.);
}
