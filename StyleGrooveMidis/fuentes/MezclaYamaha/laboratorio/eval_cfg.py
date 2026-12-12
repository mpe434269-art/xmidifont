import sys, subprocess, numpy as np
sys.path.insert(0,'/home/claude/tools')
import ms
sx=ms.stats('/tmp/an/sx.wav','SX600')
def sd_(o,ref):
    a=np.array([b[1] for b in o['bands']]); r=np.array([b[1] for b in ref['bands']])
    return (a-a.mean())-(r-r.mean())
cfgs=[tuple(int(v) for v in a.split(',')) for a in sys.argv[1:]] or [(1,1,1,1)]
print('SX600  LUFS %.2f PLR %.1f corr %.2f'%(sx['lufs'],sx['plr'],sx['corr']))
print('bandas Hz              ',' '.join(f'{c:>5d}' for c,_,_,_ in sx['bands']))
for c in cfgs:
    out='o_cfg.wav'; info=subprocess.run(['./run_new','/tmp/xm/app16.wav',out]+[str(v) for v in c],capture_output=True,text=True).stdout.strip()
    o=ms.stats(out,str(c)); d=sd_(o,sx)
    print(f"{str(c):10s} LUFS {o['lufs']:6.2f} PLR {o['plr']:5.1f} corr {o['corr']:.2f} pico {o['peak']:.1f} | espectro rms {np.sqrt((d**2).mean()):.2f}")
    print('   dif espectro ',' '.join(f'{v:+5.1f}' for v in d)); print('   ',info.split('\n')[-1] if info else '')
