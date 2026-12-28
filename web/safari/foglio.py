# affianca le schermate: python3 web/safari/foglio.py uscita.png 540 n_oggi n_scheda ...
import sys
from PIL import Image
o,h,*n=sys.argv[1:];h=int(h);im=[Image.open(f'/tmp/wk/{x}.png') for x in n];im=[i.resize((i.width*h//i.height,h),1) for i in im];w=im[0].width+6;c=8;s=Image.new('RGB',(w*min(c,len(im)),(h+6)*((len(im)+c-1)//c)),(90,0,90))
for k,i in enumerate(im):s.paste(i,(k%c*w,k//c*(h+6)))
s.save(o)
