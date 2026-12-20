import unittest
from packing import total


class PackingTests(unittest.TestCase):
    def test_empty(self):
        self.assertEqual(total(0, 0, 0), 0)

    def test_boxes(self):
        self.assertEqual(total(3, 0, 0), 900)

    def test_labels(self):
        self.assertEqual(total(0, 5, 0), 100)

    def test_cards(self):
        self.assertEqual(total(0, 0, 9), 450)

    def test_sample(self):
        self.assertEqual(total(2, 3, 4), 860)

    def test_large(self):
        self.assertEqual(total(10**50, 10**50, 10**50), 370*10**50)

    def test_additive(self):
        self.assertEqual(total(6, 5, 3), total(4, 2, 2) + total(2, 3, 1))

    def test_boxes_and_cards(self):
        self.assertEqual(total(3, 0, 2), 1000)

    def test_labels_and_cards(self):
        self.assertEqual(total(0, 8, 1), 210)

    def test_all(self):
        self.assertEqual(total(10, 10, 10), 3700)

    def test_single_each(self):
        self.assertEqual(total(1, 1, 1), 370)

    def test_invalid(self):
        for bad in [False, True, -1, 1.0, None, "1"]:
            for pos in range(3):
                args = [2, 3, 4]
                args[pos] = bad
                with self.subTest(bad=bad, pos=pos):
                    with self.assertRaises(ValueError):
                        total(*args)
