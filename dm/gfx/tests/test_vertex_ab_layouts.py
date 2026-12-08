"""Synthetic tests for the two Maxwell vertex constant layouts (no game data)."""
import ast
from pathlib import Path
import struct
import sys
import unittest

SOURCE = Path(__file__).resolve().parents[1] / 'tools' / 'dmsh_build.py'
node = next(n for n in ast.parse(SOURCE.read_text(encoding='utf-8')).body
            if isinstance(n, ast.FunctionDef) and n.name == 'vertex_ab')
ns = {'struct': struct, 'sys': sys}
exec(compile(ast.Module(body=[node], type_ignores=[]), str(SOURCE), 'exec'), ns)
merge = ns['vertex_ab']


def fixture(a_len, b_sph, b_len, c1o, before=b'', after=b''):
    a_sph = 0x30
    code = bytearray(b_sph + b_len + len(after))
    code[:4] = bytes.fromhex('78563412')
    struct.pack_into('<I', code, a_sph, 1)
    struct.pack_into('<I', code, b_sph, 1 | (1 << 10))
    struct.pack_into('<Q', code, a_sph + 0x58, (0xe30 << 52) | 0xf)
    code[c1o:c1o + len(before)] = before
    code[b_sph + b_len:] = after
    ctl = bytearray(0x760)
    struct.pack_into('<I', ctl, 0x700, c1o)
    struct.pack_into('<6I', ctl, 0x748, a_sph, a_len, 0, b_sph, b_len, 0)
    return bytes(code), bytes(ctl)


class VertexLayouts(unittest.TestCase):
    def test_constants_before_b(self):
        constants = bytes([0x5a]) * 0x70
        code, ctl = fixture(0x90, 0x130, 0x90, 0xc0, constants)
        combined, c1 = merge('synthetic', code, ctl)
        self.assertEqual(c1, constants)
        self.assertEqual(len(combined), 0x30 + 0x90 * 2 - 0x50)
        self.assertEqual((struct.unpack_from('<I', combined, 0x30)[0] >> 10) & 15, 1)
        self.assertEqual(struct.unpack_from('<Q', combined, 0x88)[0] >> 52, 0xe24)

    def test_original_layout(self):
        code, ctl = fixture(0x90, 0xf0, 0x90, 0xc0, after=b'original constants')
        self.assertEqual(merge('legacy', code, ctl)[1], b'original constants')

    def test_single_shader(self):
        code, _ = fixture(0x90, 0xf0, 0x90, 0xc0)
        self.assertIsNone(merge('single', code, bytes(0x760)))

    def test_invalid_offset(self):
        code, ctl = fixture(0x90, 0x130, 0x90, 0xc0)
        bad = bytearray(ctl)
        struct.pack_into('<I', bad, 0x700, 0)
        with self.assertRaises(SystemExit):
            merge('invalid', code, bad)

    def test_two_constant_blocks_rejected(self):
        code, ctl = fixture(0x90, 0x130, 0x90, 0xc0, bytes(0x70), b'extra')
        with self.assertRaises(SystemExit):
            merge('two blocks', code, ctl)


if __name__ == '__main__':
    unittest.main()
