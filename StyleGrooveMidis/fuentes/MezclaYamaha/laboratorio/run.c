#include <stdio.h>
#include <stdlib.h>
#include <stdint.h>
#include <math.h>
#ifdef ORIG
#include "xmaster_orig.h"
#else
#include "xmaster.h"
#endif
static xm_state st;
int main(int argc,char**argv){
  /* uso: run in.wav out.wav [eq width comp rev] */
  FILE*f=fopen(argv[1],"rb"); unsigned char hdr[44]; fread(hdr,1,44,f);
  FILE*o=fopen(argv[2],"wb"); fwrite(hdr,1,44,o);
  xm_init(&st,44100.0f);
#ifndef ORIG
  if(argc>=7) xm_set_params(&st,atoi(argv[3]),atoi(argv[4]),atoi(argv[5]),atoi(argv[6]),argc>=8?atoi(argv[7]):0);
#endif
  int16_t b[2]; long n=0,c3=0,c6=0,l3=0; double sg=0,sl=0; float mx=0; int bad=0;
  while(fread(b,2,2,f)==2){ float l=b[0]/32768.f,r=b[1]/32768.f; xm_frame(&st,&l,&r);
    if(!(l==l)||!(r==r)) bad++;
    float gr=-st.gr_s; float lg=-20*log10f(st.lim_g+1e-9f);
    if(gr>3)c3++; if(gr>6)c6++; if(lg>3)l3++; sg+=gr; sl+=lg; n++; if(lg>mx)mx=lg;
    b[0]=(int16_t)lrintf(fmaxf(-1,fminf(1,l))*32767); b[1]=(int16_t)lrintf(fmaxf(-1,fminf(1,r))*32767); fwrite(b,2,2,o);}
  fclose(o);
  printf("GR comp medio %.2f dB (>3dB %.1f%%, >6dB %.1f%%) | limitador medio %.2f max %.1f (>3dB %.2f%%) | NaN %d\n",sg/n,100.*c3/n,100.*c6/n,sl/n,mx,100.*l3/n,bad);
  return 0; }
