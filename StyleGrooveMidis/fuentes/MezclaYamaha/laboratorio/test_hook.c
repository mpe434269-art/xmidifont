#include <stdio.h>
#include <stdlib.h>
#include <stdint.h>
#include <string.h>
#define main_unused
#include "xmaster.c"
static uint32_t fake_enqueue(void *self, const void *buf, uint32_t size){ (void)self; (void)buf; return size; }
static void *vt[4] = { (void*)fake_enqueue, 0, 0, 0 };
static void **vtp = vt;
int main(int argc,char**argv){
  FILE*f=fopen(argv[1],"rb"), *o=fopen(argv[2],"wb"); unsigned char hdr[44]; if(fread(hdr,1,44,f)!=44) return 1; fwrite(hdr,1,44,o);
  int eq=atoi(argv[3]),w=atoi(argv[4]),c=atoi(argv[5]),r=atoi(argv[6]),cl=atoi(argv[7]);
  if(!xm_patch_itf((void*)&vtp, 44100.f)){ puts("patch fallo"); return 2; }
  if(vt[0]!=(void*)xm_enqueue_hook){ puts("no instalado"); return 3; }
  if(argc>8) Java_net_duceng_xsynth_XMaster_setParams(0,0,eq,w,c,r,cl);
  static int16_t blk[2*512]; size_t n;
  while((n=fread(blk,4,512,f))>0){ ((uint32_t(*)(void*,const void*,uint32_t))vt[0])(0,blk,(uint32_t)n*4); fwrite(blk,4,n,o); }
  fclose(o); return 0; }
