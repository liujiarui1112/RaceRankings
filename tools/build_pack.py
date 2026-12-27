import argparse
import io
import json
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZIP_STORED, ZipFile

from PIL import Image


CELL_HEIGHT = 24
LABELS = '排名玩家称成绩暂无完赛'
TITLES = '飞行大赛冰船狂飙跑酷王国'
PREFIX = 'assets/racerankings/'
OLD_FONT_FILES = {
    PREFIX + 'font/compact.json',
    PREFIX + 'font/time.json',
    PREFIX + 'textures/font/latin.png',
    PREFIX + 'textures/font/labels.png',
    PREFIX + 'textures/font/separators.png',
    'licenses/OFL-sidebar-glyphs.txt',
}


def read_unifont(source):
    characters = set(LABELS + TITLES)
    masks = {}
    with ZipFile(source) as archive:
        filename = next(name for name in archive.namelist() if name.endswith('.hex'))
        wanted = {f'{ord(char):04X}': char for char in characters}
        for line in archive.read(filename).decode('ascii').splitlines():
            code, box = line.split(':', maxsplit=1)
            if code in wanted:
                masks[wanted[code]] = Image.frombytes('1', (16, 16), bytes.fromhex(box))
        license_text = archive.read('LICENSE.txt')
    if set(masks) != characters:
        raise ValueError('The Unifont archive is missing Chinese sidebar glyphs.')
    return masks, license_text


def png(image):
    data = io.BytesIO()
    image.save(data, 'PNG', optimize=True)
    return data.getvalue()


def header_atlas(masks):
    size = 16
    result = Image.new('RGBA', (len(LABELS) * size, size))
    for index, char in enumerate(LABELS):
        mask = masks[char].convert('L')
        glyph = Image.new('RGBA', (size, size), 'white')
        glyph.putalpha(mask)
        # Keep the original square bitmap and its full advance.
        if not mask.getpixel((size - 1, size - 1)):
            glyph.putpixel((size - 1, size - 1), (255, 255, 255, 1))
        result.paste(glyph, (index * size, 0))
    return png(result)


def atlas(characters, width, masks):
    result = Image.new('RGBA', (len(characters) * width, CELL_HEIGHT))
    for index, char in enumerate(characters):
        source = masks[char].crop(masks[char].getbbox()).convert('L')
        mask = source.resize((width - 2, CELL_HEIGHT - 2), Image.Resampling.NEAREST)
        glyph = Image.new('RGBA', mask.size, 'white')
        glyph.putalpha(mask)
        x = index * width
        result.paste(glyph, (x + 1, 1))
        result.putpixel((x + width - 1, CELL_HEIGHT - 1), (255, 255, 255, 1))
    return png(result)


def bitmap(texture, rows, height, ascent):
    return {'type': 'bitmap', 'file': texture, 'height': height, 'ascent': ascent, 'chars': rows}


def ascii_atlas(height, chars):
    # Reference the client's own chat texture without adding a copy to the pack.
    rows = [''.join(chr(code) if chr(code) in chars else '\0' for code in range(start, start + 16))
            for start in range(0, 256, 16)]
    return bitmap('minecraft:font/ascii.png', rows, height, height)


def font(*providers):
    return json.dumps({'providers': providers}, separators=(',', ':')).encode()


def build(base, output, unifont):
    masks, license_text = read_unifont(unifont)
    spacing = {chr(0xe300 + units - 1): units / 8 for units in range(1, 87 * 8 + 1)}
    spacing.update({chr(0xe600 + units - 1): -units / 8 for units in range(1, 17)})
    spaces = {'type': 'space', 'advances': spacing}
    label_bitmap = bitmap('racerankings:font/headers.png', [LABELS], 4, 4)
    title_bitmap = bitmap('racerankings:font/titles.png', [TITLES], 6, 6)
    ascii_characters = ''.join(chr(i) for i in range(33, 127))
    additions = {
        PREFIX + 'font/row.json': font(ascii_atlas(4, ascii_characters), label_bitmap, spaces),
        PREFIX + 'font/small.json': font(ascii_atlas(3, ascii_characters), spaces),
        PREFIX + 'font/title.json': font(title_bitmap),
        PREFIX + 'textures/font/headers.png': header_atlas(masks),
        PREFIX + 'textures/font/titles.png': atlas(TITLES, 24, masks),
        'licenses/RaceRankings-Unifont.txt': license_text,
    }
    output.parent.mkdir(parents=True, exist_ok=True)
    replaced = OLD_FONT_FILES | additions.keys()
    with ZipFile(base) as prior, ZipFile(output, 'w') as pack:
        for name in prior.namelist():
            if name not in replaced:
                compression = ZIP_STORED if name.endswith('.ogg') else ZIP_DEFLATED
                pack.writestr(prior.getinfo(name), prior.read(name), compress_type=compression)
        for name, data in additions.items():
            pack.writestr(name, data, compress_type=ZIP_DEFLATED)
    with ZipFile(base) as prior, ZipFile(output) as pack:
        assert pack.testzip() is None
        assert all(pack.read(name) == prior.read(name) for name in prior.namelist() if name not in replaced)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description='Update the ranking fonts in the combined resource pack.')
    parser.add_argument('base', type=Path)
    parser.add_argument('output', type=Path)
    parser.add_argument('unifont', type=Path, help='The Minecraft 26.2 minecraft/font/unifont.zip asset.')
    args = parser.parse_args()
    build(args.base, args.output, args.unifont)
