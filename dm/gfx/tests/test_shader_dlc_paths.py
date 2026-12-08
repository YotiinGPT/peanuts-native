"""Test shader source names for independent add-on RomFS roots."""
import ast
import os
from pathlib import Path
import sys
import unittest

DM = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(DM / 'tools'))
import nup

SOURCE = DM / 'gfx' / 'tools' / 'shader_split.py'
node = next(n for n in ast.parse(SOURCE.read_text(encoding='utf-8')).body
            if isinstance(n, ast.FunctionDef) and n.name == 'dlc_source_name')
ns = dict(os=os, nup=nup, is_image=lambda path: path.endswith('.img'))
exec(compile(ast.Module(body=[node], type_ignores=[]), str(SOURCE), 'exec'), ns)
name = ns['dlc_source_name']


class DlcPaths(unittest.TestCase):
    def test_distinct_addons(self):
        self.assertEqual(name('game.nup:addon/0100000000001001/romfs'), '0100000000001001')
        self.assertEqual(name('game.nup:addon/0100000000001002/romfs'), '0100000000001002')

    def test_regular_paths(self):
        self.assertEqual(name('/tmp/dlc_one'), 'dlc_one')
        self.assertEqual(name('/tmp/dlc_two.img'), 'dlc_two')
        self.assertEqual(name('game.nup:update/123/romfs'), 'romfs')

    def test_plain_nsp_selector(self):
        self.assertEqual(name('game.nsp:addon/010000000000100A/romfs'), '010000000000100a')


if __name__ == '__main__':
    unittest.main()
