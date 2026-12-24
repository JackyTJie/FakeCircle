"""Import exact upstream WeUI paths into Compose vectors; no runtime network dependencies."""
from pathlib import Path
import concurrent.futures
import json
import re
import urllib.request
import xml.etree.ElementTree as ET
from fontTools.svgLib.path.parser import _tokenize_path

ROOT = Path(__file__).resolve().parents[1]
REVISION = 'c9dc64ea1a9c4ba87c018bed214eb8731e6e2e04'
ICONS = {
    'Back':'outlined/back', 'Search':'outlined/search', 'Add':'outlined/add2',
    'Camera':'outlined/camera', 'CameraFilled':'filled/camera', 'Chat':'outlined/comment',
    'ChatFilled':'filled/comment', 'Person':'outlined/me', 'PersonFilled':'filled/me',
    'Contacts':'outlined/contacts', 'ContactsFilled':'filled/contacts',
    'Discover':'filled/discover', 'DiscoverOutline':'outlined/discover',
    'Arrow':'outlined/arrow', 'Like':'outlined/like', 'LikeFilled':'filled/like',
    'Delete':'filled/delete', 'More':'filled/more', 'More2':'filled/more2',
    'Album':'outlined/album', 'Sticker':'outlined/sticker', 'Mike':'outlined/mike',
    'Close':'outlined/close', 'Lock':'filled/lock', 'Music':'filled/music',
    'Pencil':'filled/pencil', 'Settings':'outlined/setting', 'Info':'outlined/info',
    'PhotoWall':'outlined/photo-wall',
}
FOLDER = ROOT/'third_party/weui-icons'

def load(item):
    name, path = item
    file = FOLDER/(path+'.svg')
    if not file.exists():
        file.parent.mkdir(parents=True, exist_ok=True)
        url = f'https://raw.githubusercontent.com/weui/weui-icon/{REVISION}/src/assets/{path}.svg'
        with urllib.request.urlopen(url, timeout=30) as response: file.write_bytes(response.read())
    return name, file

def main():
    with concurrent.futures.ThreadPoolExecutor(max_workers=6) as pool: files = list(pool.map(load, ICONS.items()))
    output = ['''// Generated from WeUI icon at '''+REVISION+''' by scripts/import_weui_icons.py.
// Upstream MIT declaration and source: third_party/weui-icons/NOTICE.md.
package io.github.fakecircle

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

object WeIcons {
    private data class Shape(val path: String, val evenOdd: Boolean, val rotation: Float = 0f,
        val pivotX: Float = 0f, val pivotY: Float = 0f, val x: Float = 0f, val y: Float = 0f)
    private fun vector(name: String, width: Float, height: Float, vararg paths: Shape): ImageVector {
        val builder = ImageVector.Builder(name, width.dp, height.dp, width, height)
        paths.forEach { shape ->
            builder.addGroup(rotate = shape.rotation, pivotX = shape.pivotX, pivotY = shape.pivotY,
                translationX = shape.x, translationY = shape.y)
            builder.addPath(PathParser().parsePathString(shape.path).toNodes(), fill = SolidColor(Color.Black),
                pathFillType = if (shape.evenOdd) PathFillType.EvenOdd else PathFillType.NonZero)
            builder.clearGroup()
        }
        return builder.build()
    }
''']
    for name, file in files:
        doc = ET.parse(file).getroot()
        width, height = float(doc.get('width')), float(doc.get('height'))
        paths = []
        definitions = {e.get('id'): e for e in doc.iter() if e.get('id')}
        for element in doc:
            kind = element.tag.split('}')[-1]
            if kind == 'defs': continue
            path = element
            if kind == 'use': path = definitions[element.get('{http://www.w3.org/1999/xlink}href')[1:]]
            else: assert kind == 'path', (name, kind)
            transform = element.get('transform', '')
            args = []
            if transform:
                numbers = re.findall(r'-?\d+(?:\.\d+)?', transform)
                if transform.startswith('rotate'):
                    args = [f'rotation = {numbers[0]}f',f'pivotX = {numbers[1]}f',f'pivotY = {numbers[2]}f']
                elif transform.startswith('translate'):
                    args = [f'x = {numbers[0]}f',f'y = {numbers[1]}f']
                else: raise ValueError(transform)
            suffix = (', '+', '.join(args)) if args else ''
            canonical = ' '.join(_tokenize_path(path.attrib['d']))
            paths.append(f'        Shape({json.dumps(canonical)}, {str(element.get("fill-rule", path.get("fill-rule"))=="evenodd").lower()}{suffix})')
        output.append(f'    val {name} = vector("{name}", {width}f, {height}f,\n'+',\n'.join(paths)+'\n    )\n')
    output.append('}\n')
    (ROOT/'app/src/main/java/io/github/fakecircle/WeIcons.kt').write_text(''.join(output))
    print(f'Imported {len(files)} original WeUI SVG icons at {REVISION}')

if __name__ == '__main__': main()
