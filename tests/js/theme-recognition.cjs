/* Download research artwork to ignored build/, never redistribute it in the app.
 * Composite actual Classic/Neo/Neon pieces, test Java geometry + theme learning.
 * Aqua texture is a synthetic resilience fixture, not the user's Deep Sea image.
 */
const fs = require('node:fs');
const path = require('node:path');
const assert = require('node:assert/strict');
const {spawnSync} = require('node:child_process');
const {PNG} = require('pngjs');

const root = path.resolve(__dirname, '../..');
process.chdir(root);
const output = path.join(root, 'build/research/themes');
fs.mkdirSync(output, {recursive: true});
const classes = path.join(process.env.HARNESS_SCRATCH || path.join(root, 'build'), 'stockingfish-test-classes');
const start = 'RNBQKBNRPPPPPPPP................................pppppppprnbqkbnr'.split('');
assert.equal(start.length, 64);
const moved = start.slice();
for (const [from, to] of [[12,28],[52,36],[6,21]]) { moved[to]=moved[from];moved[from]='.'; }

function image(theme, piece) {
  const code = (piece === piece.toUpperCase() ? 'w' : 'b') + piece.toLowerCase();
  const file = path.join(output, `${theme}-${code}.png`);
  if (!fs.existsSync(file)) {
    // Neo is stored under Chess.com's artwork identifier, not the display name.
    const artworkId = theme === 'neo' ? 'ejgfv' : theme;
    const url = `https://images.chesscomfiles.com/chess-themes/pieces/${artworkId}/150/${code}.png`;
    const downloaded = spawnSync('curl', ['-fsSL','--retry','2','--max-time','45',url,'-o',file], {encoding:'utf8'});
    if (downloaded.status !== 0) {
      // The official CDN can reject automated clients. This public research mirror
      // preserves the theme filenames; images stay under ignored build/ only.
      const mirror = `https://raw.githubusercontent.com/GiorgioMegrelli/chess.com-boards-and-pieces/v2.x/pieces/${artworkId}/${code}.png`;
      const fallback = spawnSync('curl', ['-fsSL','--retry','2','--max-time','45',mirror,'-o',file], {encoding:'utf8'});
      assert.equal(fallback.status,0,`${url}; mirror ${mirror}: ${fallback.stderr}`);
    }
  }
  return PNG.sync.read(fs.readFileSync(file));
}
function render(pieces, white, palette, artwork, textured = false) {
  const width=512,height=1000,size=512,top=137,cell=64;
  const raw=Buffer.alloc(8+width*height*4);
  raw.writeInt32BE(width);raw.writeInt32BE(height,4);
  for(let i=0;i<width*height;i++)raw.writeUInt32BE(0xff181d23,8+i*4);
  for(let row=0;row<8;row++)for(let col=0;col<8;col++){
    const sq=white?(7-row)*8+col:row*8+7-col;
    const p=pieces[sq],sprite=p==='.'?null:artwork[p];
    const bg=palette[(row+col)&1];
    for(let y=0;y<cell;y++)for(let x=0;x<cell;x++){
      let r=bg[0],g=bg[1],b=bg[2];
      if (textured) {
        const grain = Math.round(3*Math.sin(x*.42+y*.18)+2*Math.cos(y*.57));
        r=Math.max(0,Math.min(255,r+grain));g=Math.max(0,Math.min(255,g+grain));b=Math.max(0,Math.min(255,b+grain));
      }
      if(sprite){
        const sx=Math.min(sprite.width-1,Math.floor((x+.5)*sprite.width/cell));
        const sy=Math.min(sprite.height-1,Math.floor((y+.5)*sprite.height/cell));
        const i=(sy*sprite.width+sx)*4,a=sprite.data[i+3]/255;
        r=Math.round(r*(1-a)+sprite.data[i]*a);
        g=Math.round(g*(1-a)+sprite.data[i+1]*a);
        b=Math.round(b*(1-a)+sprite.data[i+2]*a);
      }
      raw.writeUInt32BE((0xff000000|(r<<16)|(g<<8)|b)>>>0,8+((top+row*cell+y)*width+col*cell+x)*4);
    }
  }
  return raw;
}
for(const theme of ['classic','neo','neon']){
  const artwork={};
  for(const p of 'KQRBNPkqrbnp')artwork[p]=image(theme,p);
  for(const [name,palette] of [
    ['green',[[238,238,210],[118,150,86]]],
    ['purple',[[217,205,232],[110,87,142]]],
    ['aqua-textured',[[246,235,217],[85,151,161]]]
  ])for(const white of [true,false]){
    const stem=path.join(output,`${theme}-${name}-${white?'white':'black'}`);
    fs.writeFileSync(stem+'-start.pixels',render(start,white,palette,artwork,name==='aqua-textured'));
    fs.writeFileSync(stem+'-moved.pixels',render(moved,white,palette,artwork,name==='aqua-textured'));
    const java=spawnSync('java',['-cp',classes,'dev.stockingfish.app.ThemeTemplatesTests',
      stem+'-start.pixels',stem+'-moved.pixels',String(white)],{encoding:'utf8'});
    assert.equal(java.status,0,`${theme}/${name}/${white}: ${java.stdout}${java.stderr}`);
    console.log(`${theme}/${name}/${white?'White':'Black'}: ${java.stdout.trim()}`);
    const overlay=spawnSync('java',['-cp',classes,'dev.stockingfish.app.OverlayFixtureTests',
      stem+'-start.pixels',stem+'-moved.pixels',String(white)],{encoding:'utf8'});
    assert.equal(overlay.status,0,`${theme}/${name}/${white}: ${overlay.stdout}${overlay.stderr}`);
    console.log(`${theme}/${name}/${white?'White':'Black'}: ${overlay.stdout.trim()}`);
  }
}
