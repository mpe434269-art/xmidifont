#include <stdio.h>
#include <stdlib.h>
#include <math.h>
#include "xmaster.h"
int main(int argc,char**argv){
  FILE*f=fopen(argv[1],"rb"); unsigned char hdr[44]; if(fread(hdr,1,44,f)!=44) return 1;
  static xm_state st; xm_init(&st,44100.f);
  short buf[2]; long n=0, nan=0, bigjump=0; float pl=0,pr=0, maxj=0; unsigned seed=1;
  while(fread(buf,2,2,f)==2){
    if(n%3000==0){ seed=seed*1103515245u+12345u; int e=(seed>>8)%7,w=(seed>>12)%3,c=(seed>>16)%3,r=(seed>>20)%3,cl=((seed>>24)%5)==0; xm_set_params(&st,e,w,c,r,cl); }
    float l=buf[0]/32768.f, rr=buf[1]/32768.f; xm_frame(&st,&l,&rr);
    if(l!=l||rr!=rr) nan++; float j=fabsf(l-pl); if(fabsf(rr-pr)>j) j=fabsf(rr-pr); if(j>maxj) maxj=j; if(j>0.5f) bigjump++;
    pl=l; pr=rr; n++;
  }
  printf("muestras %ld  NaN %ld  salto max %.3f  saltos>0.5: %ld\n",n,nan,maxj,bigjump); return 0; }
