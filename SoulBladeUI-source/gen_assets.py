"""Regenerates the lang files, icons and sounds (needs pillow, numpy, soundfile)."""
import json, numpy as np, soundfile as sf
from PIL import Image, ImageDraw
A = 'src/main/resources/assets/soulbladeui'
mods = {  # id: (en, pt, en desc, pt desc)
 'character':('Character','Personagem','Your stats','Os teus atributos'),
 'inventory':('Inventory','Inventário','Your items','Os teus itens'),
 'equipment':('Equipment','Equipamento','Gear and rarity','Arsenal e raridade'),
 'skills':('Skills','Habilidades','Techniques','Técnicas'),
 'classes':('Classes','Classes','Your path','O teu caminho'),
 'quests':('Quests','Missões','Adventures','Aventuras'),
 'guild':('Guild','Guilda','Your banner','O teu brasão'),
 'party':('Party','Grupo','Companions','Companheiros'),
 'professions':('Professions','Profissões','Crafts','Ofícios'),
 'achievements':('Achievements','Conquistas','Your deeds','Os teus feitos'),
 'social':('Social','Social','Who is online','Quem está online'),
 'settings':('Settings','Definições','Preferences','Preferências')}
text = {
 'key.soulbladeui.dashboard':('Open Soul Blade dashboard','Abrir painel Soul Blade'),
 'key.categories.soulbladeui':('Soul Blade Online','Soul Blade Online'),
 'soulbladeui.unavailable':('Not available yet','Ainda não disponível'),
 'soulbladeui.no_party':('You are not in a party','Não estás num grupo'),
 'soulbladeui.creative':('Use the creative inventory key','Usa a tecla do inventário criativo'),
}
for k,en,pt in [('name','Name','Nome'),('level','XP level','Nível XP'),('sao_level','Level','Nível'),('xp','Experience','Experiência'),
    ('health','Health','Vida'),('defense','Defense','Defesa'),('class','Class','Classe'),('specialization','Specialization','Especialização')]:
    text['soulbladeui.stat.'+k]=(en,pt)
for k,en,pt in [('sounds','Sounds','Sons'),('animations','Animations','Animações'),('replace_inventory','Custom inventory','Inventário personalizado')]:
    text['soulbladeui.option.'+k]=(en,pt)
for k,en,pt in [('common','Common','Comum'),('uncommon','Uncommon','Incomum'),('rare','Rare','Raro'),('epic','Epic','Épico'),('legendary','Legendary','Lendário'),('mythic','Mythic','Mítico')]:
    text['rarity.soulbladeui.'+k]=(en,pt)
for i,(en,pt,de,dp) in mods.items():
    text['module.soulbladeui.'+i]=(en,pt); text[f'module.soulbladeui.{i}.desc']=(de,dp)
for n,i in [('en_us',0),('pt_pt',1),('pt_br',1)]:
    json.dump({k:v[i] for k,v in text.items()}, open(f'{A}/lang/{n}.json','w'), ensure_ascii=False, indent=1)

C,G=(79,216,255,255),(217,180,106,255)
def L(d,*p,c=C,w=6): d.line([(x*4,y*4) for x,y in p],fill=c,width=w,joint='curve')
def O(d,x,y,r,c=C): d.ellipse([(x-r)*4,(y-r)*4,(x+r)*4,(y+r)*4],outline=c,width=6)
draw = {
 'character':lambda d:(O(d,16,10,5,G),L(d,(6,28),(8,20),(16,17),(24,20),(26,28))),
 'inventory':lambda d:(L(d,(6,12),(26,12),(28,28),(4,28),(6,12)),L(d,(11,12),(12,5),(20,5),(21,12),c=G)),
 'equipment':lambda d:(L(d,(6,26),(24,8),(28,4),(27,10),(9,28)),L(d,(6,18),(16,28),c=G)),
 'skills':lambda d:L(d,(18,3),(7,18),(15,18),(13,29),(25,13),(17,13),(18,3),c=G),
 'classes':lambda d:(L(d,(16,3),(28,16),(16,29),(4,16),(16,3)),O(d,16,16,4,G)),
 'quests':lambda d:(L(d,(7,4),(25,4),(25,28),(7,28),(7,4)),L(d,(16,9),(16,19),c=G),O(d,16,23,1,G)),
 'guild':lambda d:(L(d,(5,5),(27,5),(26,20),(16,29),(6,20),(5,5)),L(d,(16,9),(16,23),c=G),L(d,(10,14),(22,14),c=G)),
 'party':lambda d:(O(d,11,11,4),O(d,21,11,4,G),L(d,(3,27),(6,19),(16,19),(19,27)),L(d,(19,19),(26,19),(29,27),c=G)),
 'professions':lambda d:(L(d,(5,27),(19,13)),L(d,(13,5),(22,8),(27,17),c=G,w=14)),
 'achievements':lambda d:(L(d,(9,4),(23,4),(22,15),(16,19),(10,15),(9,4),c=G),L(d,(16,19),(16,27)),L(d,(10,27),(22,27))),
 'social':lambda d:(L(d,(4,6),(28,6),(28,22),(14,22),(7,28),(8,22),(4,22),(4,6)),L(d,(10,14),(22,14),c=G)),
 'settings':lambda d:(O(d,16,16,9),O(d,16,16,3,G),*[L(d,(16+9*x,16+9*y),(16+13*x,16+13*y)) for x,y in [(1,0),(-1,0),(0,1),(0,-1),(.7,.7),(-.7,.7),(.7,-.7),(-.7,-.7)]])}
for n,f in draw.items():
    im=Image.new('RGBA',(128,128)); f(ImageDraw.Draw(im)); im.resize((32,32),Image.LANCZOS).save(f'{A}/textures/gui/icons/{n}.png')

sr=44100
def tone(freqs,step,decay):
    out=np.zeros(int(sr*(step*len(freqs)+.12)))
    for i,f in enumerate(freqs):
        t=np.arange(int(sr*.12))/sr
        s=(np.sin(2*np.pi*f*t)+.3*np.sin(4*np.pi*f*t))*np.exp(-t*decay)*np.minimum(1,t*300)
        a=int(i*step*sr); out[a:a+len(s)]+=s
    return (out/np.abs(out).max()*.5).astype('float32')
snd={'open':([523,784,1175],.05,28),'close':([1175,784,523],.04,32),'select':([880,1320],.04,35),
     'click':([1000],.01,60),'hover':([1500],.01,90),'tab':([660,990],.03,45)}
for n,a in snd.items(): sf.write(f'{A}/sounds/{n}.ogg',tone(*a),sr,format='OGG',subtype='VORBIS')
json.dump({n:{"sounds":[f"soulbladeui:{n}"]} for n in snd},open(f'{A}/sounds.json','w'))
