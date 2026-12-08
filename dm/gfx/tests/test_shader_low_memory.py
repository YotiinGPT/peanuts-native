"""Synthetic checks for bounded shader scanning; no game data."""
import ast
import concurrent.futures as cf
import os
from pathlib import Path
import pickle
import tempfile
import time
import unittest

SOURCE = Path(__file__).resolve().parents[1] / 'tools' / 'shader_split.py'
names = {'ScanCache', 'Refused', 'ResultUnpickler', 'InProcess', '_remove',
         'scan_batch_spilled', 'unspill', 'pooled'}
nodes = [n for n in ast.parse(SOURCE.read_text(encoding='utf-8')).body
         if isinstance(n, (ast.ClassDef, ast.FunctionDef)) and n.name in names]
assert len(nodes) == len(names)


def scan_batch(jobs):
    return [(str(j), {'key': (str(j), 'ps', bytes(bytearray(b'control')),
                             bytes(bytearray(b'code')), (b'digest', '', True))},
             set(), {}) for j in jobs]


ns = dict(os=os, pickle=pickle, time=time, cf=cf, LOW_RAM=True,
          scan_batch=scan_batch, SPILL=32)
exec(compile(ast.Module(body=nodes, type_ignores=[]), str(SOURCE), 'exec'), ns)


class LowMemoryScan(unittest.TestCase):
    def test_spill_and_resume(self):
        with tempfile.TemporaryDirectory() as d:
            cache = ns['ScanCache'](d, 'test')
            with cf.ThreadPoolExecutor(2) as pool:
                actual = ns['pooled'](pool, list(range(9)), 9, chunk=1, cache=cache)
            self.assertEqual(actual, scan_batch(range(9)))
            self.assertTrue(all(r[1]['key'][2] is actual[0][1]['key'][2] for r in actual))
            self.assertTrue(all(r[1]['key'][3] is actual[0][1]['key'][3] for r in actual))
            cache.flush()
            again = ns['ScanCache'](d, 'test')
            self.assertEqual(again.cached(0, 9), actual)

    def test_memory_error_preserves_resume_file(self):
        with tempfile.TemporaryDirectory() as d:
            cache = ns['ScanCache'](d, 'test')
            cache.add(0, scan_batch([0]))
            cache.flush()
            files = list(Path(d).glob('*.pkl'))
            self.assertTrue(files)
            original = ns['ResultUnpickler']
            class OutOfMemory:
                def __init__(self, fh): pass
                def load(self): raise MemoryError('synthetic')
            ns['ResultUnpickler'] = OutOfMemory
            try:
                with self.assertRaises(MemoryError):
                    ns['ScanCache'](d, 'test')
                self.assertTrue(all(p.exists() for p in files))
            finally:
                ns['ResultUnpickler'] = original


if __name__ == '__main__':
    unittest.main()
