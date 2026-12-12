import sys, numpy as np, scipy.io.wavfile as w, scipy.signal as sg
CS=[40,63,100,160,250,400,630,1000,1600,2500,4000,6300,10000,16000]
def load(fn):
    r,x=w.read(fn); x=x.astype(np.float64)/32768.0
    if x.ndim==1: x=np.stack([x,x],1)
    return r,x
def lufs_like(x,r):
    # K-weighting aproximada (BS.1770): shelf +4 dB @1.5k y HPF 38 Hz
    b1,a1=sg.iirfilter(2,38/(r/2),btype='high',ftype='butter')
    sos=sg.tf2sos(b1,a1)
    y=sg.sosfilt(sos,x,axis=0)
    # shelf alto aprox
    A=10**(4/40); w0=2*np.pi*1500/r; al=np.sin(w0)/(2*0.707); cw=np.cos(w0)
    b=[A*((A+1)+(A-1)*cw+2*np.sqrt(A)*al),-2*A*((A-1)+(A+1)*cw),A*((A+1)+(A-1)*cw-2*np.sqrt(A)*al)]
    a=[(A+1)-(A-1)*cw+2*np.sqrt(A)*al,2*((A-1)-(A+1)*cw),(A+1)-(A-1)*cw-2*np.sqrt(A)*al]
    y=sg.lfilter(np.array(b)/a[0],np.array(a)/a[0],y,axis=0)
    p=np.mean(y**2,axis=0).sum()
    return -0.691+10*np.log10(p+1e-12)
def stats(fn,label):
    r,x=load(fn); L,R=x[:,0],x[:,1]; M=(L+R)/2; S=(L-R)/2
    f,PM=sg.welch(M,r,nperseg=16384); f,PS=sg.welch(S,r,nperseg=16384)
    rms=lambda v:20*np.log10(np.sqrt(np.mean(v**2))+1e-12)
    # corta silencios
    out={'label':label,'dur':len(L)/r,'peak':20*np.log10(np.abs(x).max()),'rmsL':rms(L),'rmsR':rms(R),'lufs':lufs_like(x,r)}
    # crest por ventanas de 0.4 s
    win=int(0.4*r); n=len(L)//win
    seg=[np.mean(((L[i*win:(i+1)*win]**2+R[i*win:(i+1)*win]**2)/2)) for i in range(n)]
    seg=np.array(seg); act=seg>np.percentile(seg,10)
    out['plr']=out['peak']-10*np.log10(np.mean(seg[act])+1e-12)
    out['corr']=float(np.corrcoef(L,R)[0,1])
    bands=[];
    for c in CS:
        s=(f>=c/2**(1/6))&(f<c*2**(1/6))
        m=10*np.log10(PM[s].sum()+1e-20); sd=10*np.log10(PS[s].sum()+1e-20)
        bands.append((c,m,sd,sd-m))
    out['bands']=bands
    return out
def show(o):
    print(f"== {o['label']}  dur {o['dur']:.0f}s | pico {o['peak']:.1f} dBFS | LUFS~ {o['lufs']:.1f} | pico-a-RMS {o['plr']:.1f} dB | corr L/R {o['corr']:.2f}")
    print('   banda Hz :',' '.join(f'{c:>6d}' for c,_,_,_ in o['bands']))
    print('   Mid dB   :',' '.join(f'{m:6.1f}' for _,m,_,_ in o['bands']))
    print('   Side-Mid :',' '.join(f'{d:6.1f}' for _,_,_,d in o['bands']),' (0 = muy ancho, -20 = casi mono)')
if __name__=='__main__':
    for i in range(1,len(sys.argv),2): show(stats(sys.argv[i],sys.argv[i+1]))
